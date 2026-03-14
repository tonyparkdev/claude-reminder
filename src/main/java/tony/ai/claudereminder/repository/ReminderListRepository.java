package tony.ai.claudereminder.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tony.ai.claudereminder.domain.ReminderList;

import java.util.List;
import java.util.UUID;

public interface ReminderListRepository extends JpaRepository<ReminderList, UUID> {

    List<ReminderList> findByUserIdOrderBySortOrderAsc(UUID userId);

    int countByUserId(UUID userId);
}
