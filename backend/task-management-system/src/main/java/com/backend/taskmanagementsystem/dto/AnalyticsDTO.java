package com.backend.taskmanagementsystem.dto;
import java.util.Map;
import java.util.List;

public class AnalyticsDTO {

    private Map<String, Long> statusCounts;     // COMPLETED, PENDING
    private Map<String, Long> priorityCounts;   // HIGH, MEDIUM, LOW
    private List<DailyCompletionDTO> weeklyCompletions;

    public AnalyticsDTO() {
    }

    public AnalyticsDTO(Map<String, Long> statusCounts, Map<String, Long> priorityCounts, List<DailyCompletionDTO> weeklyCompletions) {
        this.statusCounts = statusCounts;
        this.priorityCounts = priorityCounts;
        this.weeklyCompletions = weeklyCompletions;
    }

    public Map<String, Long> getStatusCounts() {
        return statusCounts;
    }

    public void setStatusCounts(Map<String, Long> statusCounts) {
        this.statusCounts = statusCounts;
    }

    public Map<String, Long> getPriorityCounts() {
        return priorityCounts;
    }

    public void setPriorityCounts(Map<String, Long> priorityCounts) {
        this.priorityCounts = priorityCounts;
    }

    public List<DailyCompletionDTO> getWeeklyCompletions() {
        return weeklyCompletions;
    }

    public void setWeeklyCompletions(List<DailyCompletionDTO> weeklyCompletions) {
        this.weeklyCompletions = weeklyCompletions;
    }

    private Double aiProductivityScore;
    private List<DailyCompletionDTO> totalTasksPerDay;

    public List<DailyCompletionDTO> getTotalTasksPerDay() {
        return totalTasksPerDay;
    }

    public void setTotalTasksPerDay(List<DailyCompletionDTO> totalTasksPerDay) {
        this.totalTasksPerDay = totalTasksPerDay;
    }

    public Double getAiProductivityScore() {
        return aiProductivityScore;
    }

    public void setAiProductivityScore(Double aiProductivityScore) {
        this.aiProductivityScore = aiProductivityScore;
    }
}

