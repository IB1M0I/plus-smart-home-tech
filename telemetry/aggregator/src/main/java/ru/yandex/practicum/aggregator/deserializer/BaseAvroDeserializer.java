package ru.yandex.practicum.aggregator.deserializer;

import org.apache.avro.Schema;
import org.apache.avro.io.BinaryDecoder;
import org.apache.avro.io.DatumReader;
import org.apache.avro.io.DecoderFactory;
import org.apache.avro.specific.SpecificDatumReader;
import org.apache.avro.specific.SpecificRecordBase;
import org.apache.kafka.common.errors.SerializationException;
import org.apache.kafka.common.serialization.Deserializer;

/**
 * Базовый десериализатор Avro-записей для Kafka.
 * <p>
 * Десериализует байты в объекты {@link SpecificRecordBase}
 * по переданной Avro-схеме.
 *
 * @param <T> тип Avro-записи
 */
public class BaseAvroDeserializer<T extends SpecificRecordBase> implements Deserializer<T> {
    private final DecoderFactory decoderFactory;
    private final DatumReader<T> reader;

    /**
     * Создаёт десериализатор с фабрикой декодеров по умолчанию.
     *
     * @param schema Avro-схема записи
     */
    public BaseAvroDeserializer(Schema schema) {
        this(DecoderFactory.get(), schema);
    }

    /**
     * Создаёт десериализатор с указанной фабрикой декодеров.
     *
     * @param decoderFactory фабрика бинарных декодеров Avro
     * @param schema         Avro-схема записи
     */
    public BaseAvroDeserializer(DecoderFactory decoderFactory, Schema schema) {
        this.decoderFactory = decoderFactory;
        this.reader = new SpecificDatumReader<>(schema);
    }

    /**
     * Десериализует байты в Avro-запись.
     *
     * @param topic топик, из которого прочитаны данные
     * @param data  сериализованные байты
     * @return десериализованная запись или {@code null}, если данные пусты
     * @throws SerializationException при ошибке десериализации
     */
    @Override
    public T deserialize(String topic, byte[] data) {
        if (data == null) {
            return null;
        }
        try {
            BinaryDecoder decoder = decoderFactory.binaryDecoder(data, null);
            return reader.read(null, decoder);
        } catch (Exception e) {
            throw new SerializationException(
                    "Ошибка десериализации данных из топика [" + topic + "]", e);
        }
    }
}
