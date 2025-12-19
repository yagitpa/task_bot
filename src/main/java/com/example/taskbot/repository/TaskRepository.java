package com.example.taskbot.repository;

import com.example.taskbot.model.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TaskRepository extends JpaRepository<Task, UUID> {

    Optional<Task> findByTaskIdAndUserId(Long taskId, Long userId);

    List<Task> findByUserIdAndCanceledFalseAndSentFalseOrderByReminderTime(Long userId);

    List<Task> findByReminderTimeBeforeAndSentFalseAndCanceledFalse(LocalDateTime dateTime);

    @Query("SELECT t FROM Task t WHERE t.userId = :userId AND t.canceled = false AND t.sent = " +
            "false")
    List<Task> findActiveTasksByUserId(@Param("userId") Long userId);

    @Query("SELECT COUNT(t) FROM Task t WHERE t.userId = :userId AND t.canceled = false AND t" +
            ".sent = false")
    long countActiveByUserId(@Param("userId") Long userId);

    @Query("SELECT t FROM Task t WHERE t.userId = :userId ORDER BY t.createdAt DESC")
    List<Task> findAllByUserIdOrderByCreatedAtDesc(@Param("userId") Long userId);

    @Modifying
    @Query("DELETE FROM Task t WHERE t.userId = :userId AND t.sent = true AND t.reminderTime < :cutoffDate")
    int deleteOldSentTasks(@Param("userId") Long userId, @Param("cutoffDate") LocalDateTime cutoffDate);
}
