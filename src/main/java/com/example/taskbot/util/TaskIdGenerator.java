package com.example.taskbot.util;

import com.example.taskbot.repository.TaskRepository;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class TaskIdGenerator {

    private static final Logger log = LoggerFactory.getLogger(TaskIdGenerator.class);
    private final TaskRepository taskRepository;
    private long currentId;

    public TaskIdGenerator(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @PostConstruct
    public void init() {
        long maxId = taskRepository.findAll().stream()
                                   .mapToLong(task -> task.getTaskId() != null ? task.getTaskId() : 0)
                                   .max()
                                   .orElse(1000L);

        currentId = maxId;
        log.info("TaskIdGenerator initialized with currentId: {}", currentId);
    }

    public synchronized Long generateId() {
        currentId++;
        log.debug("Generated new task ID: {}", currentId);
        return currentId;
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
