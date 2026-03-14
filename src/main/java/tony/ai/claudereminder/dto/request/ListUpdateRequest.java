package tony.ai.claudereminder.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ListUpdateRequest {

    private String name;

    private String color;

    private String icon;

    private Boolean showCompleted;
}
