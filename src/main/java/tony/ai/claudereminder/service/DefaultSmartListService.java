package tony.ai.claudereminder.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tony.ai.claudereminder.dto.response.ReminderResponse;
import tony.ai.claudereminder.dto.response.SmartListCountResponse;
import tony.ai.claudereminder.repository.ReminderRepository;
import tony.ai.claudereminder.service.ports.in.SmartListService;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DefaultSmartListService implements SmartListService {

    private final ReminderRepository reminderRepository;

    @Override
    public List<ReminderResponse> findTodayReminders(UUID userId) {
        return reminderRepository.findTodayReminders(userId, LocalDate.now())
                .stream()
                .map(ReminderResponse::from)
                .toList();
    }

    @Override
    public List<ReminderResponse> findScheduledReminders(UUID userId) {
        return reminderRepository.findScheduledReminders(userId)
                .stream()
                .map(ReminderResponse::from)
                .toList();
    }

    @Override
    public List<ReminderResponse> findAllIncompleteReminders(UUID userId) {
        return reminderRepository.findAllIncompleteReminders(userId)
                .stream()
                .map(ReminderResponse::from)
                .toList();
    }

    @Override
    public List<ReminderResponse> findFlaggedReminders(UUID userId) {
        return reminderRepository.findFlaggedReminders(userId)
                .stream()
                .map(ReminderResponse::from)
                .toList();
    }

    @Override
    public List<ReminderResponse> findCompletedReminders(UUID userId) {
        return reminderRepository.findCompletedReminders(userId)
                .stream()
                .map(ReminderResponse::from)
                .toList();
    }

    @Override
    public SmartListCountResponse getCounts(UUID userId) {
        LocalDate today = LocalDate.now();
        return SmartListCountResponse.builder()
                .today(reminderRepository.countTodayReminders(userId, today))
                .scheduled(reminderRepository.countScheduledReminders(userId))
                .all(reminderRepository.countAllIncompleteReminders(userId))
                .flagged(reminderRepository.countFlaggedReminders(userId))
                .completed(reminderRepository.countCompletedReminders(userId))
                .build();
    }

    @Override
    public List<ReminderResponse> search(UUID userId, String query) {
        return reminderRepository.searchReminders(userId, query)
                .stream()
                .map(ReminderResponse::from)
                .toList();
    }
}
