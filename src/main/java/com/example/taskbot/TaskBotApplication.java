package com.example.taskbot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Роль: Главный класс приложения, точка входа
 * Функция: запускает Spring Boot приложение, включает поддержку планировщика задач
 * (@EnableScheduling)
 * Зависимости: нет зависимостей от других классов проекта
 * Ключевые аннотации: @SpringBootApplication, @EnableScheduling
 */

@SpringBootApplication
@EnableScheduling
public class TaskBotApplication {

    public static void main(String[] args) {
        SpringApplication.run(TaskBotApplication.class, args);
    }
}