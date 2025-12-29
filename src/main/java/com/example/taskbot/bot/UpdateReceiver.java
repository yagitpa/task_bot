package com.example.taskbot.bot;

import com.example.taskbot.controller.CommandHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.objects.Update;

/**
 * Роль: приемник входящих сообщений от Telegram
 * Функция: Получает обновления от Telegram API, фильтрует только текстовые сообщения, передает
 * их дальше по цепочке обработки
 * Зависимости: CommandHandler
 * Ответственность: Первичная фильтрация и маршрутизация входящих сообщений
 */

@Service
public class UpdateReceiver {

    private static final Logger log = LoggerFactory.getLogger(UpdateReceiver.class);

    private final CommandHandler commandHandler;

    public UpdateReceiver(@Lazy CommandHandler commandHandler) {
        this.commandHandler = commandHandler;
        log.info("UpdateReceiver initialized");
    }

    public void receive(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            log.debug("Received message from user {}: {}",
                    update.getMessage().getFrom().getId(),
                    update.getMessage().getText());
            commandHandler.handleMessage(update.getMessage());
        }
    }
}