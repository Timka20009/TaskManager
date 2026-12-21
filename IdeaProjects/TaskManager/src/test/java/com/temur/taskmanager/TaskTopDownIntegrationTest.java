package com.temur.taskmanager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TaskController.class)
class TaskTopDownIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService service;

    @Test
    void shouldCreateTask() throws Exception {
        when(service.create(any(Task.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(post("/tasks")
                        .contentType("application/json")
                        .content("""
                                {
                                  "title": "Изучить Java",
                                  "description": "Повторить основы",
                                  "status": "NEW",
                                  "priority": "HIGH"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Изучить Java"));
    }

    @Test
    void shouldGetAllTasks() throws Exception {
        when(service.getAll(null)).thenReturn(List.of(
                new Task("Изучить Java", "Основы", "NEW", "HIGH")
        ));

        mockMvc.perform(get("/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Изучить Java"));
    }

    @Test
    void shouldGetTaskById() throws Exception {
        when(service.getById(1L)).thenReturn(
                new Task("Изучить Spring", "Spring Boot", "NEW", "HIGH")
        );

        mockMvc.perform(get("/tasks/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Изучить Spring"));
    }

    @Test
    void shouldReturn404WhenTaskNotFound() throws Exception {
        when(service.getById(999L)).thenThrow(
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found")
        );

        mockMvc.perform(get("/tasks/999"))
                .andExpect(status().isNotFound());
    }
}