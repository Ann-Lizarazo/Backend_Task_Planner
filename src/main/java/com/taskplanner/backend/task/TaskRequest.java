package com.taskplanner.backend.task;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record TaskRequest(
        @NotBlank(message = "El nombre no puede estar vacío")
        @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
        String name,

        @Size(max = 2000, message = "La descripción no puede superar 2000 caracteres")
        String description,

        @NotNull(message = "La fecha de entrega es requerida")
        LocalDate dueDate,

        @NotBlank(message = "El estado es requerido")
        @Pattern(
                regexp = "PENDING|IN_PROGRESS|DONE",
                message = "El estado debe ser PENDING, IN_PROGRESS o DONE"
        )
        String status,

        @Pattern(regexp = "Alta|Media|Baja")
        String priority,

        LocalDate createdAt,

        @Pattern(regexp = "^$|([01]\\d|2[0-3]):[0-5]\\d")
        String time,

        LocalDate completedAt,

        @Size(max = 80)
        String objectiveId
) {
    public TaskRequest(
            String name,
            String description,
            LocalDate dueDate,
            String status
    ) {
        this(name, description, dueDate, status, null, null, null, null, null);
    }
}
