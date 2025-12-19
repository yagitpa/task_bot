package com.example.taskbot.controller;

import com.example.taskbot.model.dto.ParsedMessage;
import com.example.taskbot.model.exception.TaskBotException;
import com.example.taskbot.service.BotService;
import com.example.taskbot.service.MessageParserService;
import com.example.taskbot.service.ReminderService;
import com.example.taskbot.service.TaskSchedulerService;
import com.example.taskbot.util.DateTimeParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Message;

import java.util.Locale;

@Component
public class CommandHandler {

    private static final Logger log = LoggerFactory.getLogger(CommandHandler.class);

    private final BotService botService;
    private final MessageParserService messageParserService;
    private final TaskSchedulerService taskSchedulerService;
    private final ReminderService reminderService;
    private final DateTimeParser dateTimeParser;
    private final MessageSource messageSource;

    public CommandHandler(BotService botService, MessageParserService messageParserService,
                          TaskSchedulerService taskSchedulerService, ReminderService reminderService,
                          DateTimeParser dateTimeParser, MessageSource messageSource) {
        this.botService = botService;
        this.messageParserService = messageParserService;
        this.taskSchedulerService = taskSchedulerService;
        this.reminderService = reminderService;
        this.dateTimeParser = dateTimeParser;
        this.messageSource = messageSource;
        log.info("CommandHandler initialized");
    }

    public void handleMessage(Message message) {
        String text = message.getText();
        Long chatId = message.getChatId();
        Long userId = message.getFrom().getId();
        String userName = message.getFrom().getUserName();
        String firstName = message.getFrom().getFirstName();

        String userInfo = String.format("%s (%s)", firstName, userName != null ? "@" + userName :
                "no username");
        log.info("Processing message from {} [{}]: {}", userInfo, userId, text);

        try {
            if (text.startsWith("/")) {
                handleCommand(text, chatId, userId, userInfo);
            } else if (messageParserService.isTaskMessage(text)) {
                handleTaskMessage(text, chatId, userId, userInfo);
            } else {
                sendHelpMessage(chatId);
            }
        } catch (TaskBotException e) {
            log.warn("Task bot exception for user {}: {}", userId, e.getUserMessage());
            botService.sendMessage(chatId, e.getUserMessage());
        } catch (Exception e) {
            log.error("Unexpected error handling message from user {}", userId, e);
            botService.sendMessage(chatId, messageSource.getMessage("error.general", null,
                    Locale.forLanguageTag("ru-RU")));
        }
    }

    private void handleCommand(String command, Long chatId, Long userId, String userInfo) {
        log.debug("Handling command from {}: {}", userInfo, command);

        String[] parts = command.split("\\s+", 2);
        String cmd = parts[0].toLowerCase();

        switch (cmd) {
            case "/start":
                sendWelcomeMessage(chatId);
                break;
            case "/help":
                sendHelpMessage(chatId);
                break;
            case "/mytasks":
                handleMyTasks(chatId, userId);
                break;
            case "/cancel":
                handleCancelCommand(chatId, userId, parts);
                break;
            case "/cancelall":
                handleCancelAllCommand(chatId, userId);
                break;
            case "/stats":
                handleStatsCommand(chatId);
                break;
            default:
                sendUnknownCommandMessage(chatId);
        }
    }

    private void handleTaskMessage(String text, Long chatId, Long userId, String userInfo) {
        log.debug("Handling task message from {}: {}", userInfo, text);

        ParsedMessage parsedMessage = messageParserService.parseTaskMessage(text);
        var task = taskSchedulerService.createTask(chatId, userId, userInfo, parsedMessage);

        String successMessage = messageSource.getMessage("task.created",
                new Object[]{
                      task.getTaskId(),
                      parsedMessage.text(),
                      dateTimeParser.formatDateTime(parsedMessage.dateTime()),
                      task.getTaskId()
                }, Locale.forLanguageTag("re-RU"));

        botService.sendMessage(chatId, successMessage);
        log.info("Task created for {}: ID={}, Time={}", userInfo, task.getTaskId(), parsedMessage.dateTime());
    }

    private void handleMyTasks(Long chatId, Long userId) {
        log.debug("Handling mytasks command for user: {}", userId);

        var tasks = taskSchedulerService.getUserTasks(userId);
        String response = taskSchedulerService.formatTaskList(tasks);
        botService.sendMessage(chatId, response);
    }

    private void handleCancelCommand(Long chatId, Long userId, String[] parts) {
        log.debug("Handling cancel command for user: {}", userId);

        if (parts.length < 2) {
            botService.sendMessage(chatId, messageSource.getMessage("error.invalid.task.id",
                    null, Locale.forLanguageTag("ru-RU")));
            return;
        }

        String taskIdStr = parts[1].trim();

        try {
            Long taskId = Long.parseLong(taskIdStr);
            boolean cancelled = taskSchedulerService.cancelTask(taskId, userId);

            if (cancelled) {
                String message = messageSource.getMessage("task.canceled", new Object[]{
                        taskId}, Locale.forLanguageTag("ru-RU"));
                botService.sendMessage(chatId, message);
                log.info("Task {} cancelled by user {}", taskId, userId);
            } else {
                String message = messageSource.getMessage("error.task.not.found",
                        new Object[]{taskId}, Locale.forLanguageTag("ru-RU"));
                botService.sendMessage(chatId, message);
            }
        } catch (NumberFormatException e) {
            botService.sendMessage(chatId, messageSource.getMessage("error.invalid.task.id",
                    null, Locale.forLanguageTag("ru-RU")));
        }
    }

    private void handleCancelAllCommand(Long chatId, Long userId) {
        log.debug("Handling cancelall command for user: {}", userId);

        int cancelledCount = taskSchedulerService.cancelAllUserTasks(userId);

        if (cancelledCount > 0) {
            String message = messageSource.getMessage("all.tasks.canceled",
                    new Object[]{cancelledCount}, Locale.forLanguageTag("ru-RU"));
            botService.sendMessage(chatId, message);
            log.info("All tasks ({} tasks) cancelled for user {}", cancelledCount, userId);
        } else {
            String message = messageSource.getMessage("no.active.tasks",
                    null, Locale.forLanguageTag("ru-RU"));
            botService.sendMessage(chatId, message);
        }
    }

    private void handleStatsCommand(Long chatId) {
        log.debug("Handling stats command");
        String stats = reminderService.getStatistics();
        botService.sendMessage(chatId, stats);
    }

    private void sendWelcomeMessage(Long chatId) {
        String message = messageSource.getMessage("welcome.message", null,
                Locale.forLanguageTag("ru-RU"));
        botService.sendMessage(chatId, message);
    }

    private void sendHelpMessage(Long chatId) {
        sendWelcomeMessage(chatId);
    }

    private void sendUnknownCommandMessage(Long chatId) {
        String message = messageSource.getMessage("error.unknown.command", null,
                Locale.forLanguageTag("ru-RU"));
        botService.sendMessage(chatId, message);
    }
}
