package com.example.taskbot.service;

import com.example.taskbot.controller.CommandHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.Update;

@Service
public class UpdateDispatcher extends TelegramLongPollingBot {

    private static final Logger log = LoggerFactory.getLogger(UpdateDispatcher.class);

    private final CommandHandler commandHandler;
    private final String botUsername;
    private final String botToken;

    public UpdateDispatcher(@Value("${telegram.bot.token}") String botToken,
                            @Value("${telegram.bot.username}") String botUsername,
                            CommandHandler commandHandler) {
        super(botToken);
        this.botToken = botToken;
        this.botUsername = botUsername;
        this.commandHandler = commandHandler;
        log.info("UpdateDispatcher initialized");
    }

    @Override
    public void onUpdateReceived(Update update) {
        log.debug("Received update ID: {}", update.getUpdateId());

        if (update.hasMessage() && update.getMessage().hasText()) {
            try {
                commandHandler.handleMessage(update.getMessage());
            } catch (Exception e) {
                log.error("Error handling message from user {} in chat {}",
                        update.getMessage().getFrom().getId(),
                        update.getMessage().getChatId(), e);
            }
        }
    }

    @Override
    public String getBotUsername() {
        return botUsername;
    }
}