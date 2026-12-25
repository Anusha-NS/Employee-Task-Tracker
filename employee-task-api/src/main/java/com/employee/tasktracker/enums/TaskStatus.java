package com.employee.tasktracker.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Allowed workflow statuses for a task.
 * Uses display labels (e.g. "In Progress") when converting to and from JSON.
 */
public enum TaskStatus {
    PENDING("Pending"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed");

    private final String displayName;

    TaskStatus(String displayName) {
        this.displayName = displayName;
    }

    /** Serializes the enum as its readable display label in JSON responses. */
    @JsonValue
    public String getDisplayName() {
        return displayName;
    }

    /** Accepts either the enum name (e.g. "IN_PROGRESS") or display label ("In Progress"). */
    @JsonCreator
    public static TaskStatus fromValue(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim();
        for (TaskStatus status : values()) {
            if (status.name().equalsIgnoreCase(normalized)
                    || status.displayName.equalsIgnoreCase(normalized)) {
                return status;
            }
        }
        throw new IllegalArgumentException(
                "Invalid status. Allowed values are: Pending, In Progress, Completed.");
    }
}
