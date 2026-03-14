package tony.ai.claudereminder.dto.request;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ListUpdateRequest {

    private String name;

    private String color;

    private String icon;

    private Boolean showCompleted;
}
