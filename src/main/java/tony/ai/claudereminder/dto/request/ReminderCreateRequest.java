package tony.ai.claudereminder.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import tony.ai.claudereminder.enums.Priority;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReminderCreateRequest {

    @NotBlank(message = "리마인더 제목은 필수입니다.")
    private String title;

    private String notes;

    private LocalDate dueDate;

    private LocalTime dueTime;

    private Priority priority;

    private Boolean isFlagged;

    private UUID listId;
}
