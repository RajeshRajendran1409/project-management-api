package role_based_task.project_management.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import role_based_task.project_management.dto.request.TaskRequest;
import role_based_task.project_management.dto.response.TaskResponse;
import role_based_task.project_management.entity.Project;
import role_based_task.project_management.entity.Task;
import role_based_task.project_management.entity.User;
import role_based_task.project_management.entity.enums.Priority;
import role_based_task.project_management.entity.enums.Role;
import role_based_task.project_management.entity.enums.TaskStatus;
import role_based_task.project_management.exception.ResourceNotFoundException;
import role_based_task.project_management.exception.UnauthorizedActionException;
import role_based_task.project_management.repository.ProjectRepository;
import role_based_task.project_management.repository.TaskRepository;
import role_based_task.project_management.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    @Transactional
    public TaskResponse createTask(Long projectId, TaskRequest request) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        User assignee = null;
        if (request.assignedToId() != null) {
            assignee = userRepository.findById(request.assignedToId())
                    .orElseThrow(() -> new ResourceNotFoundException("Assignee user not found with id: " + request.assignedToId()));
        }

        Task task = Task.builder()
                .title(request.title())
                .description(request.description())
                .status(request.status() != null ? request.status() : TaskStatus.TODO)
                .priority(request.priority() != null ? request.priority() : Priority.MEDIUM)
                .dueDate(request.dueDate())
                .project(project)
                .assignedTo(assignee)
                .build();

        return mapToResponse(taskRepository.save(task));
    }

    @Transactional(readOnly = true)
    public Page<TaskResponse> getTasksByProject(Long projectId, TaskStatus status, Pageable pageable) {
        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException("Project not found with id: " + projectId);
        }

        Page<Task> tasks = (status != null)
                ? taskRepository.findByProjectIdAndStatus(projectId, status, pageable)
                : taskRepository.findByProjectId(projectId, pageable);

        return tasks.map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public Page<TaskResponse> getMyAssignedTasks(String userEmail, Pageable pageable) {
        User user = getUserByEmail(userEmail);
        return taskRepository.findByAssignedToId(user.getId(), pageable).map(this::mapToResponse);
    }

    @Transactional
    public TaskResponse updateTaskStatus(Long taskId, TaskStatus newStatus, String userEmail) {
        Task task = findTaskOrThrow(taskId);
        User currentUser = getUserByEmail(userEmail);

        boolean isAdmin = currentUser.getRole() == Role.ROLE_ADMIN;
        boolean isAssignee = task.getAssignedTo() != null && task.getAssignedTo().getEmail().equals(userEmail);

        if (!isAdmin && !isAssignee) {
            throw new UnauthorizedActionException("You can only update status for tasks assigned to you");
        }

        task.setStatus(newStatus);
        return mapToResponse(taskRepository.save(task));
    }

    @Transactional
    public void deleteTask(Long taskId) {
        Task task = findTaskOrThrow(taskId);
        taskRepository.delete(task);
    }

    private Task findTaskOrThrow(Long taskId) {
        return taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }

    private TaskResponse mapToResponse(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                task.getDueDate(),
                task.getProject().getId(),
                task.getAssignedTo() != null ? task.getAssignedTo().getEmail() : null,
                task.getCreatedAt()
        );
    }
}
