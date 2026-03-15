package tony.ai.claudereminder.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import tony.ai.claudereminder.dto.response.ApiResponse;
import tony.ai.claudereminder.dto.response.ReminderResponse;
import tony.ai.claudereminder.security.UserPrincipal;
import tony.ai.claudereminder.service.ports.in.SmartListService;

import java.util.List;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {

    private final SmartListService smartListService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ReminderResponse>>> search(
            @RequestParam String q,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        List<ReminderResponse> responses = smartListService.search(userPrincipal.getId(), q);
        return ResponseEntity.ok(ApiResponse.success(responses));
    }
}
