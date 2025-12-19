package com.example.taskbot.service;

import com.example.taskbot.model.dto.ParsedMessage;
import com.example.taskbot.model.entity.Task;
import com.example.taskbot.repository.TaskRepository;
import com.example.taskbot.util.DateTimeParser;
import com.example.taskbot.util.TaskIdGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Service
public class TaskSchedulerService {

    private static final Logger log = LoggerFactory.getLogger(TaskSchedulerService.class);

    private final TaskRepository taskRepository;
    private final TaskIdGenerator taskIdGenerator;
    private final MessageSource messageSource;
    private final DateTimeParser dateTimeParser;

    public TaskSchedulerService(TaskRepository taskRepository, TaskIdGenerator taskIdGenerator,
                                MessageSource messageSource, DateTimeParser dateTimeParser) {
        this.taskRepository = taskRepository;
        this.taskIdGenerator = taskIdGenerator;
        this.messageSource = messageSource;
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
            return messageSource.getMessage("no.tasks", null, Locale.forLanguageTag("ru-RU"));
        }

        StringBuilder sb = new StringBuilder(
                messageSource.getMessage("task.list.header",
                        null, Locale.forLanguageTag("ru-RU")));

        for (Task task : tasks) {
            String statusEmoji = task.isCanceled() ? "❌" : task.isSent() ? "✅" : "⏰";

            sb.append(String.format("%s *#%d*\n", statusEmoji, task.getTaskId()));

            String taskFormat = messageSource.getMessage("task.format",
                    null, Locale.forLanguageTag("ru-RU"));
            String formattedTask = String.format(taskFormat,
                    dateTimeParser.formatDateTime(task.getReminderTime()),
                    task.getMessage(),
                    dateTimeParser.formatDateTime(task.getCreatedAt()));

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

    public long getActiveTaskCount(Long userId) {
        log.debug("Counting active tasks for user {}", userId);
        return taskRepository.findActiveTasksByUserId(userId).size();
    }

    public long getTotalTaskCount(Long userId) {
        log.debug("Counting all tasks for user {}", userId);
        return taskRepository.findByUserIdAndCanceledFalseAndSentFalseOrderByReminderTime(userId)
                             .size();
    }
}
