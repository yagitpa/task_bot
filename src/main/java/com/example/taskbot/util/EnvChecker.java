package com.example.taskbot.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Роль: проверка окружения при запуске
 * Функция: выводит в лог информацию о конфигурации бота (первые 10 символов токена, username)
 * при старте приложения
 * Исполнение: CommandLineRunner - запускается при старте Spring Boot
 * Ответственность: валидация конфигурации на раннем этапе
 */

@Component
public class EnvChecker implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(EnvChecker.class);

    @Value("${telegram.bot.token}")
    private String botToken;

    @Value("${telegram.bot.username}")
    private String botUsername;

    @Override
    public void run(String... args) {
        log.info("=== Environment Variables Check ===");
        log.info("Bot token configured: {}", botToken != null && !botToken.isEmpty() ? "YES" : "NO");
        log.info("Bot username: {}", botUsername);
        log.info("Token first 10 chars: {}", botToken != null ?
                botToken.substring(0, Math.min(10, botToken.length())) + "..." : "NULL");
        log.info("==================================");
    }
}