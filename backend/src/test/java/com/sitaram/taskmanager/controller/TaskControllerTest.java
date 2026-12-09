package com.sitaram.taskmanager.controller;

import com.sitaram.taskmanager.model.Task;
import com.sitaram.taskmanager.model.TaskStatus;
import com.sitaram.taskmanager.service.TaskService;
import com.sitaram.taskmanager.service.TaskStats;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(TaskController.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TaskService taskService;

    @Test
    void dashboardRendersTasksAndStats() throws Exception {
        Task task = new Task();
        task.setId(1L);
        task.setTitle("Prepare project demo");
        task.setDescription("Rehearse the walkthrough");
        task.setStatus(TaskStatus.PENDING);
        task.setDueDate(LocalDate.now().plusDays(2));

        when(taskService.findTasks(isNull(), eq(""))).thenReturn(List.of(task));
        when(taskService.stats()).thenReturn(new TaskStats(1, 1, 0, 0));

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attributeExists("stats", "tasks", "todayLabel"))
                .andExpect(content().string(containsString("Prepare project demo")))
                .andExpect(content().string(containsString("Task dashboard")));
    }

    @Test
    void addTaskFormRenders() throws Exception {
        mockMvc.perform(get("/tasks/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("task-form"))
                .andExpect(model().attribute("isEdit", false))
                .andExpect(content().string(containsString("Add a new task")));
    }

    @Test
    void createTaskRedirectsToDashboard() throws Exception {
        mockMvc.perform(post("/tasks")
                        .param("title", "New task")
                        .param("description", "Some details")
                        .param("status", "PENDING")
                        .param("dueDate", LocalDate.now().plusDays(1).toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        org.mockito.Mockito.verify(taskService).create(any(Task.class));
    }

    @Test
    void blankTitleShowsValidationError() throws Exception {
        mockMvc.perform(post("/tasks")
                        .param("title", "")
                        .param("status", "PENDING"))
                .andExpect(status().isOk())
                .andExpect(view().name("task-form"))
                .andExpect(model().attributeHasFieldErrors("task", "title"))
                .andExpect(content().string(containsString("Please enter a title.")));

        org.mockito.Mockito.verify(taskService, org.mockito.Mockito.never()).create(any(Task.class));
    }

    @Test
    void toggleRedirectsToDashboard() throws Exception {
        mockMvc.perform(post("/tasks/3/toggle"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        org.mockito.Mockito.verify(taskService).toggleStatus(3L);
    }
}
