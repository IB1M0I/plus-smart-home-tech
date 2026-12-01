package ru.yandex.practicum.collector.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.avro.io.BinaryEncoder;
import org.apache.avro.io.EncoderFactory;
import org.apache.avro.specific.SpecificDatumWriter;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.collector.dto.hub.HubEventDto;
import ru.yandex.practicum.collector.dto.sensor.SensorEventDto;
import ru.yandex.practicum.collector.mapper.HubEventMapper;
import ru.yandex.practicum.collector.mapper.SensorEventMapper;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * Сервис для обработки событий от датчиков и хабов.
 * Преобразует DTO события в Avro формат и отправляет в Kafka.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CollectorService {

    private final Producer<String, byte[]> producer;
    private final SensorEventMapper sensorMapper;
    private final HubEventMapper hubMapper;

    private static final String SENSOR_TOPIC = "telemetry.sensors.v1";
    private static final String HUB_TOPIC = "telemetry.hubs.v1";

    /**
     * Обрабатывает событие от датчика.
     * Преобразует DTO в Avro и отправляет в Kafka топик для сенсоров.
     *
     * @param event событие датчика
     */
    public void processSensorEvent(SensorEventDto event) {
        var avroEvent = sensorMapper.mapToAvro(event);
        byte[] bytes = convertAvroToBytes(avroEvent);

        ProducerRecord<String, byte[]> record = new ProducerRecord<>(SENSOR_TOPIC, avroEvent.getId(), bytes);
        producer.send(record);
        log.info("Sent sensor event to {}", SENSOR_TOPIC);
    }

    /**
     * Обрабатывает событие от хаба.
     * Преобразует DTO в Avro и отправляет в Kafka топик для хабов.
     *
     * @param event событие хаба
     */
    public void processHubEvent(HubEventDto event) {
        var avroEvent = hubMapper.mapToAvro(event);
        byte[] bytes = convertAvroToBytes(avroEvent);

        ProducerRecord<String, byte[]> record = new ProducerRecord<>(HUB_TOPIC, avroEvent.getHubId(), bytes);
        producer.send(record);
        log.info("Sent hub event to {}", HUB_TOPIC);
    }

    /**
     * Универсальный метод для превращения любого Avro-объекта в байты.
     *
     * @param record Avro запись
     * @param <T> тип записи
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