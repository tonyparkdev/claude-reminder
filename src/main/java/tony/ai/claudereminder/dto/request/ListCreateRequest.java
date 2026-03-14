package tony.ai.claudereminder.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ListCreateRequest {

    @NotBlank(message = "리스트 이름은 필수입니다.")
    private String name;

    private String color;

    private String icon;
}
