package tony.ai.claudereminder.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import tony.ai.claudereminder.enums.Priority;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;

class ReminderTest {

    private User createTestUser() {
        return User.builder()
                .email("test@example.com")
                .password("password123")
                .name("테스트 유저")
                .build();
    }

    private ReminderList createTestList(User user) {
        return ReminderList.builder()
                .name("업무")
                .color("RED")
                .user(user)
                .build();
    }

    @Nested
    @DisplayName("Builder 생성자 테스트")
    class BuilderTest {

        @Test
        @DisplayName("필수 필드로 리마인더를 생성한다")
        void createWithRequiredFields() {
            User user = createTestUser();
            ReminderList list = createTestList(user);

            Reminder reminder = Reminder.builder()
                    .title("회의 준비")
                    .reminderList(list)
                    .user(user)
                    .build();

            assertThat(reminder.getTitle()).isEqualTo("회의 준비");
            assertThat(reminder.getNotes()).isNull();
            assertThat(reminder.getDueDate()).isNull();
            assertThat(reminder.getDueTime()).isNull();
            assertThat(reminder.getIsCompleted()).isFalse();
            assertThat(reminder.getCompletedAt()).isNull();
            assertThat(reminder.getPriority()).isEqualTo(Priority.NONE);
            assertThat(reminder.getIsFlagged()).isFalse();
            assertThat(reminder.getSortOrder()).isEqualTo(0);
            assertThat(reminder.getReminderList()).isEqualTo(list);
            assertThat(reminder.getUser()).isEqualTo(user);
        }

        @Test
        @DisplayName("모든 필드를 지정하여 리마인더를 생성한다")
        void createWithAllFields() {
            User user = createTestUser();
            ReminderList list = createTestList(user);
            LocalDate dueDate = LocalDate.of(2026, 3, 15);
            LocalTime dueTime = LocalTime.of(14, 30);

            Reminder reminder = Reminder.builder()
                    .title("회의 준비")
                    .notes("자료 준비 필요")
                    .dueDate(dueDate)
                    .dueTime(dueTime)
                    .priority(Priority.HIGH)
                    .isFlagged(true)
                    .sortOrder(3)
                    .reminderList(list)
                    .user(user)
                    .build();

            assertThat(reminder.getTitle()).isEqualTo("회의 준비");
            assertThat(reminder.getNotes()).isEqualTo("자료 준비 필요");
            assertThat(reminder.getDueDate()).isEqualTo(dueDate);
            assertThat(reminder.getDueTime()).isEqualTo(dueTime);
            assertThat(reminder.getPriority()).isEqualTo(Priority.HIGH);
            assertThat(reminder.getIsFlagged()).isTrue();
            assertThat(reminder.getSortOrder()).isEqualTo(3);
        }

        @Test
        @DisplayName("priority 미지정 시 NONE이 기본값이다")
        void defaultPriority() {
            Reminder reminder = Reminder.builder()
                    .title("테스트")
                    .reminderList(createTestList(createTestUser()))
                    .user(createTestUser())
                    .build();

            assertThat(reminder.getPriority()).isEqualTo(Priority.NONE);
        }

        @Test
        @DisplayName("isFlagged 미지정 시 false가 기본값이다")
        void defaultIsFlagged() {
            Reminder reminder = Reminder.builder()
                    .title("테스트")
                    .reminderList(createTestList(createTestUser()))
                    .user(createTestUser())
                    .build();

            assertThat(reminder.getIsFlagged()).isFalse();
        }
    }

    @Nested
    @DisplayName("Update 메서드 테스트")
    class UpdateTest {

        @Test
        @DisplayName("제목을 수정한다")
        void updateTitle() {
            Reminder reminder = Reminder.builder()
                    .title("원래 제목")
                    .reminderList(createTestList(createTestUser()))
                    .user(createTestUser())
                    .build();

            reminder.updateTitle("수정된 제목");

            assertThat(reminder.getTitle()).isEqualTo("수정된 제목");
        }

        @Test
        @DisplayName("메모를 수정한다")
        void updateNotes() {
            Reminder reminder = Reminder.builder()
                    .title("테스트")
                    .reminderList(createTestList(createTestUser()))
                    .user(createTestUser())
                    .build();

            reminder.updateNotes("새로운 메모");

            assertThat(reminder.getNotes()).isEqualTo("새로운 메모");
        }

        @Test
        @DisplayName("마감일을 수정한다")
        void updateDueDate() {
            Reminder reminder = Reminder.builder()
                    .title("테스트")
                    .reminderList(createTestList(createTestUser()))
                    .user(createTestUser())
                    .build();

            LocalDate newDate = LocalDate.of(2026, 12, 25);
            reminder.updateDueDate(newDate);

            assertThat(reminder.getDueDate()).isEqualTo(newDate);
        }

        @Test
        @DisplayName("마감 시간을 수정한다")
        void updateDueTime() {
            Reminder reminder = Reminder.builder()
                    .title("테스트")
                    .reminderList(createTestList(createTestUser()))
                    .user(createTestUser())
                    .build();

            LocalTime newTime = LocalTime.of(9, 0);
            reminder.updateDueTime(newTime);

            assertThat(reminder.getDueTime()).isEqualTo(newTime);
        }

        @Test
        @DisplayName("우선순위를 수정한다")
        void updatePriority() {
            Reminder reminder = Reminder.builder()
                    .title("테스트")
                    .reminderList(createTestList(createTestUser()))
                    .user(createTestUser())
                    .build();

            reminder.updatePriority(Priority.HIGH);

            assertThat(reminder.getPriority()).isEqualTo(Priority.HIGH);
        }

        @Test
        @DisplayName("정렬 순서를 수정한다")
        void updateSortOrder() {
            Reminder reminder = Reminder.builder()
                    .title("테스트")
                    .reminderList(createTestList(createTestUser()))
                    .user(createTestUser())
                    .build();

            reminder.updateSortOrder(5);

            assertThat(reminder.getSortOrder()).isEqualTo(5);
        }

        @Test
        @DisplayName("리마인더 리스트를 변경한다")
        void updateReminderList() {
            User user = createTestUser();
            ReminderList list1 = createTestList(user);
            ReminderList list2 = ReminderList.builder()
                    .name("개인")
                    .color("BLUE")
                    .user(user)
                    .build();

            Reminder reminder = Reminder.builder()
                    .title("테스트")
                    .reminderList(list1)
                    .user(user)
                    .build();

            reminder.updateReminderList(list2);

            assertThat(reminder.getReminderList()).isEqualTo(list2);
        }
    }

    @Nested
    @DisplayName("Toggle 메서드 테스트")
    class ToggleTest {

        @Test
        @DisplayName("완료 토글 시 isCompleted가 true로 바뀌고 completedAt이 설정된다")
        void toggleCompleteToTrue() {
            Reminder reminder = Reminder.builder()
                    .title("테스트")
                    .reminderList(createTestList(createTestUser()))
                    .user(createTestUser())
                    .build();

            assertThat(reminder.getIsCompleted()).isFalse();

            reminder.toggleComplete();

            assertThat(reminder.getIsCompleted()).isTrue();
            assertThat(reminder.getCompletedAt()).isNotNull();
        }

        @Test
        @DisplayName("완료 상태에서 토글 시 isCompleted가 false로 바뀌고 completedAt이 null이 된다")
        void toggleCompleteToFalse() {
            Reminder reminder = Reminder.builder()
                    .title("테스트")
                    .reminderList(createTestList(createTestUser()))
                    .user(createTestUser())
                    .build();

            reminder.toggleComplete(); // true
            reminder.toggleComplete(); // false

            assertThat(reminder.getIsCompleted()).isFalse();
            assertThat(reminder.getCompletedAt()).isNull();
        }

        @Test
        @DisplayName("깃발 토글 시 isFlagged가 true로 바뀐다")
        void toggleFlagToTrue() {
            Reminder reminder = Reminder.builder()
                    .title("테스트")
                    .reminderList(createTestList(createTestUser()))
                    .user(createTestUser())
                    .build();

            assertThat(reminder.getIsFlagged()).isFalse();

            reminder.toggleFlag();

            assertThat(reminder.getIsFlagged()).isTrue();
        }

        @Test
        @DisplayName("깃발 상태에서 토글 시 isFlagged가 false로 바뀐다")
        void toggleFlagToFalse() {
            Reminder reminder = Reminder.builder()
                    .title("테스트")
                    .isFlagged(true)
                    .reminderList(createTestList(createTestUser()))
                    .user(createTestUser())
                    .build();

            reminder.toggleFlag();

            assertThat(reminder.getIsFlagged()).isFalse();
        }
    }

    @Nested
    @DisplayName("@PrePersist / @PreUpdate 콜백 테스트")
    class LifecycleTest {

        @Test
        @DisplayName("onCreate 호출 시 createdAt, updatedAt이 설정된다")
        void onCreate() {
            Reminder reminder = Reminder.builder()
                    .title("테스트")
                    .reminderList(createTestList(createTestUser()))
                    .user(createTestUser())
                    .build();

            reminder.onCreate();

            assertThat(reminder.getCreatedAt()).isNotNull();
            assertThat(reminder.getUpdatedAt()).isNotNull();
            assertThat(reminder.getCreatedAt()).isBeforeOrEqualTo(reminder.getUpdatedAt());
        }

        @Test
        @DisplayName("onUpdate 호출 시 updatedAt이 갱신된다")
        void onUpdate() {
            Reminder reminder = Reminder.builder()
                    .title("테스트")
                    .reminderList(createTestList(createTestUser()))
                    .user(createTestUser())
                    .build();

            reminder.onCreate();
            var createdAt = reminder.getCreatedAt();

            reminder.onUpdate();

            assertThat(reminder.getUpdatedAt()).isAfterOrEqualTo(createdAt);
        }
    }
}
