package com.sitaram.taskmanager.config;

import com.sitaram.taskmanager.model.Task;
import com.sitaram.taskmanager.model.TaskStatus;
import com.sitaram.taskmanager.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;

/**
 * Adds a few demo tasks on the first run so the dashboard is not empty.
 * Disable with app.seed-data=false.
 */
@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedTasks(TaskRepository repository,
                                @Value("${app.seed-data:true}") boolean seedData) {
        return args -> {
            if (!seedData || repository.count() > 0) {
                return;
            }

            LocalDate today = LocalDate.now();

            repository.save(task("Submit internship report",
                    "Add the final PDF with annexures and get the guide's signature.",
                    TaskStatus.PENDING, today.plusDays(2)));

            repository.save(task("Prepare project demo",
                    "Rehearse the task manager walkthrough: create, edit, complete and delete.",
                    TaskStatus.PENDING, today.plusDays(4)));

            repository.save(task("Fix login form validation",
                    "Empty fields should show a clear inline error message.",
                    TaskStatus.PENDING, today.minusDays(1)));

            repository.save(task("Review pull request #12",
                    "Check the new dashboard layout and leave review comments.",
                    TaskStatus.PENDING, today.plusDays(1)));

            repository.save(task("Update README with setup steps",
                    "Document the H2 quick start and the MySQL profile.",
                    TaskStatus.COMPLETED, today.minusDays(2)));

            repository.save(task("Team stand-up notes",
                    "Share the summary with the team on the group chat.",
                    TaskStatus.COMPLETED, today.minusDays(3)));
        };
    }

    private Task task(String title, String description, TaskStatus status, LocalDate dueDate) {
        Task task = new Task();
        task.setTitle(title);
        task.setDescription(description);
        task.setStatus(status);
        task.setDueDate(dueDate);
        return task;
    }
}
