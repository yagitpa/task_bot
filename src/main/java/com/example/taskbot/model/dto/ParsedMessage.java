package com.example.taskbot.model.dto;

import java.time.LocalDateTime;

public record ParsedMessage(LocalDateTime dateTime, String text) {

    @Override
    public String toString() {
        return "ParsedMessage[dateTime=" + dateTime + ", text'" + text + "']";
    }
}
