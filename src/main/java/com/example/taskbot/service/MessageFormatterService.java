package com.example.taskbot.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

import java.util.Locale;

/**
 * Роль: сервис форматирования текстовых сообщений
 * Функция: Получает шаблоны сообщений из properties-файла и форматирует их с переданными
 * параметрами
 * Зависимости: MessageSource (Spring)
 * Особенности: поддерживает локализацию, обработку ошибок форматирования
 * Ответственность: Единообразное форматирование всех сообщений бота
 */

@Service
public class MessageFormatterService {

    private static final Logger log = LoggerFactory.getLogger(MessageFormatterService.class);

    private final MessageSource messageSource;

    public MessageFormatterService(MessageSource messageSource) {
        this.messageSource = messageSource;
        log.info("MessageFormatterService initialized");
    }

    public String format(String messageKey, Object... args) {
        Locale locale = LocaleContextHolder.getLocale();
        if (locale == null) {
            locale = Locale.forLanguageTag("ru");
        }
        return format(messageKey, locale, args);
    }

    public String format(String messageKey, Locale locale, Object... args) {
        try {
            String pattern = messageSource.getMessage(messageKey, null, locale);
            if (pattern == null || pattern.isEmpty()) {
                log.warn("Message pattern not found for key: {}", messageKey);
                return messageKey;
            }

            if (args != null && args.length > 0) {
                return String.format(pattern, args);
            }
            return pattern;

        } catch (Exception e) {
            log.error("Error formatting message for key: {}", messageKey, e);
            StringBuilder sb = new StringBuilder(messageKey);
            if (args != null && args.length > 0) {
                sb.append(" [");
                for (int i = 0; i < args.length; i++) {
                    if (i > 0) sb.append(", ");
                    sb.append(args[i]);
                }
                sb.append("]");
            }
            return sb.toString();
        }
    }

    public String getMessage(String messageKey) {
        return format(messageKey);
    }

    public String getMessage(String messageKey, Locale locale) {
        return messageSource.getMessage(messageKey, null, locale);
    }
}