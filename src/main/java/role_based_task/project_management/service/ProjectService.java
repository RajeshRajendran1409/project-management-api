package role_based_task.project_management.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import role_based_task.project_management.dto.request.ProjectRequest;
import role_based_task.project_management.dto.response.ProjectResponse;
import role_based_task.project_management.entity.Project;
import role_based_task.project_management.entity.User;
import role_based_task.project_management.exception.ResourceNotFoundException;
import role_based_task.project_management.exception.UnauthorizedActionException;
import role_based_task.project_management.repository.ProjectRepository;
import role_based_task.project_management.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    @Transactional
    public ProjectResponse createProject(ProjectRequest request, String ownerEmail) {
        User owner = getUserByEmail(ownerEmail);

        Project project = Project.builder()
                .name(request.name())
                .description(request.description())
                .owner(owner)
                .build();

        return mapToResponse(projectRepository.save(project));
    }

    @Transactional(readOnly = true)
    public Page<ProjectResponse> getAllProjects(Pageable pageable) {
        return projectRepository.findAll(pageable).map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long projectId) {
        Project project = findProjectOrThrow(projectId);
        return mapToResponse(project);
    }

    @Transactional
    public ProjectResponse updateProject(Long projectId, ProjectRequest request, String userEmail) {
        Project project = findProjectOrThrow(projectId);
        verifyOwnership(project, userEmail);

        project.setName(request.name());
        project.setDescription(request.description());

        return mapToResponse(projectRepository.save(project));
    }

    @Transactional
    public void deleteProject(Long projectId, String userEmail) {
        Project project = findProjectOrThrow(projectId);
        verifyOwnership(project, userEmail);
        projectRepository.delete(project);
    }

    private Project findProjectOrThrow(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }

    private void verifyOwnership(Project project, String userEmail) {
        if (!project.getOwner().getEmail().equals(userEmail)) {
            throw new UnauthorizedActionException("Only the project owner can modify or delete this project");
        }
    }

    private ProjectResponse mapToResponse(Project project) {
        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getOwner().getEmail(),
                project.getCreatedAt()
        );
    }
}
