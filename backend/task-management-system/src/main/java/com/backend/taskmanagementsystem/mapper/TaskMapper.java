package com.backend.taskmanagementsystem.mapper;

import com.backend.taskmanagementsystem.dto.Taskdto;
import com.backend.taskmanagementsystem.entity.Task;
import com.backend.taskmanagementsystem.entity.User;
import org.springframework.stereotype.Component;

@Component
public class TaskMapper {

    // Method to map Task entity to Taskdto
    public Taskdto toDto(Task task) {
        Taskdto dto = new Taskdto();
        dto.setId(task.getId());
        dto.setTitle(task.getTitle());
        dto.setDescription(task.getDescription());
        dto.setCategory(task.getCategory());
        dto.setDueDate(task.getDueDate());
        dto.setPriority(task.getPriority());
        dto.setAiScore(task.getAiScore());
        dto.setStatus(task.getStatus());
        dto.setUserId(task.getUser().getId()); // Map user ID instead of User object
        return dto;
    }

    // Method to map Taskdto to Task entity
    public Task toEntity(Taskdto dto, User user) {
        Task task = new Task();
        task.setTitle(dto.getTitle());
        task.setDescription(dto.getDescription());
        task.setCategory(dto.getCategory());
        task.setDueDate(dto.getDueDate());
        task.setPriority(dto.getPriority());
        task.setAiScore(dto.getAiScore());
        task.setStatus(dto.getStatus());
        task.setUser(user); // Assign the user entity
        return task;
    }
}