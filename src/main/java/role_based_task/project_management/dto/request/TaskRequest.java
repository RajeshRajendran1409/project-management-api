package role_based_task.project_management.dto.request;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import role_based_task.project_management.entity.enums.Priority;
import role_based_task.project_management.entity.enums.TaskStatus;

import java.time.LocalDate;

public record TaskRequest(
        @NotBlank(message = "Task title is required")
        String title,

        @Size(max = 1000, message = "Description cannot exceed 1000 characters")
        String description,

        TaskStatus status,
        Priority priority,

        @FutureOrPresent(message = "Due date cannot be in the past")
        LocalDate dueDate,

        Long assignedToId
) {}
