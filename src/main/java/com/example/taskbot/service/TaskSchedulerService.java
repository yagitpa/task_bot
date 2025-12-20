package com.example.taskbot.service;

import com.example.taskbot.model.dto.ParsedMessage;
import com.example.taskbot.model.entity.Task;
import com.example.taskbot.repository.TaskRepository;
import com.example.taskbot.util.DateTimeParser;
import com.example.taskbot.util.TaskIdGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Роль: сервис управления задачами
 * Функция:создание, отмена, получение задач пользователя, форматирование списка задач
 * Зависимости: TaskRepository, TaskIdGenerator, MessageFormatterService, DateTimeParser
 * Ответственность: бизнес-логика работы с задачами (CRUD-операции)
 */

@Service
public class TaskSchedulerService {

    private static final Logger log = LoggerFactory.getLogger(TaskSchedulerService.class);

    @Autowired
    private MessageFormatterService messageFormatter;

    private final TaskRepository taskRepository;
    private final TaskIdGenerator taskIdGenerator;
    private final DateTimeParser dateTimeParser;

    public TaskSchedulerService(TaskRepository taskRepository,
                                TaskIdGenerator taskIdGenerator,
                                DateTimeParser dateTimeParser) {
        this.taskRepository = taskRepository;
        this.taskIdGenerator = taskIdGenerator;
        this.dateTimeParser = dateTimeParser;
        log.info("TaskSchedulerService initialized");
    }

    @Transactional
    public Task createTask(Long chatId, Long userId, String userName, ParsedMessage parsedMessage) {
        log.info("Creating task for user {}: {}", userId, parsedMessage);

        Long taskId = taskIdGenerator.generateId();
        Task task = new Task(taskId, chatId, userId, userName, parsedMessage.text(),
                parsedMessage.dateTime());

        Task savedTask = taskRepository.save(task);
        log.debug("Task created successfully: {}", savedTask.getTaskId());
        return savedTask;
    }

    @Transactional
    public boolean cancelTask(Long taskId, Long userId) {
        log.info("Canceling task {} for user {}", taskId, userId);

        return taskRepository.findByTaskIdAndUserId(taskId, userId)
                             .map(task -> {
                                 if (!task.isSent() && !task.isCanceled()) {
                                     task.setCanceled(true);
                                     taskRepository.save(task);
                                     log.debug("Task {} canceled successfully", taskId);
                                     return true;
                                 }
                                 log.debug("Task {} already sent or cancelled", taskId);
                                 return false;
                             })
                             .orElse(false);
    }

    @Transactional
    public int cancelAllUserTasks(Long userId) {
        log.info("Cancelling all tasks for user {}", userId);

        List<Task> activeTasks = taskRepository.findActiveTasksByUserId(userId);

        activeTasks.forEach(task -> {
            task.setCanceled(true);
            taskRepository.save(task);
        });

        log.debug("Cancelled {} tasks for user {}", activeTasks.size(), userId);
        return activeTasks.size();
    }

    public List<Task> getUserTasks(Long userId) {
        log.debug("Fetching tasks for user {}", userId);
        return taskRepository.findActiveTasksByUserId(userId);
    }

    public String formatTaskList(List<Task> tasks) {
        if (tasks.isEmpty()) {
            return messageFormatter.getMessage("no.tasks");
        }

        StringBuilder sb = new StringBuilder(messageFormatter.getMessage("task.list.header"));

        for (Task task : tasks) {
            String statusEmoji = task.isCanceled() ? "❌" : task.isSent() ? "✅" : "⏰";

            sb.append(String.format("%s *#%d*\n", statusEmoji, task.getTaskId()));

            String formattedTask = messageFormatter.format("task.format",
                    dateTimeParser.formatDateTime(task.getReminderTime()),
                    task.getMessage(),
                    dateTimeParser.formatDateTime(task.getCreatedAt())
            );

            sb.append(formattedTask);
        }
        return sb.toString();
    }

    public List<Task> getTasksForReminder(LocalDateTime now) {
        log.debug("Looking for tasks to remind at {}", dateTimeParser.formatDateTime(now));
        return taskRepository.findByReminderTimeBeforeAndSentFalseAndCanceledFalse(now);
    }

    @Transactional
    public void markTaskAsSent(Task task) {
        log.debug("Marking task {} as sent", task.getTaskId());
        task.setSent(true);
        taskRepository.save(task);
    }

    public Task getTask(Long taskId, Long userId) {
        log.debug("Getting task {} for user {}", taskId, userId);
        return taskRepository.findByTaskIdAndUserId(taskId, userId)
                             .orElse(null);
    }
}