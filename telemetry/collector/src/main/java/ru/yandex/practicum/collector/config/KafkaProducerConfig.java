package ru.yandex.practicum.collector.config;

import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

/**
 * Конфигурация Kafka-продюсера.
 * <p>
 * Создаёт бин {@link Producer} для отправки событий,
 * сериализованных в Avro, в топики Kafka.
 */
@Configuration
public class KafkaProducerConfig {

    /**
     * Создаёт Kafka-продюсер с сериализаторами {@code String} и {@code byte[]}.
     *
     * @return настроенный экземпляр {@link Producer}
     */
    @Bean
    public Producer<String, byte[]> kafkaProducer() {
        Map<String, Object> config = new HashMap<>();

        config.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
        config.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, "org.apache.kafka.common.serialization.StringSerializer");
        config.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, "org.apache.kafka.common.serialization.ByteArraySerializer");

        return new KafkaProducer<>(config);
    }
}