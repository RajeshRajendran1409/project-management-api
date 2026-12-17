package role_based_task.project_management.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import role_based_task.project_management.entity.Project;

import org.springframework.data.domain.Pageable;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    Page<Project> findByOwnerId(Long ownerId, Pageable pageable);
}
