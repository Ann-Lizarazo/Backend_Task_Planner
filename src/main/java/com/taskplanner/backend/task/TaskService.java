package com.taskplanner.backend.task;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public List<Task> findAll() {
        return taskRepository.findAll();
    }

    public Task create(TaskRequest request) {
        Task task = new Task(
                request.name(),
                request.description(),
                request.dueDate(),
                request.status()
        );
        return taskRepository.save(task);
    }

    public Optional<Task> update(Long id, TaskRequest request) {
        return taskRepository.findById(id).map(task -> {
            task.setName(request.name());
            task.setDescription(request.description());
            task.setDueDate(request.dueDate());
            task.setStatus(request.status());
            return taskRepository.save(task);
        });
    }

    public boolean delete(Long id) {
        if (!taskRepository.existsById(id)) {
            return false;
        }

        taskRepository.deleteById(id);
        return true;
    }
}
