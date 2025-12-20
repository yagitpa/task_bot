package com.example.taskbot.model.exception;

/**
 * Роль: исключение при неверном формате сообщения
 * Функция: Выбрасывается когда пользователь отправляет сообщение в невалидном формате
 * Пример срабатывания: "привет" вместо "20.12.2025 15:00 Записаться в парикмахерскую"
 */

public class InvalidMessageFormatException extends TaskBotException {

    public InvalidMessageFormatException(String message) {
        super("Invalid message format: " + message,
                "❌ Неверный формат сообщения. \nИспользуйте: ДД.ММ.ГГГГ ЧЧ:ММ Текст задачи");
    }
}