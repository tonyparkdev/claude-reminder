package tony.ai.claudereminder.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import tony.ai.claudereminder.domain.ReminderList;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ListResponse {

    private UUID id;
    private String name;
    private String color;
    private String icon;
    private Boolean isDefault;
    private Integer sortOrder;
    private Boolean showCompleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static ListResponse from(ReminderList list) {
        return ListResponse.builder()
                .id(list.getId())
                .name(list.getName())
                .color(list.getColor())
                .icon(list.getIcon())
                .isDefault(list.getIsDefault())
                .sortOrder(list.getSortOrder())
                .showCompleted(list.getShowCompleted())
                .createdAt(list.getCreatedAt())
                .updatedAt(list.getUpdatedAt())
                .build();
    }
}
