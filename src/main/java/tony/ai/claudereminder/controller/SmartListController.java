package tony.ai.claudereminder.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tony.ai.claudereminder.dto.response.ApiResponse;
import tony.ai.claudereminder.dto.response.ReminderResponse;
import tony.ai.claudereminder.dto.response.SmartListCountResponse;
import tony.ai.claudereminder.service.ports.in.SmartListService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/smart-lists")
@RequiredArgsConstructor
public class SmartListController {

    private final SmartListService smartListService;

    @GetMapping("/today")
    public ResponseEntity<ApiResponse<List<ReminderResponse>>> today(
            @RequestHeader("X-User-Id") UUID userId) {
        List<ReminderResponse> responses = smartListService.findTodayReminders(userId);
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    @GetMapping("/scheduled")
    public ResponseEntity<ApiResponse<List<ReminderResponse>>> scheduled(
            @RequestHeader("X-User-Id") UUID userId) {
        List<ReminderResponse> responses = smartListService.findScheduledReminders(userId);
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    @GetMapping("/all")
    public ResponseEntity<ApiResponse<List<ReminderResponse>>> all(
            @RequestHeader("X-User-Id") UUID userId) {
        List<ReminderResponse> responses = smartListService.findAllIncompleteReminders(userId);
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    @GetMapping("/flagged")
    public ResponseEntity<ApiResponse<List<ReminderResponse>>> flagged(
            @RequestHeader("X-User-Id") UUID userId) {
        List<ReminderResponse> responses = smartListService.findFlaggedReminders(userId);
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    @GetMapping("/completed")
    public ResponseEntity<ApiResponse<List<ReminderResponse>>> completed(
            @RequestHeader("X-User-Id") UUID userId) {
        List<ReminderResponse> responses = smartListService.findCompletedReminders(userId);
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    @GetMapping("/counts")
    public ResponseEntity<ApiResponse<SmartListCountResponse>> counts(
            @RequestHeader("X-User-Id") UUID userId) {
        SmartListCountResponse response = smartListService.getCounts(userId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
