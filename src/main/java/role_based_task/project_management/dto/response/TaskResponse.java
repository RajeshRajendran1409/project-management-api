package role_based_task.project_management.dto.response;

import role_based_task.project_management.entity.enums.Priority;
import role_based_task.project_management.entity.enums.TaskStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record TaskResponse(
        Long id,
        String title,
        String description,
        TaskStatus status,
        Priority priority,
        LocalDate dueDate,
        Long projectId,
        String assignedToEmail,
        LocalDateTime createdAt
) {}
