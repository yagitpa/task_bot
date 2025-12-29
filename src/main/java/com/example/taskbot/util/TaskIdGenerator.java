package com.example.taskbot.util;

import com.example.taskbot.repository.TaskRepository;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Роль: генератор коротких, уникальных ID для задач (user-friendly)
 * Функция: генерирует последовательные числовые ID для задач, начиная с максимального ID в БД + 1
 * Инициализация: При старте приложения (@PostConstruct) загружает максимальный ID из БД
 * (принудительно с 1000)
 * Потокобезопасность: synchronized метод generateId()
 * Ответственность: гарантия уникальности ID задач
 */

@Component
public class TaskIdGenerator {

    private static final Logger log = LoggerFactory.getLogger(TaskIdGenerator.class);

    private final JdbcTemplate jdbcTemplate;
    private final TaskRepository taskRepository;

    public TaskIdGenerator(JdbcTemplate jdbcTemplate, TaskRepository taskRepository) {
        this.jdbcTemplate = jdbcTemplate;
        this.taskRepository = taskRepository;
    }

    @PostConstruct
    public void init() {
        log.info("TaskIdGenerator initialized");
    }

    public synchronized Long generateId() {
        try {
            // Используем sequence из базы данных
            Long nextVal = jdbcTemplate.queryForObject(
                    "SELECT nextval('task_id_seq')",
                    Long.class
            );

            log.debug("Generated new task ID from sequence: {}", nextVal);
            return nextVal;

        } catch (Exception e) {
            log.warn("Failed to get next value from sequence, falling back to max ID", e);

            Long maxId = taskRepository.findAll().stream()
                                       .mapToLong(task -> task.getTaskId() != null ? task.getTaskId() : 0)
                                       .max()
                                       .orElse(1000L);

            Long newId = maxId + 1;
            log.debug("Generated new task ID from fallback: {}", newId);
            return newId;
        }
    }

    public boolean isValidTaskId(String input) {
        try {
            Long id = Long.parseLong(input);
            return id > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}