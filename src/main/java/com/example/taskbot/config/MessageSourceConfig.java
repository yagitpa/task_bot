package com.example.taskbot.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;

import java.util.Locale;

/**
 * Роль: конфигурация системы локализации сообщений
 * Функция: настраивает MessageSource для загрузки текстовых сообщений из properties-файла,
 * устанавливает кодировку UTF-8 и локаль по умолчанию (русскую)
 * Зависимости: нет
 * Ответственность: Обеспечение корректной работы системы локализации
 */

@Configuration
public class MessageSourceConfig {

    @Value("${spring.messages.encoding:UTF-8}")
    private String encoding;

    @Bean
    public MessageSource messageSource() {
        ReloadableResourceBundleMessageSource messageSource =
                new ReloadableResourceBundleMessageSource();
        messageSource.setBasename("classpath:messages");
        messageSource.setDefaultEncoding(encoding);
        messageSource.setDefaultLocale(new Locale("ru"));
        messageSource.setFallbackToSystemLocale(false);
        return messageSource;
    }
}