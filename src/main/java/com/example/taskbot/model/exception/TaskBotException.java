package com.example.taskbot.model.exception;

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
