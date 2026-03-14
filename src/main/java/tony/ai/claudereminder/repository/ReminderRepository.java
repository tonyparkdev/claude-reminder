package tony.ai.claudereminder.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tony.ai.claudereminder.domain.Reminder;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface ReminderRepository extends JpaRepository<Reminder, UUID> {

    List<Reminder> findByReminderListIdAndIsCompletedFalseOrderBySortOrderAsc(UUID listId);

    List<Reminder> findByReminderListIdOrderBySortOrderAsc(UUID listId);

    int countByReminderListIdAndIsCompletedFalse(UUID listId);

    // 스마트 리스트: 오늘 (오늘 마감 + 기한 지남 미완료)
    @Query("SELECT r FROM Reminder r WHERE r.user.id = :userId AND r.isCompleted = false " +
            "AND r.dueDate IS NOT NULL AND r.dueDate <= :today ORDER BY r.dueDate ASC, r.sortOrder ASC")
    List<Reminder> findTodayReminders(@Param("userId") UUID userId, @Param("today") LocalDate today);

    // 스마트 리스트: 예정 (마감일 있는 미완료)
    @Query("SELECT r FROM Reminder r WHERE r.user.id = :userId AND r.isCompleted = false " +
            "AND r.dueDate IS NOT NULL ORDER BY r.dueDate ASC, r.sortOrder ASC")
    List<Reminder> findScheduledReminders(@Param("userId") UUID userId);

    // 스마트 리스트: 전체 (미완료 전체)
    @Query("SELECT r FROM Reminder r WHERE r.user.id = :userId AND r.isCompleted = false " +
            "ORDER BY r.sortOrder ASC")
    List<Reminder> findAllIncompleteReminders(@Param("userId") UUID userId);

    // 스마트 리스트: 깃발
    @Query("SELECT r FROM Reminder r WHERE r.user.id = :userId AND r.isCompleted = false " +
            "AND r.isFlagged = true ORDER BY r.sortOrder ASC")
    List<Reminder> findFlaggedReminders(@Param("userId") UUID userId);

    // 스마트 리스트: 완료
    @Query("SELECT r FROM Reminder r WHERE r.user.id = :userId AND r.isCompleted = true " +
            "ORDER BY r.completedAt DESC")
    List<Reminder> findCompletedReminders(@Param("userId") UUID userId);

    // 카운트 쿼리
    @Query("SELECT COUNT(r) FROM Reminder r WHERE r.user.id = :userId AND r.isCompleted = false " +
            "AND r.dueDate IS NOT NULL AND r.dueDate <= :today")
    long countTodayReminders(@Param("userId") UUID userId, @Param("today") LocalDate today);

    @Query("SELECT COUNT(r) FROM Reminder r WHERE r.user.id = :userId AND r.isCompleted = false " +
            "AND r.dueDate IS NOT NULL")
    long countScheduledReminders(@Param("userId") UUID userId);

    @Query("SELECT COUNT(r) FROM Reminder r WHERE r.user.id = :userId AND r.isCompleted = false")
    long countAllIncompleteReminders(@Param("userId") UUID userId);

    @Query("SELECT COUNT(r) FROM Reminder r WHERE r.user.id = :userId AND r.isCompleted = false " +
            "AND r.isFlagged = true")
    long countFlaggedReminders(@Param("userId") UUID userId);

    @Query("SELECT COUNT(r) FROM Reminder r WHERE r.user.id = :userId AND r.isCompleted = true")
    long countCompletedReminders(@Param("userId") UUID userId);

    // 검색 (제목 + 메모)
    @Query("SELECT r FROM Reminder r WHERE r.user.id = :userId " +
            "AND (LOWER(r.title) LIKE LOWER(CONCAT('%', :query, '%')) " +
            "OR LOWER(r.notes) LIKE LOWER(CONCAT('%', :query, '%'))) " +
            "ORDER BY r.reminderList.id, r.sortOrder ASC")
    List<Reminder> searchReminders(@Param("userId") UUID userId, @Param("query") String query);
}
