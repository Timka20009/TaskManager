
package com.temur.taskmanager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TaskServiceTest {

    private TaskRepository repository;
    private TaskService service;

    @BeforeEach
    void setUp() {
        repository = mock(TaskRepository.class);
        service = new TaskService(repository);
    }

    @Test
    void shouldCreateTask() {
        Task task = new Task(
                "Изучить Java",
                "Повторить основы",
                "NEW",
                "HIGH"
        );

        when(repository.save(task)).thenReturn(task);

        Task result = service.create(task);

        assertEquals("Изучить Java", result.getTitle());
        verify(repository).save(task);
    }

    @Test
    void shouldGetAllTasks() {
        List<Task> tasks = List.of(
                new Task("Java", "Описание", "NEW", "HIGH"),
                new Task("Spring", "Описание", "DONE", "MEDIUM")
        );

        when(repository.findAll()).thenReturn(tasks);

        List<Task> result = service.getAll(null);

        assertEquals(2, result.size());
        verify(repository).findAll();
    }

    @Test
    void shouldFilterTasksByStatus() {
        List<Task> tasks = List.of(
                new Task("Java", "Описание", "NEW", "HIGH"),
                new Task("Spring", "Описание", "DONE", "MEDIUM")
        );

        when(repository.findAll()).thenReturn(tasks);

        List<Task> result = service.getAll("NEW");

        assertEquals(1, result.size());
        assertEquals("Java", result.get(0).getTitle());
    }

    @Test
    void shouldGetTaskById() {
        Task task = new Task(
                "Изучить Java",
                "Описание",
                "NEW",
                "HIGH"
        );

        when(repository.findById(1L)).thenReturn(
                java.util.Optional.of(task)
        );

        Task result = service.getById(1L);

        assertEquals("Изучить Java", result.getTitle());
    }

    @Test
    void shouldThrow404WhenTaskNotFound() {
        when(repository.findById(99L)).thenReturn(
                java.util.Optional.empty()
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.getById(99L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void shouldUpdateTask() {
        Task oldTask = new Task(
                "Java",
                "Старое описание",
                "NEW",
                "LOW"
        );

        Task updatedTask = new Task(
                "Spring Boot",
                "Новое описание",
                "IN_PROGRESS",
                "HIGH"
        );

        when(repository.findById(1L)).thenReturn(
                java.util.Optional.of(oldTask)
        );
        when(repository.save(oldTask)).thenReturn(oldTask);

        Task result = service.update(1L, updatedTask);

        assertEquals("Spring Boot", result.getTitle());
        assertEquals("Новое описание", result.getDescription());
        assertEquals("IN_PROGRESS", result.getStatus());
        assertEquals("HIGH", result.getPriority());
    }

    @Test
    void shouldDeleteTask() {
        Task task = new Task(
                "Java",
                "Описание",
                "NEW",
                "HIGH"
        );

        when(repository.findById(1L)).thenReturn(
                java.util.Optional.of(task)
        );

        service.delete(1L);

        verify(repository).delete(task);
    }
}
