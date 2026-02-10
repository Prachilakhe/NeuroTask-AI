package com.backend.taskmanagementsystem.repository;

import com.backend.taskmanagementsystem.entity.Task;
import com.backend.taskmanagementsystem.entity.User;
import com.backend.taskmanagementsystem.entity.Priority;
import com.backend.taskmanagementsystem.entity.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByUser(User user);

    List<Task> findByUserAndStatusNot(User user, Status status);

    List<Task> findByTitleContainingIgnoreCase(String title);

    List<Task> findByDueDate(LocalDate dueDate);

    List<Task> findByPriority(Priority priority);

    List<Task> findTop5ByUserOrderByPriorityDesc(User user);

    List<Task> findByUserAndDueDateBetween(User user, LocalDate start, LocalDate end);

    List<Task> findByUserAndCategory(User user, String category);

    @Query("SELECT t FROM Task t WHERE t.user = :user AND (:category IS NULL OR t.category = :category) AND (:priority IS NULL OR t.priority = :priority) AND (:status IS NULL OR t.status = :status) AND (:dueDateStart IS NULL OR t.dueDate >= :dueDateStart) AND (:dueDateEnd IS NULL OR t.dueDate <= :dueDateEnd)")
    List<Task> findFilteredTasks(
            @Param("user") User user,
            @Param("category") String category,
            @Param("priority") Priority priority,
            @Param("status") Status status,
            @Param("dueDateStart") LocalDate dueDateStart,
            @Param("dueDateEnd") LocalDate dueDateEnd
    );
}
