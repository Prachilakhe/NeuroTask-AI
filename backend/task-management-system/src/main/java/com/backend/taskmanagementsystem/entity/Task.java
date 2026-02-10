package com.backend.taskmanagementsystem.entity;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.LocalDate;

@Entity
@Table(name = "tasks")
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Unique identifier for the task

    @Column(nullable = false, length = 200)
    private String title; // Task title, cannot be null

    @Column(length = 1000)
    private String description; // Optional task description

    private LocalDate dueDate; // Due date for the task completion

    @Column(length = 100)
    private String category; // Category of the task (e.g., Work, Personal, etc.)

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Priority priority; // Priority of the task (e.g., HIGH, MEDIUM, LOW)

    @Column(name = "ai_score")
    private Double aiScore; // AI-generated priority/urgency score

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status; // Current status of the task (e.g., PENDING, COMPLETED)

    @ManyToOne(fetch = FetchType.LAZY, optional = false) // Lazy fetch to avoid performance issues
    @JoinColumn(name = "user_id")
    @JsonIgnore // Ignore user serialization to prevent circular references
    private User user; // The user assigned to the task

    public Task() {
    }

    public Task(String title, String description, LocalDate dueDate, String category,
                Priority priority, Double aiScore, Status status, User user) {
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.category = category;
        this.priority = priority;
        this.aiScore = aiScore;
        this.status = status;
        this.user = user;
    }

    // Getters and Setters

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

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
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

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
    @Column(name = "completed_at")
    private LocalDate completedAt;

    public LocalDate getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDate completedAt) {
        this.completedAt = completedAt;
    }

}