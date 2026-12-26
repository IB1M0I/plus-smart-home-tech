package ru.yandex.practicum.analyzer;

import org.apache.avro.io.BinaryEncoder;
import org.apache.avro.io.EncoderFactory;
import org.apache.avro.specific.SpecificDatumWriter;
import org.apache.avro.specific.SpecificRecordBase;
import org.apache.kafka.clients.admin.*;
import org.apache.kafka.clients.consumer.OffsetAndMetadata;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.ByteArraySerializer;
import org.apache.kafka.common.serialization.StringSerializer;
import ru.yandex.practicum.kafka.telemetry.event.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.time.Instant;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Автономная проверка работающего Analyzer.
 * Аргумент (необязательный): путь к лог-файлу Analyzer (-Dlogging.file.name=...).
 */
public class AnalyzerSmokeCheck {

    private static final String BOOTSTRAP = "localhost:9092";
    private static final String DB_URL = "jdbc:postgresql://localhost:5432/telemetry_analyzer";
    private static final String DB_USER = "dbuser";
    private static final String DB_PASSWORD = "12345";

    private static final String HUBS_TOPIC = "telemetry.hubs.v1";
    private static final String SNAPSHOTS_TOPIC = "telemetry.snapshots.v1";
    private static final String HUB_GROUP = "analyzer-hub-group";
    private static final String SNAPSHOT_GROUP = "analyzer-snapshot-group";

    // уникальные идентификаторы запуска: не пересекаются с вашими данными
    private static final String RUN = UUID.randomUUID().toString().substring(0, 8);
    private static final String HUB_ID = "smoke-hub-" + RUN;
    private static final String TEMP = "smoke-temp-" + RUN;
    private static final String SWITCH = "smoke-switch-" + RUN;
    private static final String SCENARIO = "smoke-cold-" + RUN;
    private static final String BAD_SCENARIO = "smoke-bad-" + RUN;

    private static KafkaProducer<String, byte[]> producer;
    private static AdminClient admin;
    private static Connection db;
    private static Path logFile;
    private static int passed;
    private static int failed;

    @FunctionalInterface
    interface Condition {
        boolean test() throws Exception;
    }

    public static void main(String[] args) throws Exception {
        logFile = args.length > 0 && !args[0].isBlank() ? Path.of(args[0]) : null;
        if (logFile != null && !Files.exists(logFile)) {
            System.out.println("[WARN] Лог-файл не найден: " + logFile
                    + " (Analyzer запущен без -Dlogging.file.name?). Проверки по логам будут пропущены.\n");
            logFile = null;
        }

        Properties p = new Properties();
        p.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, BOOTSTRAP);
        p.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        p.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, ByteArraySerializer.class);

        try (KafkaProducer<String, byte[]> prod = new KafkaProducer<>(p);
             AdminClient adm = AdminClient.create(Map.of("bootstrap.servers", BOOTSTRAP));
             Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            producer = prod;
            admin = adm;
            db = conn;
            run();
        }

        System.out.printf("%nИТОГО: %d успешно, %d с ошибками%n", passed, failed);
        System.exit(failed == 0 ? 0 : 1);
    }

    // ============================================================ сами проверки

    private static void run() throws Exception {
        step("0. Предусловия");
        boolean hubUp = groupActive(HUB_GROUP);
        boolean snapUp = groupActive(SNAPSHOT_GROUP);
        check("Консьюмер хабов подключён (" + HUB_GROUP + ")", hubUp, "Analyzer не запущен?");
        check("Консьюмер снапшотов подключён (" + SNAPSHOT_GROUP + ")", snapUp, "Analyzer не запущен?");
        if (!hubUp || !snapUp) {
            System.out.println("\nЗапустите Analyzer и повторите.");
            return;
        }
        long baseConditions = count("SELECT count(*) FROM conditions");
        long baseActions = count("SELECT count(*) FROM actions");
        long logStart = logLength();

        step("1. Добавление устройств (плюс дубль)");
        sendHub(DeviceAddedEventAvro.newBuilder().setId(TEMP).setType(DeviceTypeAvro.TEMPERATURE_SENSOR).build());
        sendHub(DeviceAddedEventAvro.newBuilder().setId(SWITCH).setType(DeviceTypeAvro.SWITCH_SENSOR).build());
        sendHub(DeviceAddedEventAvro.newBuilder().setId(TEMP).setType(DeviceTypeAvro.TEMPERATURE_SENSOR).build());
        check("События хаба прочитаны, смещение зафиксировано (LAG=0)", drained(HUB_GROUP, HUBS_TOPIC), null);
        check("В БД ровно 2 датчика хаба, дубль проигнорирован",
                hubSensors().equals(Set.of(TEMP, SWITCH)), "сейчас: " + hubSensors());

        step("2. Добавление сценария");
        sendHub(scenarioEvent(SCENARIO, TEMP, 15));
        drained(HUB_GROUP, HUBS_TOPIC);
        check("Сценарий сохранён (1 шт.)", scenarioCount(SCENARIO) == 1, null);
        List<Map<String, Object>> cond = conditionRows(SCENARIO);
        check("Условие: TEMPERATURE / LOWER_THAN / 15 на датчике температуры",
                cond.size() == 1 && TEMP.equals(cond.get(0).get("sensor_id"))
                        && "TEMPERATURE".equals(cond.get(0).get("type"))
                        && "LOWER_THAN".equals(cond.get(0).get("operation"))
                        && intVal(cond.get(0).get("value")) == 15, cond.toString());
        List<Map<String, Object>> act = actionRows(SCENARIO);
        check("Действие: ACTIVATE / 1 на переключателе",
                act.size() == 1 && SWITCH.equals(act.get(0).get("sensor_id"))
                        && "ACTIVATE".equals(act.get(0).get("type"))
                        && intVal(act.get(0).get("value")) == 1, act.toString());
        check("В conditions и actions добавилось ровно по 1 строке",
                count("SELECT count(*) FROM conditions") == baseConditions + 1
                        && count("SELECT count(*) FROM actions") == baseActions + 1,
                "если больше, смотрите cascade в Scenario");

        step("3. Сценарий с неизвестным датчиком");
        sendHub(scenarioEvent(BAD_SCENARIO, "ghost-" + RUN, 15));
        drained(HUB_GROUP, HUBS_TOPIC);
        check("Сценарий пропущен, в БД его нет", scenarioCount(BAD_SCENARIO) == 0, null);

        step("4. Срабатывание сценария по снапшотам");
        long from = logLength();
        sendSnapshot(Map.of(TEMP, temperature(TEMP, 20), SWITCH, switchState(SWITCH)));   // 20 не ниже 15
        sendSnapshot(Map.of(SWITCH, switchState(SWITCH)));                                // датчика температуры нет
        sendSnapshot(Map.of(TEMP, temperature(TEMP, 10), SWITCH, switchState(SWITCH)));   // 10 ниже 15
        check("Снапшоты прочитаны, смещение зафиксировано (LAG=0)", drained(SNAPSHOT_GROUP, SNAPSHOTS_TOPIC), null);
        Thread.sleep(1000);
        if (logFile != null) {
            String text = newLog(from);
            check("Сценарий сработал ровно 1 раз (только на 10 °C)", fired(text) == 1, "сработал раз: " + fired(text));
            check("В логе есть действие для переключателя", text.contains("Действие: датчик " + SWITCH), null);
        } else {
            skip("Проверка срабатывания по логам (нет лог-файла)");
        }

        step("5. Обновление сценария (порог 25)");
        sendHub(scenarioEvent(SCENARIO, TEMP, 25));
        drained(HUB_GROUP, HUBS_TOPIC);
        List<Map<String, Object>> cond2 = conditionRows(SCENARIO);
        check("Сценарий один, порог теперь 25",
                scenarioCount(SCENARIO) == 1 && cond2.size() == 1 && intVal(cond2.get(0).get("value")) == 25,
                cond2.toString());
        check("Старые условие и действие удалены (мусора нет)",
                count("SELECT count(*) FROM conditions") == baseConditions + 1
                        && count("SELECT count(*) FROM actions") == baseActions + 1, null);
        from = logLength();
        sendSnapshot(Map.of(TEMP, temperature(TEMP, 20), SWITCH, switchState(SWITCH)));   // 20 ниже 25        drained(SNAPSHOT_GROUP, SNAPSHOTS_TOPIC);
        Thread.sleep(1000);
        if (logFile != null) {
            check("Сценарий сработал по новому порогу", fired(newLog(from)) == 1, null);
        } else {
            skip("Срабатывание по новому порогу (нет лог-файла)");
        }

        step("6. Удаление устройства, которое используется в сценарии");
        sendHub(DeviceRemovedEventAvro.newBuilder().setId(SWITCH).build());
        drained(HUB_GROUP, HUBS_TOPIC);
        check("Переключателя нет в БД", hubSensors().equals(Set.of(TEMP)), "сейчас: " + hubSensors());
        check("У сценария больше нет действий", actionRows(SCENARIO).isEmpty(), null);

        step("7. Удаление сценария и последнего устройства");
        sendHub(ScenarioRemovedEventAvro.newBuilder().setName(SCENARIO).build());
        sendHub(DeviceRemovedEventAvro.newBuilder().setId(TEMP).build());
        drained(HUB_GROUP, HUBS_TOPIC);
        check("Датчиков хаба не осталось", hubSensors().isEmpty(), null);
        check("Сценариев хаба не осталось",
                count("SELECT count(*) FROM scenarios WHERE hub_id = ?", HUB_ID) == 0, null);
        check("conditions и actions вернулись к исходному числу строк",
                count("SELECT count(*) FROM conditions") == baseConditions
                        && count("SELECT count(*) FROM actions") == baseActions,
                "остались «сироты»: проверьте cascade и удаление в DeviceRemovedHandler");

        step("8. Kafka");
        printOffsets();
        check("LAG группы хабов = 0", lag(HUB_GROUP, HUBS_TOPIC) == 0, null);
        check("LAG группы снапшотов = 0", lag(SNAPSHOT_GROUP, SNAPSHOTS_TOPIC) == 0, null);

        step("9. Ошибки в логах Analyzer");
        if (logFile != null) {
            List<String> errors = errorLines(newLog(logStart));
            check("За время проверки нет записей уровня ERROR", errors.isEmpty(),
                    errors.isEmpty() ? null : "\n    " + String.join("\n    ", errors));
        } else {
            skip("Поиск ERROR в логах (нет лог-файла)");
        }
    }

    // ============================================================== отправка

    private static void sendHub(Object payload) throws Exception {
        HubEventAvro event = HubEventAvro.newBuilder()
                .setHubId(HUB_ID).setTimestamp(Instant.now()).setPayload(payload).build();
        producer.send(new ProducerRecord<>(HUBS_TOPIC, HUB_ID, toBytes(event))).get();
    }

    private static void sendSnapshot(Map<String, SensorStateAvro> states) throws Exception {
        SensorsSnapshotAvro snapshot = SensorsSnapshotAvro.newBuilder()
                .setHubId(HUB_ID).setTimestamp(Instant.now()).setSensorsState(states).build();
        producer.send(new ProducerRecord<>(SNAPSHOTS_TOPIC, HUB_ID, toBytes(snapshot))).get();
    }

    private static ScenarioAddedEventAvro scenarioEvent(String name, String conditionSensor, int threshold) {
        return ScenarioAddedEventAvro.newBuilder()
                .setName(name)
                .setConditions(List.of(ScenarioConditionAvro.newBuilder()
                        .setSensorId(conditionSensor)
                        .setType(ConditionTypeAvro.TEMPERATURE)
                        .setOperation(ConditionOperationAvro.LOWER_THAN)
                        .setValue(threshold).build()))
                .setActions(List.of(DeviceActionAvro.newBuilder()
                        .setSensorId(SWITCH)
                        .setType(ActionTypeAvro.ACTIVATE)
                        .setValue(1).build()))
                .build();
    }

    private static SensorStateAvro temperature(String sensorId, int celsius) {
        Instant now = Instant.now();
        return SensorStateAvro.newBuilder().setTimestamp(now)
                .setData(TemperatureSensorAvro.newBuilder()
                        .setId(sensorId)
                        .setHubId(HUB_ID)
                        .setTimestamp(now)
                        .setTemperatureC(celsius)
                        .setTemperatureF(celsius * 9 / 5 + 32)
                        .build())
                .build();
    }

    private static SensorStateAvro switchState(String sensorId) {
        Instant now = Instant.now();
        return SensorStateAvro.newBuilder().setTimestamp(now)
                .setData(SwitchSensorAvro.newBuilder()
                        .setState(false)
                        .build())
                .build();
    }

    private static byte[] toBytes(SpecificRecordBase record) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        BinaryEncoder encoder = EncoderFactory.get().binaryEncoder(out, null);
        new SpecificDatumWriter<SpecificRecordBase>(record.getSchema()).write(record, encoder);
        encoder.flush();
        return out.toByteArray();
    }

    // ================================================================== Kafka

    private static boolean groupActive(String group) throws Exception {
        ConsumerGroupDescription d = admin.describeConsumerGroups(List.of(group)).all().get().get(group);
        return d != null && !d.members().isEmpty();
    }

    private static long lag(String group, String topic) throws Exception {
        Map<TopicPartition, OffsetAndMetadata> committed =
                admin.listConsumerGroupOffsets(group).partitionsToOffsetAndMetadata().get();
        Map<TopicPartition, OffsetSpec> request = new HashMap<>();
        admin.describeTopics(List.of(topic)).allTopicNames().get().get(topic).partitions()
                .forEach(p -> request.put(new TopicPartition(topic, p.partition()), OffsetSpec.latest()));
        long lag = 0;
        for (var e : admin.listOffsets(request).all().get().entrySet()) {
            OffsetAndMetadata c = committed.get(e.getKey());
            lag += e.getValue().offset() - (c == null ? 0 : c.offset());
        }
        return lag;
    }

    /**
     * Ждём, пока группа прочитала всё и зафиксировала смещение (автокоммит хабов идёт раз в 5 секунд).
     */
    private static boolean drained(String group, String topic) throws Exception {
        return waitUntil(() -> lag(group, topic) == 0, 45);
    }

    private static void printOffsets() throws Exception {
        System.out.printf("    %-26s %-22s LAG%n", "группа", "топик");
        System.out.printf("    %-26s %-22s %d%n", HUB_GROUP, HUBS_TOPIC, lag(HUB_GROUP, HUBS_TOPIC));
        System.out.printf("    %-26s %-22s %d%n", SNAPSHOT_GROUP, SNAPSHOTS_TOPIC, lag(SNAPSHOT_GROUP, SNAPSHOTS_TOPIC));
    }

    // ===================================================================== БД

    private static List<Map<String, Object>> query(String sql, Object... args) throws SQLException {
        try (PreparedStatement ps = db.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) {
                ps.setObject(i + 1, args[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Map<String, Object>> rows = new ArrayList<>();
                ResultSetMetaData md = rs.getMetaData();
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (int c = 1; c <= md.getColumnCount(); c++) {
                        row.put(md.getColumnLabel(c), rs.getObject(c));
                    }
                    rows.add(row);
                }
                return rows;
            }
        }
    }

    private static long count(String sql, Object... args) throws SQLException {
        return ((Number) query(sql, args).get(0).values().iterator().next()).longValue();
    }

    private static Set<String> hubSensors() throws SQLException {
        Set<String> ids = new HashSet<>();
        query("SELECT id FROM sensors WHERE hub_id = ?", HUB_ID).forEach(r -> ids.add((String) r.get("id")));
        return ids;
    }

    private static long scenarioCount(String name) throws SQLException {
        return count("SELECT count(*) FROM scenarios WHERE hub_id = ? AND name = ?", HUB_ID, name);
    }

    private static List<Map<String, Object>> conditionRows(String scenario) throws SQLException {
        return query("SELECT sc.sensor_id, c.type, c.operation, c.value FROM scenarios s "
                + "JOIN scenario_conditions sc ON sc.scenario_id = s.id "
                + "JOIN conditions c ON c.id = sc.condition_id WHERE s.hub_id = ? AND s.name = ?", HUB_ID, scenario);
    }

    private static List<Map<String, Object>> actionRows(String scenario) throws SQLException {
        return query("SELECT sa.sensor_id, a.type, a.value FROM scenarios s "
                + "JOIN scenario_actions sa ON sa.scenario_id = s.id "
                + "JOIN actions a ON a.id = sa.action_id WHERE s.hub_id = ? AND s.name = ?", HUB_ID, scenario);
    }

    private static int intVal(Object o) {
        return o == null ? Integer.MIN_VALUE : ((Number) o).intValue();
    }

    // ==================================================================== логи

    private static long logLength() throws IOException {
        return logFile == null ? 0 : Files.size(logFile);
    }

    private static String newLog(long from) throws IOException {
        try (RandomAccessFile f = new RandomAccessFile(logFile.toFile(), "r")) {
            long len = f.length();
            if (len <= from) {
                return "";
            }
            byte[] buf = new byte[(int) (len - from)];
            f.seek(from);
            f.readFully(buf);
            return new String(buf, StandardCharsets.UTF_8);
        }
    }

    private static int fired(String text) {
        String needle = "Сценарий '" + SCENARIO + "' хаба " + HUB_ID + " сработал";
        int n = 0;
        for (int i = text.indexOf(needle); i >= 0; i = text.indexOf(needle, i + 1)) {
            n++;
        }
        return n;
    }

    private static List<String> errorLines(String text) {
        List<String> res = new ArrayList<>();
        Matcher m = Pattern.compile("(?m)^.* ERROR \\d+ ---.*$").matcher(text);
        while (m.find() && res.size() < 5) {
            res.add(m.group());
        }
        return res;
    }

    // ================================================================ вывод

    private static boolean waitUntil(Condition cond, int seconds) throws Exception {
        long end = System.currentTimeMillis() + seconds * 1000L;
        while (System.currentTimeMillis() < end) {
            if (cond.test()) {
                return true;
            }
            Thread.sleep(500);
        }
        return cond.test();
    }

    private static void step(String title) {
        System.out.println("\n== " + title);
    }

    private static void check(String name, boolean ok, String hint) {
        if (ok) {
            passed++;
            System.out.println("  [PASS] " + name);
        } else {
            failed++;
            System.out.println("  [FAIL] " + name + (hint == null ? "" : "  -> " + hint));
        }
    }

    private static void skip(String name) {
        System.out.println("  [SKIP] " + name);
    }
}
