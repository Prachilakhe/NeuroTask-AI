package com.backend.taskmanagementsystem.dto;

import java.util.List;

/**
 * Data Transfer Object for the Dashboard page,
 * containing the top-priority tasks and upcoming deadlines.
 */
public class DashboardSummary {

    private final List<Taskdto> topPriorityTasks;    // Updated to use Taskdto
    private final List<Taskdto> upcomingDeadlines;   // Updated to use Taskdto

    public DashboardSummary(List<Taskdto> topPriorityTasks,
                            List<Taskdto> upcomingDeadlines) {
        this.topPriorityTasks = topPriorityTasks;
        this.upcomingDeadlines = upcomingDeadlines;
    }

    public List<Taskdto> getTopPriorityTasks() {
        return topPriorityTasks;
    }

    public List<Taskdto> getUpcomingDeadlines() {
        return upcomingDeadlines;
    }
}