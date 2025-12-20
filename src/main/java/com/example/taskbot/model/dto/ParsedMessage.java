package com.example.taskbot.model.dto;

import java.time.LocalDateTime;

/**
 * Роль: DTO для распарсенного сообщения пользователя
 * Функция: Хранит результат парсинга сообщения - дату/время напоминания и текст задачи
 * Использование: Передача данных между DateTimeParser и сервисами создания задач
 * Особенности: неизменяемый record-класс, thread-safe
 */

public record ParsedMessage(LocalDateTime dateTime, String text) {

    @Override
    public String toString() {
        return "ParsedMessage[dateTime=" + dateTime + ", text='" + text + "']";
    }
}