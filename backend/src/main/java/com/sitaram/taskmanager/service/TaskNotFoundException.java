package com.sitaram.taskmanager.service;

/**
 * Thrown when a task id does not exist.
 */
public class TaskNotFoundException extends RuntimeException {

    public TaskNotFoundException(Long id) {
        super("Task #" + id + " was not found.");
    }
}
