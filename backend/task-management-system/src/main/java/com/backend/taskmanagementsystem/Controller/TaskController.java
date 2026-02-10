package com.backend.taskmanagementsystem.Controller;

import com.backend.taskmanagementsystem.dto.TaskStatusUpdateDto;
import com.backend.taskmanagementsystem.dto.Taskdto;
import com.backend.taskmanagementsystem.entity.Priority;
import com.backend.taskmanagementsystem.entity.User;
import com.backend.taskmanagementsystem.mapper.TaskMapper;
import com.backend.taskmanagementsystem.service.TaskService;
import com.backend.taskmanagementsystem.service.UserService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import com.backend.taskmanagementsystem.entity.Task;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final Logger logger = LoggerFactory.getLogger(TaskController.class);

    private final TaskService taskService;
    private final UserService userService;
    private final TaskMapper taskMapper;

    @Autowired
    public TaskController(TaskService taskService,
                          UserService userService,
                          TaskMapper taskMapper) {
        this.taskService = taskService;
        this.userService = userService;
        this.taskMapper = taskMapper;
    }

    /** Create a new task */
    @PostMapping
    public Taskdto createTask(@Valid @RequestBody Taskdto taskdto) {
        logger.info("Creating task with payload: {}", taskdto);
        if (taskdto.getUserId() == null) {
            throw new IllegalArgumentException("UserId in Taskdto must not be null.");
        }
        User user = userService.getUserById(taskdto.getUserId());
        Task task = taskMapper.toEntity(taskdto, user);
        Taskdto createdTaskDto = taskService.createTask(taskdto);
        return createdTaskDto;  // Return the created Taskdto
    }

    /** Retrieve all tasks for a given user ID */
    @GetMapping("/user/{userId}")
    public List<Taskdto> getTasksByUser(@PathVariable Long userId) {
        logger.info("Fetching tasks for userId: {}", userId);
        if (userId == null) {
            throw new IllegalArgumentException("userId is required and must not be null.");
        }

        User user = userService.getUserById(userId);
        return taskService.getTasksByUser(user);
    }

    /** List & filter tasks */
    @GetMapping
    public List<Taskdto> listTasks(
            @RequestParam Long userId,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Priority priority,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDate
    ) {
        logger.info("Listing tasks for userId: {}, category: {}, search: {}, priority: {}, dueDate: {}", userId, category, search, priority, dueDate);
        if (userId == null) {
            throw new IllegalArgumentException("userId is required and must not be null.");
        }

        User user = userService.getUserById(userId);
        return taskService.findTasks(user, category, search, priority, dueDate);
    }

    /** Update an existing task */
    @PutMapping("/{id}")
    public Taskdto updateTask(@PathVariable Long id,
                              @Valid @RequestBody Taskdto taskDTO) {
        logger.info("Updating task with id: {}", id);
        if (id == null) {
            throw new IllegalArgumentException("Task ID must not be null.");
        }
        taskDTO.setId(id);
        Taskdto updatedTask = taskService.updateTask(taskDTO);
        logger.info("Task with id {} updated successfully.", id);
        return updatedTask;
    }

    /** Delete a task by its ID */
    @DeleteMapping("/{id}")
    public void deleteTask(@PathVariable Long id) {
        logger.info("Deleting task with id: {}", id);
        if (id == null) {
            throw new IllegalArgumentException("Task ID must not be null.");
        }
        taskService.deleteTask(id);
        logger.info("Task with id {} has been deleted successfully.", id);
    }

    /** Prioritize tasks for a specific user */
    @PostMapping("/prioritize/{userId}")
    public List<Taskdto> prioritizeTasks(@PathVariable Long userId) {
        logger.info("Prioritizing tasks for userId: {}", userId);
        if (userId == null) {
            throw new IllegalArgumentException("userId is required and must not be null.");
        }

        User user = userService.getUserById(userId);
        return taskService.prioritizeTasksForUser(user);
    }
    @PatchMapping("/{id}/status")
    public Taskdto updateTaskStatus(@PathVariable Long id,
                                    @RequestBody TaskStatusUpdateDto statusDto) {
        logger.info("Updating status of task {} to {}", id, statusDto.getStatus());
        if (statusDto.getStatus() == null) {
            throw new IllegalArgumentException("Status must not be null.");
        }
        return taskService.updateTaskStatus(id, statusDto.getStatus());
    }


}
