package tony.ai.claudereminder.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import tony.ai.claudereminder.domain.Reminder;
import tony.ai.claudereminder.enums.Priority;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReminderResponse {

    private UUID id;
    private String title;
    private String notes;
    private LocalDate dueDate;
    private LocalTime dueTime;
    private Boolean isCompleted;
    private LocalDateTime completedAt;
    private Priority priority;
    private Boolean isFlagged;
    private Integer sortOrder;
    private UUID listId;
    private String listName;
    private String listColor;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static ReminderResponse from(Reminder reminder) {
        return ReminderResponse.builder()
                .id(reminder.getId())
                .title(reminder.getTitle())
                .notes(reminder.getNotes())
                .dueDate(reminder.getDueDate())
                .dueTime(reminder.getDueTime())
                .isCompleted(reminder.getIsCompleted())
                .completedAt(reminder.getCompletedAt())
                .priority(reminder.getPriority())
                .isFlagged(reminder.getIsFlagged())
                .sortOrder(reminder.getSortOrder())
                .listId(reminder.getReminderList().getId())
                .listName(reminder.getReminderList().getName())
                .listColor(reminder.getReminderList().getColor())
                .createdAt(reminder.getCreatedAt())
                .updatedAt(reminder.getUpdatedAt())
                .build();
    }
}
