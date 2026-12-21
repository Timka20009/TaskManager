package com.temur.taskmanager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class TaskServiceIntegrationTest {

    @Autowired
    private TaskService service;

    @Test
    void shouldCreateAndGetTask() {
        Task task = new Task(
                "Изучить Java",
                "Повторить основы",
                "NEW",
                "HIGH"
        );

        Task saved = service.create(task);

        assertNotNull(saved.getId());

        Task found = service.getById(saved.getId());

        assertEquals("Изучить Java", found.getTitle());
    }

    @Test
    void shouldGetTasksByStatus() {
        Task task = new Task(
                "Изучить Spring",
                "Повторить Spring Boot",
                "NEW",
                "HIGH"
        );

        service.create(task);

        List<Task> result = service.getAll("NEW");

        assertFalse(result.isEmpty());
        assertTrue(result.stream()
                .anyMatch(t -> t.getTitle().equals("Изучить Spring")));
    }
}