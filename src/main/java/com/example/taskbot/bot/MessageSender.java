package com.example.taskbot.bot;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

/**
 * Роль: сервис отправки сообщений в Telegram
 * Функция: отправляет форматированные сообщения пользователям, обрабатывает ошибки отправки,
 * поддерживает Markdown-форматирование
 * Зависимости: TelegramBotFacade (для получения экземпляра бота)
 * Ответственность: Надежная доставка сообщений с обработкой исключений
 */

@Service
public class MessageSender {

    private static final Logger log = LoggerFactory.getLogger(MessageSender.class);

    private final TelegramBotFacade telegramBotFacade;

    public MessageSender(TelegramBotFacade telegramBotFacade) {
        this.telegramBotFacade = telegramBotFacade;
        log.info("MessageSender initialized");
    }

    public void sendMessage(Long chatId, String text) {
        sendMessage(chatId, text, true);
    }

    public void sendMessage(Long chatId, String text, boolean enableMarkdown) {
        try {
            SendMessage message = new SendMessage();
            message.setChatId(chatId.toString());
            message.setText(text);
            if (enableMarkdown) {
                message.enableMarkdown(true);
            }

            telegramBotFacade.getBot().execute(message);
            log.debug("Message sent to chat {}: {}", chatId, shortenText(text));
        } catch (TelegramApiException e) {
            log.error("Failed to send message in chat {}", chatId, e);
        }
    }

    private String shortenText(String text) {
        if (text == null) return "null";
        if (text.length() <= 100) return text;
        return text.substring(0, 95) + "...";
    }
}