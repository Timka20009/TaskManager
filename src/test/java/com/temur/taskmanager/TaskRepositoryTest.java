
package com.temur.taskmanager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class TaskRepositoryTest {

    @Autowired
    private TaskRepository taskRepository;

    @Test
    void shouldSaveAndFindTask() {
        Task task = new Task();
        task.setStatus("NEW");

        Task savedTask = taskRepository.save(task);

        assertNotNull(savedTask.getId());
        assertTrue(taskRepository.findById(savedTask.getId()).isPresent());
    }

    @Test
    void shouldFindTasksByStatus() {
        Task task = new Task();
        task.setStatus("NEW");
        taskRepository.save(task);

        assertEquals(1, taskRepository.findByStatus("NEW").size());
    }
}
