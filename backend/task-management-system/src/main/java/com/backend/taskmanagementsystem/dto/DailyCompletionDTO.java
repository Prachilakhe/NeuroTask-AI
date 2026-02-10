package com.backend.taskmanagementsystem.dto;

import java.time.LocalDate;

public class DailyCompletionDTO {

    private LocalDate date;
    private long completedCount;

    public DailyCompletionDTO() {}

    public DailyCompletionDTO(LocalDate date, long completedCount) {
        this.date = date;
        this.completedCount = completedCount;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public long getCompletedCount() {
        return completedCount;
    }

    public void setCompletedCount(long completedCount) {
        this.completedCount = completedCount;
    }
}
