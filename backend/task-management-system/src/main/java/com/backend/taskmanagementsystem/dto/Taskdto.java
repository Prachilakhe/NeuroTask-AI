package com.backend.taskmanagementsystem.dto;
import com.backend.taskmanagementsystem.entity.Priority;
import com.backend.taskmanagementsystem.entity.Status;
import com.fasterxml.jackson.annotation.JsonFormat;


import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class Taskdto {
    private Long id; // Unique Task ID

    @NotNull(message = "Title must not be null.")
    @Size(min = 1, max = 100, message = "Title must be between 1 and 100 characters.")
    private String title;

    @Size(max = 500, message = "Description must not exceed 500 characters.")
    private String description;

    private String category;
    private LocalDate dueDate;

    @JsonFormat(shape = JsonFormat.Shape.STRING) // Ensure serialization as String
    private Priority priority;

    private Double aiScore; // AI urgency score

    @NotNull(message = "userId must not be null.")
    private Long userId; // Referencing User by ID

    @JsonFormat(shape = JsonFormat.Shape.STRING) // Ensure serialization as String
    private Status status; // Task status (PENDING, COMPLETED, etc.)

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public Double getAiScore() {
        return aiScore;
    }

    public void setAiScore(Double aiScore) {
        this.aiScore = aiScore;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

}
