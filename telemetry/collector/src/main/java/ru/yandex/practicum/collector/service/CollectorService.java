package ru.yandex.practicum.collector.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.avro.io.BinaryEncoder;
import org.apache.avro.io.EncoderFactory;
import org.apache.avro.specific.SpecificDatumWriter;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.collector.mapper.HubEventMapper;
import ru.yandex.practicum.collector.mapper.SensorEventMapper;
import ru.yandex.practicum.grpc.telemetry.event.HubEventProto;
import ru.yandex.practicum.grpc.telemetry.event.SensorEventProto;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * Сервис обработки событий от датчиков и хабов.
 * <p>
 * Преобразует protobuf-события в Avro-модель и отправляет
 * сериализованные записи в соответствующие топики Kafka.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CollectorService {

    private final Producer<String, byte[]> producer;
    private final SensorEventMapper sensorMapper;
    private final HubEventMapper hubMapper;

    /** Топик Kafka для событий датчиков. */
    private static final String SENSOR_TOPIC = "telemetry.sensors.v1";
    /** Топик Kafka для событий хабов. */
    private static final String HUB_TOPIC = "telemetry.hubs.v1";

    /**
     * Обрабатывает событие датчика: преобразует его в Avro
     * и отправляет в топик {@value #SENSOR_TOPIC}.
     *
     * @param event событие датчика
     */
    public void processSensorEvent(SensorEventProto event) {
        var avroEvent = sensorMapper.mapToAvro(event);
        byte[] bytes = convertAvroToBytes(avroEvent);

        ProducerRecord<String, byte[]> record = new ProducerRecord<>(SENSOR_TOPIC, avroEvent.getId(), bytes);
        producer.send(record);
        log.info("Sent sensor event to {}", SENSOR_TOPIC);
    }

    /**
     * Обрабатывает событие хаба: преобразует его в Avro
     * и отправляет в топик {@value #HUB_TOPIC}.
     *
     * @param event событие хаба
     */
    public void processHubEvent(HubEventProto event) {
        var avroEvent = hubMapper.mapToAvro(event);
        byte[] bytes = convertAvroToBytes(avroEvent);

        ProducerRecord<String, byte[]> record = new ProducerRecord<>(HUB_TOPIC, avroEvent.getHubId(), bytes);
        producer.send(record);
        log.info("Sent hub event to {}", HUB_TOPIC);
    }

    /**
     * Сериализует Avro-запись в байты с помощью {@link SpecificDatumWriter}.
     *
     * @param record Avro-запись
     * @param <T>    тип Avro-записи
     * @return сериализованные байты
     */
    private <T> byte[] convertAvroToBytes(T record) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            SpecificDatumWriter<T> writer = new SpecificDatumWriter<>((Class<T>) record.getClass());
            BinaryEncoder encoder = EncoderFactory.get().binaryEncoder(out, null);
            writer.write(record, encoder);
            encoder.flush();
            return out.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Error serializing Avro record", e);
        }
    }
}