package tony.ai.claudereminder.service.ports.in;

import tony.ai.claudereminder.dto.request.ListCreateRequest;
import tony.ai.claudereminder.dto.request.ListUpdateRequest;
import tony.ai.claudereminder.dto.request.ReorderRequest;
import tony.ai.claudereminder.dto.response.ListResponse;

import java.util.List;
import java.util.UUID;

public interface ReminderListService {

    ListResponse create(ListCreateRequest request, UUID userId);

    List<ListResponse> findAllByUserId(UUID userId);

    ListResponse findById(UUID listId, UUID userId);

    ListResponse update(UUID listId, ListUpdateRequest request, UUID userId);

    void delete(UUID listId, UUID userId);

    void reorder(ReorderRequest request, UUID userId);
}
