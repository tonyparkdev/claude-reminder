package tony.ai.claudereminder.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tony.ai.claudereminder.domain.Reminder;
import tony.ai.claudereminder.domain.ReminderList;
import tony.ai.claudereminder.domain.User;
import tony.ai.claudereminder.dto.request.ReminderCreateRequest;
import tony.ai.claudereminder.dto.request.ReminderUpdateRequest;
import tony.ai.claudereminder.dto.request.ReorderRequest;
import tony.ai.claudereminder.dto.response.ReminderResponse;
import tony.ai.claudereminder.exception.ResourceNotFoundException;
import tony.ai.claudereminder.repository.ReminderListRepository;
import tony.ai.claudereminder.repository.ReminderRepository;
import tony.ai.claudereminder.repository.UserRepository;
import tony.ai.claudereminder.service.ports.in.ReminderService;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DefaultReminderService implements ReminderService {

    private final ReminderRepository reminderRepository;
    private final ReminderListRepository reminderListRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public ReminderResponse create(ReminderCreateRequest request, UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("사용자", userId));

        ReminderList list = reminderListRepository.findById(request.getListId())
                .orElseThrow(() -> new ResourceNotFoundException("리스트", request.getListId()));
        validateListOwnership(list, userId);

        int nextSortOrder = reminderRepository.countByReminderListIdAndIsCompletedFalse(request.getListId());

        Reminder reminder = Reminder.builder()
                .title(request.getTitle())
                .notes(request.getNotes())
                .dueDate(request.getDueDate())
                .dueTime(request.getDueTime())
                .priority(request.getPriority())
                .isFlagged(request.getIsFlagged())
                .sortOrder(nextSortOrder)
                .reminderList(list)
                .user(user)
                .build();

        Reminder saved = reminderRepository.save(reminder);
        return ReminderResponse.from(saved);
    }

    @Override
    public List<ReminderResponse> findByListId(UUID listId, UUID userId) {
        ReminderList list = reminderListRepository.findById(listId)
                .orElseThrow(() -> new ResourceNotFoundException("리스트", listId));
        validateListOwnership(list, userId);

        return reminderRepository.findByReminderListIdOrderBySortOrderAsc(listId)
                .stream()
                .map(ReminderResponse::from)
                .toList();
    }

    @Override
    public ReminderResponse findById(UUID reminderId, UUID userId) {
        Reminder reminder = getReminderOrThrow(reminderId);
        validateOwnership(reminder, userId);
        return ReminderResponse.from(reminder);
    }

    @Override
    @Transactional
    public ReminderResponse update(UUID reminderId, ReminderUpdateRequest request, UUID userId) {
        Reminder reminder = getReminderOrThrow(reminderId);
        validateOwnership(reminder, userId);

        if (request.getTitle() != null) {
            reminder.updateTitle(request.getTitle());
        }
        if (request.getNotes() != null) {
            reminder.updateNotes(request.getNotes());
        }
        if (request.getDueDate() != null) {
            reminder.updateDueDate(request.getDueDate());
        }
        if (request.getDueTime() != null) {
            reminder.updateDueTime(request.getDueTime());
        }
        if (request.getPriority() != null) {
            reminder.updatePriority(request.getPriority());
        }
        if (request.getIsFlagged() != null) {
            if (!request.getIsFlagged().equals(reminder.getIsFlagged())) {
                reminder.toggleFlag();
            }
        }
        if (request.getListId() != null && !request.getListId().equals(reminder.getReminderList().getId())) {
            ReminderList newList = reminderListRepository.findById(request.getListId())
                    .orElseThrow(() -> new ResourceNotFoundException("리스트", request.getListId()));
            validateListOwnership(newList, userId);
            reminder.updateReminderList(newList);
        }

        return ReminderResponse.from(reminder);
    }

    @Override
    @Transactional
    public void delete(UUID reminderId, UUID userId) {
        Reminder reminder = getReminderOrThrow(reminderId);
        validateOwnership(reminder, userId);
        reminderRepository.delete(reminder);
    }

    @Override
    @Transactional
    public ReminderResponse toggleComplete(UUID reminderId, UUID userId) {
        Reminder reminder = getReminderOrThrow(reminderId);
        validateOwnership(reminder, userId);
        reminder.toggleComplete();
        return ReminderResponse.from(reminder);
    }

    @Override
    @Transactional
    public ReminderResponse toggleFlag(UUID reminderId, UUID userId) {
        Reminder reminder = getReminderOrThrow(reminderId);
        validateOwnership(reminder, userId);
        reminder.toggleFlag();
        return ReminderResponse.from(reminder);
    }

    @Override
    @Transactional
    public void reorder(ReorderRequest request, UUID userId) {
        for (ReorderRequest.OrderItem item : request.getItems()) {
            Reminder reminder = getReminderOrThrow(item.getId());
            validateOwnership(reminder, userId);
            reminder.updateSortOrder(item.getSortOrder());
        }
    }

    private Reminder getReminderOrThrow(UUID reminderId) {
        return reminderRepository.findById(reminderId)
                .orElseThrow(() -> new ResourceNotFoundException("리마인더", reminderId));
    }

    private void validateOwnership(Reminder reminder, UUID userId) {
        if (!reminder.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("리마인더", reminder.getId());
        }
    }

    private void validateListOwnership(ReminderList list, UUID userId) {
        if (!list.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("리스트", list.getId());
        }
    }
}
