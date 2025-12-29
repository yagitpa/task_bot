package com.example.taskbot.model.exception;

/**
 * Роль: Базовое пользовательское исключение приложения
 * Функция: Обертка для исключений с двумя сообщениями - для логирования (техническое) и для
 * пользователя (понятное)
 * Наследование: Все специфичные исключения наследуются от этого класса
 * Использование: Унифицированная обработка ошибок в приложении
 */

public class TaskBotException extends RuntimeException {

    private final String userMessage;

    public TaskBotException(String message, String userMessage) {
        super(message);
        this.userMessage = userMessage;
    }

    public TaskBotException(String message, String userMessage, Throwable cause) {
        super(message, cause);
        this.userMessage = userMessage;
    }

    public String getUserMessage() {
        return userMessage;
    }
}