package com.example.taskbot.bot;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.DefaultBotOptions;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

/**
 * Роль: обертка для Telegram Bot API
 * Функция: Инициализирует и управляет жизненным циклом Telegram бота, регистрирует бота в
 * Telegram API, предоставляет доступ к экземпляру бота другим компонентам
 * Зависимости: UpdateReceiver, конфигурационные параметры (токен, username)
 * Жизненный цикл: @PostConstruct запускает бота, @PreDestroy останавливает
 * Ответственность: Безопасная инициализация/деинициализация бота
 */

@Component
public class TelegramBotFacade {

    private static final Logger log = LoggerFactory.getLogger(TelegramBotFacade.class);

    private final String botToken;
    private final String botUsername;
    private final UpdateReceiver updateReceiver;
    private TelegramLongPollingBot bot;
    private DefaultBotSession session;

    public TelegramBotFacade(@Value("${telegram.bot.token}") String botToken,
                             @Value("${telegram.bot.username}") String botUsername,
                             @Lazy UpdateReceiver updateReceiver) {
        this.botToken = botToken;
        this.botUsername = botUsername;
        this.updateReceiver = updateReceiver;
    }

    @PostConstruct
    public void start() throws TelegramApiException {
        log.info("Starting Telegram bot: {}", botUsername);

        if (botToken == null || botToken.isEmpty() || botToken.equals("ВАШ_ТОКЕН_БОТА")) {
            throw new IllegalArgumentException("Telegram bot token is not configured.");
        }

        if (botUsername == null || botUsername.isEmpty() || botUsername.equals("ВАШ_USERNAME_БОТА")) {
            throw new IllegalArgumentException("Telegram bot username is not configured.");
        }

        bot = new TelegramLongPollingBot(new DefaultBotOptions(), botToken) {
            @Override
            public void onUpdateReceived(Update update) {
                updateReceiver.receive(update);
            }

            @Override
            public String getBotUsername() {
                return botUsername;
            }
        };

        TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
        session = (DefaultBotSession) botsApi.registerBot(bot);

        log.info("Telegram bot started successfully: {}", botUsername);
    }

    @PreDestroy
    public void stop() {
        log.info("Stopping Telegram bot...");
        if (session != null && session.isRunning()) {
            session.stop();
        }
    }

    public TelegramLongPollingBot getBot() {
        return bot;
    }
}