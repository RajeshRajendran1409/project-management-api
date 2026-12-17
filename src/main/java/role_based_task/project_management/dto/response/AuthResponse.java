package role_based_task.project_management.dto.response;

public record AuthResponse(
        String token,
        String email,
        String role
) {}
