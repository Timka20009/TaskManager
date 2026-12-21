package com.temur.taskmanager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.web.server.ResponseStatusException;


import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import(TaskService.class)
class TaskBottomUpIntegrationTest {

    @Autowired
    private TaskService service;

    @Autowired
    private TaskRepository repository;

    @Test
    void shouldCreateTaskInDatabase() {
        Task task = new Task(
                "Изучить Java", "Основы Java", "NEW", "HIGH"
        );

        Task saved = service.create(task);

        assertNotNull(saved.getId());
        assertTrue(repository.findById(saved.getId()).isPresent());
    }

    @Test
    void shouldFilterTasksByStatus() {
        service.create(new Task("Задача 1", "Описание", "NEW", "HIGH"));
        service.create(new Task("Задача 2", "Описание", "DONE", "LOW"));

        List<Task> result = service.getAll("new");

        assertEquals(1, result.size());
        assertEquals("Задача 1", result.get(0).getTitle());
    }

    @Test
    void shouldDeleteTaskFromDatabase() {
        Task saved = service.create(
                new Task("Удалить", "Описание", "NEW", "LOW")
        );

        service.delete(saved.getId());

        assertFalse(repository.findById(saved.getId()).isPresent());
    }

    @Test
    void shouldThrowExceptionWhenTaskNotFound() {
        assertThrows(
                ResponseStatusException.class,
                () -> service.getById(999L)
        );
    }
}