package com.example.taskbot.service;

import com.example.taskbot.model.entity.Task;
import com.example.taskbot.repository.TaskRepository;
import com.example.taskbot.util.DateTimeParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Service
public class ReminderService {

    private static final Logger log = LoggerFactory.getLogger(ReminderService.class);
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final TaskSchedulerService taskSchedulerService;
    private final BotService botService;
    private final TaskRepository taskRepository;
    private final MessageSource messageSource;
    private final DateTimeParser dateTimeParser;

    @Value("${scheduler.cleanup-days:7}")
    private int cleanupDays;

    public ReminderService(TaskSchedulerService taskSchedulerService, BotService botService,
                           TaskRepository taskRepository, MessageSource messageSource,
                           DateTimeParser dateTimeParser) {
        this.taskSchedulerService = taskSchedulerService;
        this.botService = botService;
        this.taskRepository = taskRepository;
        this.messageSource = messageSource;
        this.dateTimeParser = dateTimeParser;
        log.info("ReminderService initialized");
    }

    @Scheduled(fixedDelayString = "${scheduler.fixed-delay:60000}")
    @Transactional
    public void checkAndSendReminders() {
        String currentTime = LocalDateTime.now().format(TIME_FORMATTER);
        log.debug("Checking for reminders at {}", currentTime);

        LocalDateTime now = LocalDateTime.now();
        List<Task> tasksToRemind = taskSchedulerService.getTasksForReminder(now);

        if (!tasksToRemind.isEmpty()) {
            log.info("Found {} tasks to remind at {}", tasksToRemind.size(), currentTime);
        }

        for (Task task : tasksToRemind) {
            try {
                sendReminder(task);
                taskSchedulerService.markTaskAsSent(task);
                log.info("Reminder sent for task {} to user {}", task.getTaskId(), task.getUserName());
            } catch (Exception e) {
                log.error("Failed to send reminder for task {}", task.getTaskId(), e);
            }
        }
    }

    private void sendReminder(Task task) {
        String reminderText = messageSource.getMessage("reminder.message",
                new Object[]{task.getMessage(), dateTimeParser.formatDateTime(task.getCreatedAt()),
                        task.getTaskId()}, Locale.forLanguageTag("ru-RU"));

        botService.sendMessage(task.getChatId(), reminderText);
    }

    @Scheduled(cron = "0 0 3 * * ?")
    @Transactional
    public void cleanupOldTasks() {
        log.info("Starting cleanup of old tasks");

        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(cleanupDays);
        int deletedTasksCount = 0;

        try {
            List<Task> oldTasks = taskRepository.findAll().stream()
                                                .filter(task -> task.isSent() &&
                                                        task.getReminderTime().isBefore(cutoffDate))
                                                .toList();

            for (Task task : oldTasks) {
                taskRepository.delete(task);
                deletedTasksCount++;
            }

            log.info("Cleanup completed. Deleted {} old tasks (older then {} days",
                    deletedTasksCount, cleanupDays);
        } catch (Exception e) {
            log.error("Error during cleanup", e);
        }
    }

    public String getStatistics() {
        long totalTasks = taskRepository.count();
        long activeTasks = taskRepository.findAll().stream()
                                         .filter(task -> !task.isSent() && !task.isCanceled())
                                         .count();
        long sentTasks = taskRepository.findAll().stream()
                                       .filter(Task::isSent)
                                       .count();
        long canceledTasks = taskRepository.findAll().stream()
                                           .filter(Task::isCanceled)
                                           .count();

        return messageSource.getMessage("statistics.format",
                new Object[]{totalTasks, activeTasks, sentTasks, canceledTasks},
                Locale.forLanguageTag("ru-RU"));
    }
}

