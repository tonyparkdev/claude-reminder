package tony.ai.claudereminder.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SmartListCountResponse {

    private long today;
    private long scheduled;
    private long all;
    private long flagged;
    private long completed;
}
