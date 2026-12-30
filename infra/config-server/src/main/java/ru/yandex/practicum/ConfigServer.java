package ru.yandex.practicum;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

/**
 * Точка входа сервера конфигурации Spring Cloud Config.
 * <p>
 * Раздаёт конфигурационные файлы микросервисам из директории
 * {@code infra/config-repo}, что позволяет управлять настройками
 * сервисов централизованно без их пересборки.
 */
@SpringBootApplication
@EnableConfigServer
public class ConfigServer{

    /**
     * Запускает приложение Config Server.
     *
     * @param args аргументы командной строки, передаваемые в Spring Boot
     */
    public static void main(String[] args) {
        SpringApplication.run(ConfigServer.class,args);
    }
}