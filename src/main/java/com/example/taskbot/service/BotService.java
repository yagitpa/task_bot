package com.example.taskbot.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

@Service
public class BotService extends TelegramLongPollingBot {

    private static final Logger log = LoggerFactory.getLogger(BotService.class);

    private final String botUsername;

    public BotService(@Value("${telegram.bot.token}") String botToken,
                      @Value("${telegram.bot.username}") String botUsername) {
        super(botToken);
        this.botUsername = botUsername;
        log.info("BotService initialized for bot: {}", botUsername);
    }

    // Обработку перенес в отдельный сервис, возникала рекурсия
    // CommandHandler -> BotService -> CommandHandler
    @Override
    public void onUpdateReceived(Update update) {
        log.debug("Received update ID: {}", update.getUpdateId());
    }

    @Override
    public String getBotUsername() {
        return botUsername;
    }

    public void sendMessage(Long chatId, String text) {
        try {
            SendMessage message = new SendMessage();
            message.setChatId(chatId.toString());
            message.setText(text);
            message.enableMarkdown(true);

            execute(message);
            log.debug("Message sent to chat {}: {}", chatId, shortenText(text));
        } catch (TelegramApiException e) {
            log.error("Failed to send message in chat {}", chatId, e);
        }
    }

    private String shortenText(String text) {
        if (text.length() <= 100) {
            return text;
        }
        return text.substring(0, 95) + "...";
    }

    public String getBotInfo() {
        try {
            var me = getMe();
            String info = String.format("%s (@%s)", me.getFirstName(), me.getUserName());
            log.info("Bot info: {}", info);
            return info;
        } catch (TelegramApiException e) {
            log.error("Failed to get bot info", e);
            return "Bot info unavailable";
        }
    }
}