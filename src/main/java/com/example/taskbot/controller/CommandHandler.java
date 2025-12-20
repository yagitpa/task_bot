package com.example.taskbot.controller;

import com.example.taskbot.bot.MessageSender;
import com.example.taskbot.model.dto.ParsedMessage;
import com.example.taskbot.model.exception.TaskBotException;
import com.example.taskbot.service.MessageFormatterService;
import com.example.taskbot.service.MessageParserService;
import com.example.taskbot.service.ReminderService;
import com.example.taskbot.service.TaskSchedulerService;
import com.example.taskbot.util.DateTimeParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Message;

/**
 * Роль: главный обработчик команд сообщений пользователя
 * Функция: Распознает команды, начинающиеся с "/" и обычные сообщения, делегирует обработку
 * соответствующим сервисам, формирует ответы пользователю
 * Зависимости: MessageSender, MessageParserService, TaskSchedulerService, ReminderService,
 * DateTimeParser, MessageFormatterService
 * Обрабатываемые команды: /start, /помощь, /задачи, /отменить, /отменитьвсе, /стат
 * Ответственность: маршрутизация и координация обработки пользовательских запросов
 */

@Component
public class CommandHandler {

    private static final Logger log = LoggerFactory.getLogger(CommandHandler.class);

    private final MessageSender messageSender;
    private final MessageParserService messageParserService;
    private final TaskSchedulerService taskSchedulerService;
    private final ReminderService reminderService;
    private final DateTimeParser dateTimeParser;

    @Autowired
    private MessageFormatterService messageFormatter;

    public CommandHandler(MessageSender messageSender,
                          MessageParserService messageParserService,
                          TaskSchedulerService taskSchedulerService,
                          ReminderService reminderService,
                          DateTimeParser dateTimeParser) {
        this.messageSender = messageSender;
        this.messageParserService = messageParserService;
        this.taskSchedulerService = taskSchedulerService;
        this.reminderService = reminderService;
        this.dateTimeParser = dateTimeParser;
        log.info("CommandHandler initialized");
    }

    public void handleMessage(Message message) {
        String text = message.getText();
        Long chatId = message.getChatId();
        Long userId = message.getFrom().getId();
        String userName = message.getFrom().getFirstName();

        try {
            if (text.startsWith("/")) {
                handleCommand(text, chatId, userId);
            } else if (messageParserService.isTaskMessage(text)) {
                handleTaskMessage(text, chatId, userId, userName);
            } else {
                sendHelpMessage(chatId);
            }
        } catch (TaskBotException e) {
            messageSender.sendMessage(chatId, e.getUserMessage());
        } catch (Exception e) {
            log.error("Error handling message from user {}", userId, e);
            messageSender.sendMessage(chatId,
                    messageFormatter.getMessage("error.general"));
        }
    }

    private void handleCommand(String command, Long chatId, Long userId) {
        log.debug("Handling command from user {}: {}", userId, command);

        String[] parts = command.split("\\s+", 2);
        String cmd = parts[0].toLowerCase();

        switch (cmd) {
            case "/start":
                sendWelcomeMessage(chatId);
                break;
            case "/помощь":
                sendHelpMessage(chatId);
                break;
            case "/задачи":
                handleMyTasks(chatId, userId);
                break;
            case "/отменить":
                handleCancelCommand(chatId, userId, parts);
                break;
            case "/отменитьвсе":
                handleCancelAllCommand(chatId, userId);
                break;
            case "/стат":
                handleStatsCommand(chatId);
                break;
            default:
                sendUnknownCommandMessage(chatId);
        }
    }

    private void handleTaskMessage(String text, Long chatId, Long userId, String userName) {
        log.debug("Handling task message from user {}: {}", userId, text);

        ParsedMessage parsedMessage = messageParserService.parseTaskMessage(text);
        var task = taskSchedulerService.createTask(chatId, userId, userName, parsedMessage);

        String successMessage = messageFormatter.format("task.created.format",
                task.getTaskId(),
                parsedMessage.text(),
                dateTimeParser.formatDateTime(parsedMessage.dateTime()),
                task.getTaskId());

        messageSender.sendMessage(chatId, successMessage);
        log.info("Task created for user {}: ID={}", userId, task.getTaskId());
    }

    private void handleMyTasks(Long chatId, Long userId) {
        log.debug("Fetching tasks for user: {}", userId);

        var tasks = taskSchedulerService.getUserTasks(userId);
        String response = taskSchedulerService.formatTaskList(tasks);
        messageSender.sendMessage(chatId, response);
    }

    private void handleCancelCommand(Long chatId, Long userId, String[] parts) {
        log.debug("Canceling task for user: {}", userId);

        if (parts.length < 2) {
            messageSender.sendMessage(chatId,
                    messageFormatter.getMessage("error.invalid.task.id"));
            return;
        }

        String taskIdStr = parts[1].trim();

        try {
            Long taskId = Long.parseLong(taskIdStr);
            boolean cancelled = taskSchedulerService.cancelTask(taskId, userId);

            if (cancelled) {
                String message = messageFormatter.format("task.canceled", taskId);
                messageSender.sendMessage(chatId, message);
                log.info("Task {} cancelled by user {}", taskId, userId);
            } else {
                String message = messageFormatter.format("error.task.not.found", taskId);
                messageSender.sendMessage(chatId, message);
            }
        } catch (NumberFormatException e) {
            messageSender.sendMessage(chatId,
                    messageFormatter.getMessage("error.invalid.task.id"));
        }
    }

    private void handleCancelAllCommand(Long chatId, Long userId) {
        log.debug("Canceling all tasks for user: {}", userId);

        int cancelledCount = taskSchedulerService.cancelAllUserTasks(userId);

        if (cancelledCount > 0) {
            String message = messageFormatter.format("all.tasks.canceled", cancelledCount);
            messageSender.sendMessage(chatId, message);
            log.info("All tasks ({} tasks) cancelled for user {}", cancelledCount, userId);
        } else {
            messageSender.sendMessage(chatId,
                    messageFormatter.getMessage("no.active.tasks"));
        }
    }

    private void handleStatsCommand(Long chatId) {
        log.debug("Handling stats command");
        String stats = reminderService.getStatistics();
        messageSender.sendMessage(chatId, stats);
    }

    private void sendWelcomeMessage(Long chatId) {
        messageSender.sendMessage(chatId,
                messageFormatter.getMessage("welcome.message"));
    }

    private void sendHelpMessage(Long chatId) {
        messageSender.sendMessage(chatId,
                messageFormatter.getMessage("help.message"));
    }

    private void sendUnknownCommandMessage(Long chatId) {
        messageSender.sendMessage(chatId,
                messageFormatter.getMessage("error.unknown.command"));
    }
}