
package com.temur.taskmanager;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public Task create(Task task) {
        return repository.save(task);
    }

    public List<Task> getAll(String status) {
        List<Task> tasks = repository.findAll();

        if (status == null || status.isBlank()) {
            return tasks;
        }

        return tasks.stream()
                .filter(task -> task.getStatus() != null &&
                        task.getStatus().equalsIgnoreCase(status))
                .toList();
    }

    public Task getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Task not found"
                ));
    }

    public Task update(Long id, Task updated) {
        Task task = getById(id);

        task.setTitle(updated.getTitle());
        task.setDescription(updated.getDescription());
        task.setStatus(updated.getStatus());
        task.setPriority(updated.getPriority());

        return repository.save(task);
    }

    public void delete(Long id) {
        Task task = getById(id);
        repository.delete(task);
    }
}
