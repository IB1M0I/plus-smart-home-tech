package ru.yandex.practicum.aggregator.service;

import org.apache.avro.io.BinaryEncoder;
import org.apache.avro.io.EncoderFactory;
import org.apache.avro.specific.SpecificDatumWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * Вспомогательный сервис сериализации Avro-записей в байты.
 */
@Service
public class AggregatorService {

    /**
     * Сериализует Avro-запись в байты с помощью {@link SpecificDatumWriter}.
     *
     * @param record Avro-запись
     * @param <T>    тип Avro-записи
     * @return сериализованные байты
     */
    public <T> byte[] convertAvroToBytes(T record) {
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
