package com.example.taskbot.model.exception;

public class PastDateTimeException extends TaskBotException {

    public PastDateTimeException() {
        super("Cannot create reminder in the past",
                "❌ Нельзя создавать напоминания в прошлом");
    }
}
