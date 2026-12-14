package com.taskplanner.backend.task;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public List<Task> findAll(UUID workspaceId) {
        return taskRepository.findAllByWorkspaceId(workspaceId);
    }

    public Task create(TaskRequest request, UUID workspaceId) {
        Task task = new Task(
                request.name(),
                request.description(),
                request.dueDate(),
                request.status()
        );
        task.setWorkspaceId(workspaceId);
        aplicarCamposOpcionales(task, request, true);
        return taskRepository.save(task);
    }

    public Optional<Task> update(Long id, UUID workspaceId, TaskRequest request) {
        return taskRepository.findByIdAndWorkspaceId(id, workspaceId).map(task -> {
            task.setName(request.name());
            task.setDescription(request.description());
            task.setDueDate(request.dueDate());
            task.setStatus(request.status());
            aplicarCamposOpcionales(task, request, false);
            return taskRepository.save(task);
        });
    }

    private void aplicarCamposOpcionales(Task task, TaskRequest request, boolean nueva) {
        task.setPriority(request.priority() == null ? "Media" : request.priority());
        task.setTime(request.time() == null ? "" : request.time());
        task.setObjectiveId(request.objectiveId() == null ? "" : request.objectiveId());

        if (request.createdAt() != null) {
            task.setCreatedAt(request.createdAt());
        } else if (nueva) {
            task.setCreatedAt(LocalDate.now());
        }

        if ("DONE".equals(request.status())) {
            task.setCompletedAt(
                    request.completedAt() == null ? LocalDate.now() : request.completedAt()
            );
        } else {
            task.setCompletedAt(null);
        }
    }

    @Transactional
    public boolean delete(Long id, UUID workspaceId) {
        if (!taskRepository.existsByIdAndWorkspaceId(id, workspaceId)) {
            return false;
        }

        taskRepository.deleteByIdAndWorkspaceId(id, workspaceId);
        return true;
    }
}

