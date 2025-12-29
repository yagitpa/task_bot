package com.example.taskbot.model.exception;

/**
 * Роль: исключения при указании прошедшей даты
 * Функция: Выбрасывается когда пользователь пытается создать напоминание на прошедшее время
 * Пример срабатывания: "19.02.1861 10:00 Подписать Манифест об отмене крепостного права"
 */

public class PastDateTimeException extends TaskBotException {

    public PastDateTimeException() {
        super("Cannot create reminder in the past",
                "❌ Нельзя создавать напоминания в прошлом");
    }
}