package com.backend.taskmanagementsystem.dto;

public class TaskStatusUpdateDto {
    private String status;

    public TaskStatusUpdateDto() {}

    public TaskStatusUpdateDto(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
