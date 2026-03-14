package tony.ai.claudereminder.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tony.ai.claudereminder.dto.request.ListCreateRequest;
import tony.ai.claudereminder.dto.request.ListUpdateRequest;
import tony.ai.claudereminder.dto.request.ReorderRequest;
import tony.ai.claudereminder.dto.response.ApiResponse;
import tony.ai.claudereminder.dto.response.ListResponse;
import tony.ai.claudereminder.service.ports.in.ReminderListService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/lists")
@RequiredArgsConstructor
public class ReminderListController {

    private final ReminderListService reminderListService;

    @PostMapping
    public ResponseEntity<ApiResponse<ListResponse>> create(
            @Valid @RequestBody ListCreateRequest request,
            @RequestHeader("X-User-Id") UUID userId) {
        ListResponse response = reminderListService.create(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ListResponse>>> findAll(
            @RequestHeader("X-User-Id") UUID userId) {
        List<ListResponse> responses = reminderListService.findAllByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    @GetMapping("/{listId}")
    public ResponseEntity<ApiResponse<ListResponse>> findById(
            @PathVariable UUID listId,
            @RequestHeader("X-User-Id") UUID userId) {
        ListResponse response = reminderListService.findById(listId, userId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/{listId}")
    public ResponseEntity<ApiResponse<ListResponse>> update(
            @PathVariable UUID listId,
            @Valid @RequestBody ListUpdateRequest request,
            @RequestHeader("X-User-Id") UUID userId) {
        ListResponse response = reminderListService.update(listId, request, userId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @DeleteMapping("/{listId}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable UUID listId,
            @RequestHeader("X-User-Id") UUID userId) {
        reminderListService.delete(listId, userId);
        return ResponseEntity.ok(ApiResponse.success());
    }

    @PatchMapping("/reorder")
    public ResponseEntity<ApiResponse<Void>> reorder(
            @Valid @RequestBody ReorderRequest request,
            @RequestHeader("X-User-Id") UUID userId) {
        reminderListService.reorder(request, userId);
        return ResponseEntity.ok(ApiResponse.success());
    }
}
