package com.example.taskbot.model.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Роль: JPA-сущность, представляющая и описывающая задачу-напоминание
 * Функции: Модель данных для хранения в БД, содержит всю информацию о задаче
 * Поля: ID задачи, ID чата, ID пользователя, имя пользователя, текст сообщения, время
 * напоминания, время создания, статусы отправки и отмены
 * Ответственность: представление бизнес-сущности "задача" в реляционной БД
 */

@Entity
@Table(name = "tasks")
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "UUID")
    private UUID id;

    @Column(name = "task_id", nullable = false, unique = true)
    private Long taskId;

    @Column(name = "chat_id", nullable = false)
    private Long chatId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "user_name")
    private String userName;

    @Column(name = "message", nullable = false, columnDefinition = "TEXT")
    private String message;

    @Column(name = "reminder_time", nullable = false)
    private LocalDateTime reminderTime;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "is_sent", nullable = false)
    private boolean sent = false;

    @Column(name = "is_canceled", nullable = false)
    private boolean canceled = false;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Task() {
        // Пустой конструктор для JPA
    }

    public Task(Long taskId, Long chatId, Long userId, String userName, String message,
                LocalDateTime reminderTime) {
        this.taskId = taskId;
        this.chatId = chatId;
        this.userId = userId;
        this.userName = userName;
        this.message = message;
        this.reminderTime = reminderTime;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public Long getTaskId() { return taskId; }
    public void setTaskId(Long taskId) { this.taskId = taskId; }

    public Long getChatId() { return chatId; }
    public void setChatId(Long chatId) { this.chatId = chatId; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public LocalDateTime getReminderTime() { return reminderTime; }
    public void setReminderTime(LocalDateTime reminderTime) { this.reminderTime = reminderTime; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public boolean isSent() { return sent; }
    public void setSent(boolean sent) { this.sent = sent; }

    public boolean isCanceled() { return canceled; }
    public void setCanceled(boolean canceled) { this.canceled = canceled; }

    @Override
    public String toString() {
        return "Task{" +
                "id=" + id +
                ", taskId=" + taskId +
                ", chatId=" + chatId +
                ", userId=" + userId +
                ", userName='" + userName + '\'' +
                ", message='" + message + '\'' +
                ", reminderTime=" + reminderTime +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                ", sent=" + sent +
                ", canceled=" + canceled +
                '}';
    }
}