package tony.ai.claudereminder.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tony.ai.claudereminder.dto.response.ApiResponse;
import tony.ai.claudereminder.dto.response.ReminderResponse;
import tony.ai.claudereminder.service.ports.in.SmartListService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {

    private final SmartListService smartListService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ReminderResponse>>> search(
            @RequestParam String q,
            @RequestHeader("X-User-Id") UUID userId) {
        List<ReminderResponse> responses = smartListService.search(userId, q);
        return ResponseEntity.ok(ApiResponse.success(responses));
    }
}
