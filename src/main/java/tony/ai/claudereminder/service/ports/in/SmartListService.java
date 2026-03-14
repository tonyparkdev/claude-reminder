package tony.ai.claudereminder.service.ports.in;

import tony.ai.claudereminder.dto.response.ReminderResponse;
import tony.ai.claudereminder.dto.response.SmartListCountResponse;

import java.util.List;
import java.util.UUID;

public interface SmartListService {

    List<ReminderResponse> findTodayReminders(UUID userId);

    List<ReminderResponse> findScheduledReminders(UUID userId);

    List<ReminderResponse> findAllIncompleteReminders(UUID userId);

    List<ReminderResponse> findFlaggedReminders(UUID userId);

    List<ReminderResponse> findCompletedReminders(UUID userId);

    SmartListCountResponse getCounts(UUID userId);

    List<ReminderResponse> search(UUID userId, String query);
}
