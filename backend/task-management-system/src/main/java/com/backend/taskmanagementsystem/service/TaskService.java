package com.backend.taskmanagementsystem.service;

import com.backend.taskmanagementsystem.dto.DashboardSummary;
import com.backend.taskmanagementsystem.dto.Taskdto;
import com.backend.taskmanagementsystem.entity.Priority;
import com.backend.taskmanagementsystem.entity.Status;
import com.backend.taskmanagementsystem.entity.Task;
import com.backend.taskmanagementsystem.entity.User;
import com.backend.taskmanagementsystem.exception.ResourceNotFoundException;
import com.backend.taskmanagementsystem.mapper.TaskMapper;
import com.backend.taskmanagementsystem.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserService userService;
    private final TaskMapper taskMapper;

    @Autowired
    public TaskService(TaskRepository taskRepository, UserService userService, TaskMapper taskMapper) {
        this.taskRepository = taskRepository;
        this.userService = userService;
        this.taskMapper = taskMapper;
    }

    public Taskdto createTask(Taskdto taskDto) {
        User user = userService.getUserById(taskDto.getUserId());
        if (user == null) {
            throw new ResourceNotFoundException("User", "id", taskDto.getUserId());
        }

        Task task = taskMapper.toEntity(taskDto, user);
        task.setStatus(task.getStatus() == null ? Status.PENDING : task.getStatus());

        Task savedTask = taskRepository.save(task);
        return taskMapper.toDto(savedTask);
    }

    public Taskdto getTask(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", id));
        return taskMapper.toDto(task);
    }

    public Taskdto updateTask(Taskdto taskDto) {
        Task existingTask = taskRepository.findById(taskDto.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", taskDto.getId()));

        existingTask.setTitle(taskDto.getTitle());
        existingTask.setDescription(taskDto.getDescription());
        existingTask.setCategory(taskDto.getCategory());
        existingTask.setDueDate(taskDto.getDueDate());
        existingTask.setPriority(taskDto.getPriority());
        existingTask.setAiScore(taskDto.getAiScore());
        existingTask.setStatus(taskDto.getStatus());

        Task updatedTask = taskRepository.save(existingTask);
        return taskMapper.toDto(updatedTask);
    }

    public void deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new ResourceNotFoundException("Task", "id", id);
        }
        taskRepository.deleteById(id);
    }

    public List<Taskdto> getTasksByUser(User user) {
        return taskRepository.findByUser(user).stream()
                .map(taskMapper::toDto)
                .collect(Collectors.toList());
    }

    public List<Taskdto> searchByTitle(String keyword) {
        return taskRepository.findByTitleContainingIgnoreCase(keyword).stream()
                .map(taskMapper::toDto)
                .collect(Collectors.toList());
    }

    public List<Taskdto> filterByDueDate(LocalDate dueDate) {
        return taskRepository.findByDueDate(dueDate).stream()
                .map(taskMapper::toDto)
                .collect(Collectors.toList());
    }

    public List<Taskdto> filterByPriority(Priority priority) {
        return taskRepository.findByPriority(priority).stream()
                .map(taskMapper::toDto)
                .collect(Collectors.toList());
    }

    public DashboardSummary getDashboardSummary(User user) {
        List<Task> top5Tasks = taskRepository.findTop5ByUserOrderByPriorityDesc(user);
        LocalDate today = LocalDate.now();
        LocalDate weekOut = today.plusDays(7);
        List<Task> upcomingTasks = taskRepository.findByUserAndDueDateBetween(user, today, weekOut);

        List<Taskdto> top5TaskDtos = top5Tasks.stream()
                .map(taskMapper::toDto)
                .collect(Collectors.toList());
        List<Taskdto> upcomingTaskDtos = upcomingTasks.stream()
                .map(taskMapper::toDto)
                .collect(Collectors.toList());

        return new DashboardSummary(top5TaskDtos, upcomingTaskDtos);
    }

    // ✅ Updated method to exclude COMPLETED tasks from the dashboard list
    public List<Taskdto> findTasks(User user, String category, String keyword, Priority priority, LocalDate dueDate) {
        List<Task> tasks = taskRepository.findByUserAndStatusNot(user, Status.COMPLETED); // Exclude COMPLETED

        if (category != null && !category.isBlank()) {
            tasks = tasks.stream()
                    .filter(t -> category.equalsIgnoreCase(t.getCategory()))
                    .collect(Collectors.toList());
        }
        if (keyword != null && !keyword.isBlank()) {
            tasks = tasks.stream()
                    .filter(t -> t.getTitle().toLowerCase().contains(keyword.toLowerCase()))
                    .collect(Collectors.toList());
        }
        if (priority != null) {
            tasks = tasks.stream()
                    .filter(t -> t.getPriority() == priority)
                    .collect(Collectors.toList());
        }
        if (dueDate != null) {
            tasks = tasks.stream()
                    .filter(t -> dueDate.equals(t.getDueDate()))
                    .collect(Collectors.toList());
        }

        return tasks.stream()
                .map(taskMapper::toDto)
                .collect(Collectors.toList());
    }

    public List<Taskdto> prioritizeTasksForUser(User user) {
        List<Task> tasks = taskRepository.findByUser(user);
        tasks.sort((t1, t2) -> t2.getPriority().compareTo(t1.getPriority()));
        return tasks.stream()
                .map(taskMapper::toDto)
                .collect(Collectors.toList());
    }

    public Taskdto updateTaskStatus(Long taskId, String statusStr) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found with ID: " + taskId));

        try {
            Status newStatus = Status.valueOf(statusStr.toUpperCase());
            task.setStatus(newStatus);
            Task updated = taskRepository.save(task);
            return taskMapper.toDto(updated);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid status value: " + statusStr);
        }
    }
}
