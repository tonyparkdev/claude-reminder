package tony.ai.claudereminder.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "reminder_lists")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ReminderList {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "UUID")
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String color;

    @Column(nullable = false)
    private String icon;

    @Column(nullable = false)
    private Boolean isDefault;

    @Column(nullable = false)
    private Integer sortOrder;

    @Column(nullable = false)
    private Boolean showCompleted;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Builder
    public ReminderList(String name, String color, String icon,
                        Boolean isDefault, Integer sortOrder, User user) {
        this.name = name;
        this.color = color != null ? color : "BLUE";
        this.icon = icon != null ? icon : "list";
        this.isDefault = isDefault != null ? isDefault : false;
        this.sortOrder = sortOrder != null ? sortOrder : 0;
        this.showCompleted = false;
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

    public void updateName(String name) {
        this.name = name;
    }

    public void updateColor(String color) {
        this.color = color;
    }

    public void updateIcon(String icon) {
        this.icon = icon;
    }

    public void updateSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void toggleShowCompleted() {
        this.showCompleted = !this.showCompleted;
    }
}
