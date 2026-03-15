package tony.ai.claudereminder.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import tony.ai.claudereminder.dto.request.ReminderCreateRequest;
import tony.ai.claudereminder.dto.request.ReminderUpdateRequest;
import tony.ai.claudereminder.dto.request.ReorderRequest;
import tony.ai.claudereminder.dto.response.ApiResponse;
import tony.ai.claudereminder.dto.response.ReminderResponse;
import tony.ai.claudereminder.security.UserPrincipal;
import tony.ai.claudereminder.service.ports.in.ReminderService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/reminders")
@RequiredArgsConstructor
public class ReminderController {

    private final ReminderService reminderService;

    @PostMapping
    public ResponseEntity<ApiResponse<ReminderResponse>> create(
            @Valid @RequestBody ReminderCreateRequest request,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        ReminderResponse response = reminderService.create(request, userPrincipal.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ReminderResponse>>> findByListId(
            @RequestParam UUID listId,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        List<ReminderResponse> responses = reminderService.findByListId(listId, userPrincipal.getId());
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    @GetMapping("/{reminderId}")
    public ResponseEntity<ApiResponse<ReminderResponse>> findById(
            @PathVariable UUID reminderId,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        ReminderResponse response = reminderService.findById(reminderId, userPrincipal.getId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/{reminderId}")
    public ResponseEntity<ApiResponse<ReminderResponse>> update(
            @PathVariable UUID reminderId,
            @Valid @RequestBody ReminderUpdateRequest request,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        ReminderResponse response = reminderService.update(reminderId, request, userPrincipal.getId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @DeleteMapping("/{reminderId}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable UUID reminderId,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        reminderService.delete(reminderId, userPrincipal.getId());
        return ResponseEntity.ok(ApiResponse.success());
    }

    @PatchMapping("/{reminderId}/complete")
    public ResponseEntity<ApiResponse<ReminderResponse>> toggleComplete(
            @PathVariable UUID reminderId,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        ReminderResponse response = reminderService.toggleComplete(reminderId, userPrincipal.getId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PatchMapping("/{reminderId}/flag")
    public ResponseEntity<ApiResponse<ReminderResponse>> toggleFlag(
            @PathVariable UUID reminderId,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        ReminderResponse response = reminderService.toggleFlag(reminderId, userPrincipal.getId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PatchMapping("/reorder")
    public ResponseEntity<ApiResponse<Void>> reorder(
            @Valid @RequestBody ReorderRequest request,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        reminderService.reorder(request, userPrincipal.getId());
        return ResponseEntity.ok(ApiResponse.success());
    }
}
