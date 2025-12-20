package com.example.taskbot.repository;

import com.example.taskbot.model.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Роль: Spring Data JPA репозиторий для работы с задачами
 * Функции: предоставляет CRUD-операции и кастомные запросы для работы с таблицей 'tasks'
 * Наследование: JpaRepository
 * Кастомные методы: Поиск задач по пользователю, статусу, времени напоминания
 * Ответственность: Абстракция над операциями с БД
 */

@Repository
public interface TaskRepository extends JpaRepository<Task, UUID> {

    Optional<Task> findByTaskIdAndUserId(Long taskId, Long userId);

    List<Task> findByUserIdAndCanceledFalseAndSentFalseOrderByReminderTime(Long userId);

    List<Task> findByReminderTimeBeforeAndSentFalseAndCanceledFalse(LocalDateTime dateTime);

    @Query("SELECT t FROM Task t WHERE t.userId = :userId AND t.canceled = false AND t.sent = false")
    List<Task> findActiveTasksByUserId(@Param("userId") Long userId);
}