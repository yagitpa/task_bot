package com.example.taskbot.config;

import com.example.taskbot.service.BotService;
import com.example.taskbot.service.UpdateDispatcher;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

@Configuration
public class BotConfig {

    @Bean
    public TelegramBotsApi telegramBotsApi(UpdateDispatcher updateDispatcher) throws TelegramApiException {
        TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
        botsApi.registerBot(updateDispatcher);
        return botsApi;
    }

    @Bean
    public BotService botService(@Value("${telegram.bot.token}") String token,
                                 @Value("${telegram.bot.username}") String username) {
        return new BotService(token, username);
    }
}