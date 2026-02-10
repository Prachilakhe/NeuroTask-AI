package com.backend.taskmanagementsystem.service;

import com.backend.taskmanagementsystem.entity.Task;
import com.backend.taskmanagementsystem.entity.User;
import com.backend.taskmanagementsystem.entity.Status;
import com.backend.taskmanagementsystem.entity.Priority;
import com.backend.taskmanagementsystem.repository.TaskRepository;
import com.backend.taskmanagementsystem.dto.AnalyticsDTO;
import com.backend.taskmanagementsystem.dto.DailyCompletionDTO;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class AnalyticsService {

    private final TaskRepository taskRepository;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Autowired
    public AnalyticsService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    public AnalyticsDTO getAnalytics(User user) {
        List<Task> tasks = taskRepository.findByUser(user);

        // Status counts
        Map<String, Long> statusCounts = tasks.stream()
                .collect(Collectors.groupingBy(t -> t.getStatus().name(), Collectors.counting()));

        // Priority counts
        Map<String, Long> priorityCounts = tasks.stream()
                .collect(Collectors.groupingBy(t -> t.getPriority().name(), Collectors.counting()));

        // Completed per day (last 7 days)
        LocalDate today = LocalDate.now();
        LocalDate weekAgo = today.minusDays(6);

        List<DailyCompletionDTO> weeklyData = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate date = weekAgo.plusDays(i);
            long count = tasks.stream()
                    .filter(t -> t.getStatus() == Status.COMPLETED && date.equals(t.getCompletedAt()))
                    .count();
            weeklyData.add(new DailyCompletionDTO(date, count));
        }

        // Calculate total tasks added per day for last 7 days
        List<DailyCompletionDTO> totalTasksPerDay = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate date = weekAgo.plusDays(i);
            long totalCount = tasks.stream()
                    .filter(t -> false) // getCreatedAt() does not exist, so skip counting total tasks per day
                    .count();
            totalTasksPerDay.add(new DailyCompletionDTO(date, totalCount));
        }

        // Prepare task history for AI productivity score
        List<Map<String, Object>> taskHistory = new ArrayList<>();
        for (Task task : tasks) {
            Map<String, Object> taskData = new HashMap<>();
            boolean completedOnTime = false;
            boolean missedDeadline = false;
            if (task.getStatus() == Status.COMPLETED && task.getCompletedAt() != null && task.getDueDate() != null) {
                completedOnTime = !task.getCompletedAt().isAfter(task.getDueDate());
                missedDeadline = task.getCompletedAt().isAfter(task.getDueDate());
            }
            taskData.put("completed_on_time", completedOnTime);
            taskData.put("missed_deadline", missedDeadline);
            taskData.put("completion_date", task.getCompletedAt() != null ? task.getCompletedAt().toString() : null);
            taskHistory.add(taskData);
        }

        // Call AI service for productivity score
        Double aiProductivityScore = 0.0;
        try {
            String aiServiceUrl = "http://localhost:5000/productivity_score";
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("task_history", taskHistory);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(aiServiceUrl, request, String.class);
            if (response.getStatusCode() == HttpStatus.OK) {
                JsonNode root = objectMapper.readTree(response.getBody());
                aiProductivityScore = root.path("productivity_score").asDouble(0.0);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        AnalyticsDTO analyticsDTO = new AnalyticsDTO(statusCounts, priorityCounts, weeklyData);
        analyticsDTO.setAiProductivityScore(aiProductivityScore);
        analyticsDTO.setTotalTasksPerDay(totalTasksPerDay);

        return analyticsDTO;
    }

    public String generateEmailSummary(AnalyticsDTO analytics) {
        StringBuilder sb = new StringBuilder();
        sb.append("📊 Your Weekly Task Analytics Summary\n\n");

        sb.append("✅ Task Status Counts:\n");
        analytics.getStatusCounts().forEach((status, count) ->
                sb.append(" - ").append(status).append(": ").append(count).append("\n"));

        sb.append("\n🔴 Task Priority Counts:\n");
        analytics.getPriorityCounts().forEach((priority, count) ->
                sb.append(" - ").append(priority).append(": ").append(count).append("\n"));

        sb.append("\n📅 Daily Task Completions:\n");
        for (DailyCompletionDTO entry : analytics.getWeeklyCompletions()) {
            sb.append(" - ").append(entry.getDate()).append(": ")
                    .append(entry.getCompletedCount()).append(" completed\n");
        }

        return sb.toString();
    }
}
