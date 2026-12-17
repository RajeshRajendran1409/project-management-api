package role_based_task.project_management.dto.response;

import java.time.LocalDateTime;

public record ProjectResponse(
        Long id,
        String name,
        String description,
        String ownerEmail,
        LocalDateTime createdAt
) {}
