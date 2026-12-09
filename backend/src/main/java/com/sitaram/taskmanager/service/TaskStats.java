package com.sitaram.taskmanager.service;

/**
 * Aggregated numbers shown on the dashboard.
 */
public record TaskStats(long total, long pending, long completed, long overdue) {
}
