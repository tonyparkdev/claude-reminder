package tony.ai.claudereminder.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tony.ai.claudereminder.domain.User;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}
