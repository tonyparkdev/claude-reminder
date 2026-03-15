package tony.ai.claudereminder.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import tony.ai.claudereminder.dto.request.ListCreateRequest;
import tony.ai.claudereminder.dto.request.ListUpdateRequest;
import tony.ai.claudereminder.dto.request.ReorderRequest;
import tony.ai.claudereminder.dto.response.ApiResponse;
import tony.ai.claudereminder.dto.response.ListResponse;
import tony.ai.claudereminder.security.UserPrincipal;
import tony.ai.claudereminder.service.ports.in.ReminderListService;

import java.util.List;

@RestController
@RequestMapping("/api/lists")
@RequiredArgsConstructor
public class ReminderListController {

    private final ReminderListService reminderListService;

    @PostMapping
    public ResponseEntity<ApiResponse<ListResponse>> create(
            @Valid @RequestBody ListCreateRequest request,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        ListResponse response = reminderListService.create(request, userPrincipal.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ListResponse>>> findAll(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        List<ListResponse> responses = reminderListService.findAllByUserId(userPrincipal.getId());
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    @GetMapping("/{listId}")
    public ResponseEntity<ApiResponse<ListResponse>> findById(
            @PathVariable java.util.UUID listId,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        ListResponse response = reminderListService.findById(listId, userPrincipal.getId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/{listId}")
    public ResponseEntity<ApiResponse<ListResponse>> update(
            @PathVariable java.util.UUID listId,
            @Valid @RequestBody ListUpdateRequest request,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        ListResponse response = reminderListService.update(listId, request, userPrincipal.getId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @DeleteMapping("/{listId}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable java.util.UUID listId,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        reminderListService.delete(listId, userPrincipal.getId());
        return ResponseEntity.ok(ApiResponse.success());
    }

    @PatchMapping("/reorder")
    public ResponseEntity<ApiResponse<Void>> reorder(
            @Valid @RequestBody ReorderRequest request,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        reminderListService.reorder(request, userPrincipal.getId());
        return ResponseEntity.ok(ApiResponse.success());
    }
}
