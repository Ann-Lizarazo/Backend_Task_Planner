package com.taskplanner.backend.task;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findAllByWorkspaceId(UUID workspaceId);

    Optional<Task> findByIdAndWorkspaceId(Long id, UUID workspaceId);

    boolean existsByIdAndWorkspaceId(Long id, UUID workspaceId);

    void deleteByIdAndWorkspaceId(Long id, UUID workspaceId);
}
