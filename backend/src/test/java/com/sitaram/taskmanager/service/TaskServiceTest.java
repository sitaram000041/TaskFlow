package com.sitaram.taskmanager.service;

import com.sitaram.taskmanager.model.Task;
import com.sitaram.taskmanager.model.TaskStatus;
import com.sitaram.taskmanager.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class TaskServiceTest {

    @Autowired
    private TaskService taskService;

    @Autowired
    private TaskRepository taskRepository;

    @BeforeEach
    void cleanDatabase() {
        taskRepository.deleteAll();
    }

    @Test
    void createSavesTaskAndAssignsId() {
        Task saved = taskService.create(task("Write report", TaskStatus.PENDING, LocalDate.now().plusDays(3)));

        assertThat(saved.getId()).isNotNull();
        assertThat(taskService.getTask(saved.getId()).getTitle()).isEqualTo("Write report");
    }

    @Test
    void updateChangesTheTaskFields() {
        Task saved = taskService.create(task("Old title", TaskStatus.PENDING, LocalDate.now()));

        Task changes = new Task();
        changes.setTitle("New title");
        changes.setDescription("Updated description");
        changes.setStatus(TaskStatus.COMPLETED);
        changes.setDueDate(LocalDate.now().plusDays(5));

        taskService.update(saved.getId(), changes);

        Task updated = taskService.getTask(saved.getId());
        assertThat(updated.getTitle()).isEqualTo("New title");
        assertThat(updated.getDescription()).isEqualTo("Updated description");
        assertThat(updated.getStatus()).isEqualTo(TaskStatus.COMPLETED);
        assertThat(updated.getDueDate()).isEqualTo(LocalDate.now().plusDays(5));
    }

    @Test
    void toggleStatusSwitchesBetweenPendingAndCompleted() {
        Task saved = taskService.create(task("Demo", TaskStatus.PENDING, LocalDate.now()));

        taskService.toggleStatus(saved.getId());
        assertThat(taskService.getTask(saved.getId()).getStatus()).isEqualTo(TaskStatus.COMPLETED);

        taskService.toggleStatus(saved.getId());
        assertThat(taskService.getTask(saved.getId()).getStatus()).isEqualTo(TaskStatus.PENDING);
    }

    @Test
    void statsCountPendingCompletedAndOverdueTasks() {
        taskService.create(task("Overdue task", TaskStatus.PENDING, LocalDate.now().minusDays(2)));
        taskService.create(task("Future task", TaskStatus.PENDING, LocalDate.now().plusDays(2)));
        taskService.create(task("Done task", TaskStatus.COMPLETED, LocalDate.now().minusDays(1)));

        TaskStats stats = taskService.stats();

        assertThat(stats.total()).isEqualTo(3);
        assertThat(stats.pending()).isEqualTo(2);
        assertThat(stats.completed()).isEqualTo(1);
        assertThat(stats.overdue()).isEqualTo(1);
    }

    @Test
    void searchFiltersByKeywordAndStatus() {
        taskService.create(task("Prepare demo", TaskStatus.PENDING, LocalDate.now()));
        taskService.create(task("Submit report", TaskStatus.COMPLETED, LocalDate.now()));
        taskService.create(task("Prepare report", TaskStatus.PENDING, LocalDate.now()));

        assertThat(taskService.findTasks(null, "prepare")).hasSize(2);
        assertThat(taskService.findTasks(TaskStatus.COMPLETED, null)).hasSize(1);
        assertThat(taskService.findTasks(TaskStatus.PENDING, "report")).hasSize(1);
    }

    @Test
    void deleteRemovesTheTask() {
        Task saved = taskService.create(task("Delete me", TaskStatus.PENDING, null));

        taskService.delete(saved.getId());

        assertThat(taskRepository.existsById(saved.getId())).isFalse();
    }

    private Task task(String title, TaskStatus status, LocalDate dueDate) {
        Task task = new Task();
        task.setTitle(title);
        task.setStatus(status);
        task.setDueDate(dueDate);
        return task;
    }
}
