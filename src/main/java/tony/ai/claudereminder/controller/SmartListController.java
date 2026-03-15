package tony.ai.claudereminder.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import tony.ai.claudereminder.dto.response.ApiResponse;
import tony.ai.claudereminder.dto.response.ReminderResponse;
import tony.ai.claudereminder.dto.response.SmartListCountResponse;
import tony.ai.claudereminder.security.UserPrincipal;
import tony.ai.claudereminder.service.ports.in.SmartListService;

import java.util.List;

@RestController
@RequestMapping("/api/smart-lists")
@RequiredArgsConstructor
public class SmartListController {

    private final SmartListService smartListService;

    @GetMapping("/today")
    public ResponseEntity<ApiResponse<List<ReminderResponse>>> today(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        List<ReminderResponse> responses = smartListService.findTodayReminders(userPrincipal.getId());
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    @GetMapping("/scheduled")
    public ResponseEntity<ApiResponse<List<ReminderResponse>>> scheduled(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        List<ReminderResponse> responses = smartListService.findScheduledReminders(userPrincipal.getId());
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    @GetMapping("/all")
    public ResponseEntity<ApiResponse<List<ReminderResponse>>> all(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        List<ReminderResponse> responses = smartListService.findAllIncompleteReminders(userPrincipal.getId());
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    @GetMapping("/flagged")
    public ResponseEntity<ApiResponse<List<ReminderResponse>>> flagged(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        List<ReminderResponse> responses = smartListService.findFlaggedReminders(userPrincipal.getId());
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    @GetMapping("/completed")
    public ResponseEntity<ApiResponse<List<ReminderResponse>>> completed(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        List<ReminderResponse> responses = smartListService.findCompletedReminders(userPrincipal.getId());
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    @GetMapping("/counts")
    public ResponseEntity<ApiResponse<SmartListCountResponse>> counts(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        SmartListCountResponse response = smartListService.getCounts(userPrincipal.getId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
