
package com.temur.taskmanager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TaskControllerTest {

    private TaskService service;
    private TaskController controller;

    @BeforeEach
    void setUp() {
        service = mock(TaskService.class);
        controller = new TaskController(service);
    }

    @Test
    void shouldCreateTask() {
        Task task = new Task(
                "Изучить Java",
                "Повторить основы",
                "NEW",
                "HIGH"
        );

        when(service.create(task)).thenReturn(task);

        Task result = controller.create(task);

        assertEquals("Изучить Java", result.getTitle());
        verify(service).create(task);
    }

    @Test
    void shouldGetAllTasks() {
        List<Task> tasks = List.of(
                new Task("Java", "Описание", "NEW", "HIGH")
        );

        when(service.getAll(null)).thenReturn(tasks);

        List<Task> result = controller.getAll(null);

        assertEquals(1, result.size());
        assertEquals("Java", result.get(0).getTitle());
        verify(service).getAll(null);
    }

    @Test
    void shouldGetTaskById() {
        Task task = new Task(
                "Изучить Java",
                "Описание",
                "NEW",
                "HIGH"
        );

        when(service.getById(1L)).thenReturn(task);

        Task result = controller.getById(1L);

        assertEquals("Изучить Java", result.getTitle());
        verify(service).getById(1L);
    }

    @Test
    void shouldReturn404WhenTaskNotFound() {
        when(service.getById(99L)).thenThrow(
                new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Task not found"
                )
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> controller.getById(99L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }
}
