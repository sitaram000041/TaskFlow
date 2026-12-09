package com.sitaram.taskmanager.controller;

import com.sitaram.taskmanager.model.Task;
import com.sitaram.taskmanager.model.TaskStatus;
import com.sitaram.taskmanager.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Controller
public class TaskController {

    private static final DateTimeFormatter TODAY_FORMAT = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy");

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @ModelAttribute("todayLabel")
    public String todayLabel() {
        return LocalDate.now().format(TODAY_FORMAT);
    }

    /* ----------------------------- Dashboard ----------------------------- */

    @GetMapping("/")
    public String dashboard(@RequestParam(required = false) TaskStatus status,
                            @RequestParam(name = "q", required = false, defaultValue = "") String q,
                            Model model) {
        model.addAttribute("tasks", taskService.findTasks(status, q));
        model.addAttribute("stats", taskService.stats());
        model.addAttribute("statuses", TaskStatus.values());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("activeFilter", status == null ? "all" : status.name().toLowerCase());
        model.addAttribute("hasFilters", status != null || !q.isBlank());
        model.addAttribute("q", q);
        model.addAttribute("pageTitle", "Dashboard");
        return "index";
    }

    /* ------------------------------ Create ------------------------------ */

    @GetMapping("/tasks/new")
    public String showCreateForm(Model model) {
        model.addAttribute("task", new Task());
        model.addAttribute("statuses", TaskStatus.values());
        model.addAttribute("formAction", "/tasks");
        model.addAttribute("isEdit", false);
        model.addAttribute("pageTitle", "Add task");
        return "task-form";
    }

    @PostMapping("/tasks")
    public String createTask(@Valid @ModelAttribute("task") Task task,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return showFormAgain(model, "/tasks", false, "Add task");
        }

        taskService.create(task);
        redirectAttributes.addFlashAttribute("toast", "Task created successfully.");
        return "redirect:/";
    }

    /* ------------------------------ Update ------------------------------ */

    @GetMapping("/tasks/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("task", taskService.getTask(id));
        model.addAttribute("statuses", TaskStatus.values());
        model.addAttribute("formAction", "/tasks/" + id);
        model.addAttribute("isEdit", true);
        model.addAttribute("pageTitle", "Edit task");
        return "task-form";
    }

    @PostMapping("/tasks/{id}")
    public String updateTask(@PathVariable Long id,
                             @Valid @ModelAttribute("task") Task task,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return showFormAgain(model, "/tasks/" + id, true, "Edit task");
        }

        taskService.update(id, task);
        redirectAttributes.addFlashAttribute("toast", "Task updated successfully.");
        return "redirect:/";
    }

    /* ------------------------------ Actions ------------------------------ */

    @PostMapping("/tasks/{id}/toggle")
    public String toggleStatus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        taskService.toggleStatus(id);
        redirectAttributes.addFlashAttribute("toast", "Task status updated.");
        return "redirect:/";
    }

    @PostMapping("/tasks/{id}/delete")
    public String deleteTask(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        taskService.delete(id);
        redirectAttributes.addFlashAttribute("toast", "Task deleted.");
        return "redirect:/";
    }

    /* ------------------------------ Helpers ------------------------------ */

    private String showFormAgain(Model model, String formAction, boolean isEdit, String pageTitle) {
        model.addAttribute("statuses", TaskStatus.values());
        model.addAttribute("formAction", formAction);
        model.addAttribute("isEdit", isEdit);
        model.addAttribute("pageTitle", pageTitle);
        return "task-form";
    }
}
