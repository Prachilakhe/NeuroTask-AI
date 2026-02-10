package com.backend.taskmanagementsystem.Controller;

import com.backend.taskmanagementsystem.dto.AnalyticsDTO;
import com.backend.taskmanagementsystem.dto.DailyCompletionDTO;
import com.backend.taskmanagementsystem.entity.User;
import com.backend.taskmanagementsystem.service.AnalyticsService;
import com.backend.taskmanagementsystem.service.NotificationService;
import com.backend.taskmanagementsystem.service.UserService;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.io.PrintWriter;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;
    private final UserService userService;
    private final NotificationService notificationService;

    @Autowired
    public AnalyticsController(AnalyticsService analyticsService, UserService userService, NotificationService notificationService) {
        this.analyticsService = analyticsService;
        this.userService = userService;
        this.notificationService = notificationService;
    }

    // ✅ 1. Get user productivity analytics data
    @GetMapping("/{userId}")
    public AnalyticsDTO getAnalytics(@PathVariable Long userId) {
        User user = userService.getUserById(userId);
        return analyticsService.getAnalytics(user);
    }

    // ✅ 2. Export productivity as CSV
    @GetMapping(value = "/{userId}/export-csv", produces = "text/csv")
    public void exportAnalyticsCSV(@PathVariable Long userId, HttpServletResponse response) throws IOException {
        User user = userService.getUserById(userId);
        AnalyticsDTO analytics = analyticsService.getAnalytics(user);

        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=\"productivity.csv\"");

        PrintWriter writer = response.getWriter();
        writer.println("Date,Tasks Completed");

        for (DailyCompletionDTO entry : analytics.getWeeklyCompletions()) {
            writer.println(entry.getDate() + "," + entry.getCompletedCount());
        }

        writer.flush();
        writer.close();
    }

    // ✅ 3. Send Email Notification
    @PostMapping("/{userId}/notify/email")
    public String sendEmailNotification(@PathVariable Long userId) {
        User user = userService.getUserById(userId);
        notificationService.sendEmailNotification(user);
        return "Email notification sent to " + user.getEmail();
    }

    // ✅ 4. Send Push Notification
    @PostMapping("/{userId}/notify/push")
    public String sendPushNotification(@PathVariable Long userId) {
        User user = userService.getUserById(userId);
        notificationService.sendPushNotification(user);
        return "Push notification sent to user " + user.getUsername();
    }
}
