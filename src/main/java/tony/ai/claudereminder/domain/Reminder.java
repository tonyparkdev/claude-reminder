package tony.ai.claudereminder.domain;

import jakarta.persistence.*;
import lombok.*;
import tony.ai.claudereminder.enums.Priority;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "reminders")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Reminder {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "UUID")
    private UUID id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String notes;

    private LocalDate dueDate;

    private LocalTime dueTime;

    @Column(nullable = false)
    private Boolean isCompleted;

    private LocalDateTime completedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Priority priority;

    @Column(nullable = false)
    private Boolean isFlagged;

    @Column(nullable = false)
    private Integer sortOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "list_id", nullable = false)
    private ReminderList reminderList;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Builder
    public Reminder(String title, String notes, LocalDate dueDate, LocalTime dueTime,
                    Priority priority, Boolean isFlagged, Integer sortOrder,
                    ReminderList reminderList, User user) {
        this.title = title;
        this.notes = notes;
        this.dueDate = dueDate;
        this.dueTime = dueTime;
        this.isCompleted = false;
        this.priority = priority != null ? priority : Priority.NONE;
        this.isFlagged = isFlagged != null ? isFlagged : false;
        this.sortOrder = sortOrder != null ? sortOrder : 0;
        this.reminderList = reminderList;
        this.user = user;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public void updateTitle(String title) {
        this.title = title;
    }

    public void updateNotes(String notes) {
        this.notes = notes;
    }

    public void updateDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public void updateDueTime(LocalTime dueTime) {
        this.dueTime = dueTime;
    }

    public void updatePriority(Priority priority) {
        this.priority = priority;
    }

    public void updateSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void updateReminderList(ReminderList reminderList) {
        this.reminderList = reminderList;
    }

    public void toggleComplete() {
        this.isCompleted = !this.isCompleted;
        this.completedAt = this.isCompleted ? LocalDateTime.now() : null;
    }

    public void toggleFlag() {
        this.isFlagged = !this.isFlagged;
    }
}
