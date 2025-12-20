package com.example.taskbot.util;

import com.example.taskbot.model.dto.ParsedMessage;
import com.example.taskbot.model.exception.InvalidMessageFormatException;
import com.example.taskbot.model.exception.PastDateTimeException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Роль: парсер даты и времени из текста
 * Функция: извлекает дату/время и текст задачи из строк сообщения, валидирует формат и
 * корректность даты
 * Регулярное выражение: ^\d{2}\.\d{2}\.\d{4} \d{2}:\d{2} (.+)$
 * Формат даты: dd.mm.yyyy hh:mm
 * Ответственность: корректный парсинг и валидация даты/времени
 */

@Component
public class DateTimeParser {

    private static final Logger log = LoggerFactory.getLogger(DateTimeParser.class);
    private static final Pattern MESSAGE_PATTERN =
            Pattern.compile("^(\\d{2}\\.\\d{2}\\.\\d{4} \\d{2}:\\d{2}) (.+)$");
    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public ParsedMessage parseMessage(String message) {
        log.debug("Parsing message: {}", message);

        Matcher matcher = MESSAGE_PATTERN.matcher(message.trim());
        if (!matcher.matches()) {
            log.warn("Message does not match pattern: {}", message);
            throw new InvalidMessageFormatException(message);
        }

        String dateTimeStr = matcher.group(1);
        String text = matcher.group(2);

        try {
            LocalDateTime dateTime = LocalDateTime.parse(dateTimeStr, DATE_TIME_FORMATTER);

            if (dateTime.isBefore(LocalDateTime.now())) {
                log.warn("Past date time detected: {}", dateTime);
                throw new PastDateTimeException();
            }

            ParsedMessage parsedMessage = new ParsedMessage(dateTime, text);
            log.debug("Successfully parsed message: {}", parsedMessage);
            return parsedMessage;

        } catch (DateTimeParseException e) {
            log.error("Failed to parse date time: {}", dateTimeStr, e);
            throw new InvalidMessageFormatException(dateTimeStr);
        }
    }

    public String formatDateTime(LocalDateTime dateTime) {
        return dateTime.format(DATE_TIME_FORMATTER);
    }
}