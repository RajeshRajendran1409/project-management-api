package role_based_task.project_management.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import role_based_task.project_management.entity.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);

}
