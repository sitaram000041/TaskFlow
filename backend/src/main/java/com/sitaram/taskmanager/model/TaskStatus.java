package com.sitaram.taskmanager.model;

/**
 * The two states a task can be in.
 */
public enum TaskStatus {

    PENDING("Pending"),
    COMPLETED("Completed");

    private final String label;

    TaskStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
