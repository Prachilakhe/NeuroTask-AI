package com.backend.taskmanagementsystem.entity;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum Status {
    PENDING,
    IN_PROGRESS,
    COMPLETED;

    @JsonCreator
    public static Status fromString(String value) {
        for (Status status : Status.values()) {
            if (status.name().equalsIgnoreCase(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Invalid status value: " + value);
    }
}
