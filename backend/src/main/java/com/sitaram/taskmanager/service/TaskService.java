package com.sitaram.taskmanager.service;

import com.sitaram.taskmanager.model.Task;
import com.sitaram.taskmanager.model.TaskStatus;
import com.sitaram.taskmanager.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/**
 * Business logic for the task application.
 */
@Service
public class TaskService {

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    /**
     * Returns tasks filtered by status/keyword, ordered as:
     * pending first, then by nearest due date, then newest first.
     */
    public List<Task> findTasks(TaskStatus status, String keyword) {
        String q = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
        List<Task> tasks = repository.search(status, q);

        tasks.sort(Comparator
                .comparing(Task::getStatus)
                .thenComparing(task -> task.getDueDate() == null ? LocalDate.MAX : task.getDueDate())
                .thenComparing(Task::getId, Comparator.reverseOrder()));

        return tasks;
    }

    public Task getTask(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
    }

    @Transactional
    public Task create(Task task) {
        task.setId(null);
        return repository.save(task);
    }

    @Transactional
    public Task update(Long id, Task form) {
        Task task = getTask(id);
        task.setTitle(form.getTitle());
        task.setDescription(form.getDescription());
        task.setStatus(form.getStatus());
        task.setDueDate(form.getDueDate());
        return repository.save(task);
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new TaskNotFoundException(id);
        }
        repository.deleteById(id);
    }

    @Transactional
    public void toggleStatus(Long id) {
        Task task = getTask(id);
        task.setStatus(task.getStatus() == TaskStatus.COMPLETED
                ? TaskStatus.PENDING
                : TaskStatus.COMPLETED);
        repository.save(task);
    }

    public TaskStats stats() {
        long total = repository.count();
        long completed = repository.countByStatus(TaskStatus.COMPLETED);
        long pending = total - completed;
        long overdue = repository.countByStatusAndDueDateBefore(TaskStatus.PENDING, LocalDate.now());
        return new TaskStats(total, pending, completed, overdue);
    }
}
