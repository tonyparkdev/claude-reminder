package tony.ai.claudereminder.service.ports.in;

import tony.ai.claudereminder.dto.request.ReminderCreateRequest;
import tony.ai.claudereminder.dto.request.ReminderUpdateRequest;
import tony.ai.claudereminder.dto.request.ReorderRequest;
import tony.ai.claudereminder.dto.response.ReminderResponse;

import java.util.List;
import java.util.UUID;

public interface ReminderService {

    ReminderResponse create(ReminderCreateRequest request, UUID userId);

    List<ReminderResponse> findByListId(UUID listId, UUID userId);

    ReminderResponse findById(UUID reminderId, UUID userId);

    ReminderResponse update(UUID reminderId, ReminderUpdateRequest request, UUID userId);

    void delete(UUID reminderId, UUID userId);

    ReminderResponse toggleComplete(UUID reminderId, UUID userId);

    ReminderResponse toggleFlag(UUID reminderId, UUID userId);

    void reorder(ReorderRequest request, UUID userId);
}
