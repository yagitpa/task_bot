package com.example.taskbot.service;

import com.example.taskbot.model.dto.ParsedMessage;
import com.example.taskbot.util.DateTimeParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Роль: сервис парсинга входящих сообщений
 * Функция: Определяет тип сообщения (команда или задача), вызывает DateTimeParser для парсинга
 * даты/времени.
 * Зависимости: DateTimeParser
 * Ответственность: валидация и классификация входящих сообщений
 */

@Service
public class MessageParserService {

    private static final Logger log = LoggerFactory.getLogger(MessageParserService.class);

    private final DateTimeParser dateTimeParser;

    public MessageParserService(DateTimeParser dateTimeParser) {
        this.dateTimeParser = dateTimeParser;
    }

    public ParsedMessage parseTaskMessage(String message) {
        log.info("Parsing task message: {}", message);
        return dateTimeParser.parseMessage(message);
    }

    public boolean isTaskMessage(String message) {
        String trimmed = message.trim();
        return !trimmed.startsWith("/") && trimmed.matches("^\\d{2}\\.\\d{2}\\.\\d{4} \\d{2}:\\d{2} .+$");
    }
}