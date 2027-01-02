package ru.yandex.practicum;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * Точка входа сервера обнаружения сервисов Eureka.
 * <p>
 * Реестр, в котором микросервисы регистрируются при запуске
 * и через который они находят адреса друг друга, что обеспечивает
 * service discovery в распределённой системе.
 */
@SpringBootApplication
@EnableEurekaServer
public class DiscoveryServer {

    /**
     * Запускает приложение Discovery Server (Eureka Server).
     *
     * @param args аргументы командной строки, передаваемые в Spring Boot
     */
    public static void main(String[] args) {
        SpringApplication.run(DiscoveryServer.class, args);
    }
}