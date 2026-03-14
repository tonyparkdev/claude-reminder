package tony.ai.claudereminder.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tony.ai.claudereminder.domain.ReminderList;
import tony.ai.claudereminder.domain.User;
import tony.ai.claudereminder.dto.request.ListCreateRequest;
import tony.ai.claudereminder.dto.request.ListUpdateRequest;
import tony.ai.claudereminder.dto.request.ReorderRequest;
import tony.ai.claudereminder.dto.response.ListResponse;
import tony.ai.claudereminder.exception.ResourceNotFoundException;
import tony.ai.claudereminder.repository.ReminderListRepository;
import tony.ai.claudereminder.repository.UserRepository;
import tony.ai.claudereminder.service.ports.in.ReminderListService;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DefaultReminderListService implements ReminderListService {

    private final ReminderListRepository reminderListRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public ListResponse create(ListCreateRequest request, UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("사용자", userId));

        int nextSortOrder = reminderListRepository.countByUserId(userId);

        ReminderList list = ReminderList.builder()
                .name(request.getName())
                .color(request.getColor())
                .icon(request.getIcon())
                .sortOrder(nextSortOrder)
                .user(user)
                .build();

        ReminderList saved = reminderListRepository.save(list);
        return ListResponse.from(saved);
    }

    @Override
    public List<ListResponse> findAllByUserId(UUID userId) {
        return reminderListRepository.findByUserIdOrderBySortOrderAsc(userId)
                .stream()
                .map(ListResponse::from)
                .toList();
    }

    @Override
    public ListResponse findById(UUID listId, UUID userId) {
        ReminderList list = getListOrThrow(listId);
        validateOwnership(list, userId);
        return ListResponse.from(list);
    }

    @Override
    @Transactional
    public ListResponse update(UUID listId, ListUpdateRequest request, UUID userId) {
        ReminderList list = getListOrThrow(listId);
        validateOwnership(list, userId);

        if (request.getName() != null) {
            list.updateName(request.getName());
        }
        if (request.getColor() != null) {
            list.updateColor(request.getColor());
        }
        if (request.getIcon() != null) {
            list.updateIcon(request.getIcon());
        }
        if (request.getShowCompleted() != null) {
            if (!request.getShowCompleted().equals(list.getShowCompleted())) {
                list.toggleShowCompleted();
            }
        }

        return ListResponse.from(list);
    }

    @Override
    @Transactional
    public void delete(UUID listId, UUID userId) {
        ReminderList list = getListOrThrow(listId);
        validateOwnership(list, userId);

        if (list.getIsDefault()) {
            throw new IllegalStateException("기본 리스트는 삭제할 수 없습니다.");
        }

        reminderListRepository.delete(list);
    }

    @Override
    @Transactional
    public void reorder(ReorderRequest request, UUID userId) {
        for (ReorderRequest.OrderItem item : request.getItems()) {
            ReminderList list = getListOrThrow(item.getId());
            validateOwnership(list, userId);
            list.updateSortOrder(item.getSortOrder());
        }
    }

    private ReminderList getListOrThrow(UUID listId) {
        return reminderListRepository.findById(listId)
                .orElseThrow(() -> new ResourceNotFoundException("리스트", listId));
    }

    private void validateOwnership(ReminderList list, UUID userId) {
        if (!list.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("리스트", list.getId());
        }
    }
}
