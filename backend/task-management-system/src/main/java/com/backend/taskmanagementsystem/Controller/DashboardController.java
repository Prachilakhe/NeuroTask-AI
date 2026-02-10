package com.backend.taskmanagementsystem.Controller;

import com.backend.taskmanagementsystem.entity.User;
import com.backend.taskmanagementsystem.service.TaskService;
import com.backend.taskmanagementsystem.service.UserService;
import com.backend.taskmanagementsystem.dto.DashboardSummary;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")

public class DashboardController {

    private final TaskService taskService;
    private final UserService userService;

    public DashboardController(TaskService taskService,
                               UserService userService) {
        this.taskService = taskService;
        this.userService = userService;
    }

    @GetMapping
    public DashboardSummary getDashboard(
            @RequestParam Long userId
    ) {
        User user = userService.getUserById(userId);
        return taskService.getDashboardSummary(user);
    }
}
