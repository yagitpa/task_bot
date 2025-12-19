package com.example.taskbot.model.exception;

public class InvalidMessageFormatException extends TaskBotException {

    public InvalidMessageFormatException(String message) {
        super("Invalid message format: " + message,
                "❌ Неверный формат сообщения. \nИспользуйте: ДД.ММ.ГГГГ ЧЧ:ММ Текст задачи");
    }
}
