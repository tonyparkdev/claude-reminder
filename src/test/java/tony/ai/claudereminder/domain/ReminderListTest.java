package tony.ai.claudereminder.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class ReminderListTest {

    private User createTestUser() {
        return User.builder()
                .email("test@example.com")
                .password("password123")
                .name("테스트 유저")
                .build();
    }

    @Nested
    @DisplayName("Builder 생성자 테스트")
    class ConstructorTest {

        @Test
        @DisplayName("모든 필드를 지정하여 생성한다")
        void createWithAllFields() {
            User user = createTestUser();

            ReminderList list = ReminderList.builder()
                    .name("업무")
                    .color("RED")
                    .icon("briefcase")
                    .isDefault(true)
                    .sortOrder(3)
                    .user(user)
                    .build();

            assertThat(list.getName()).isEqualTo("업무");
            assertThat(list.getColor()).isEqualTo("RED");
            assertThat(list.getIcon()).isEqualTo("briefcase");
            assertThat(list.getIsDefault()).isTrue();
            assertThat(list.getSortOrder()).isEqualTo(3);
            assertThat(list.getShowCompleted()).isFalse();
            assertThat(list.getUser()).isEqualTo(user);
        }

        @Test
        @DisplayName("color 미지정 시 기본값 BLUE가 설정된다")
        void defaultColor() {
            ReminderList list = ReminderList.builder()
                    .name("개인")
                    .user(createTestUser())
                    .build();

            assertThat(list.getColor()).isEqualTo("BLUE");
        }

        @Test
        @DisplayName("icon 미지정 시 기본값 list가 설정된다")
        void defaultIcon() {
            ReminderList list = ReminderList.builder()
                    .name("개인")
                    .user(createTestUser())
                    .build();

            assertThat(list.getIcon()).isEqualTo("list");
        }

        @Test
        @DisplayName("isDefault 미지정 시 false로 설정된다")
        void defaultIsDefault() {
            ReminderList list = ReminderList.builder()
                    .name("개인")
                    .user(createTestUser())
                    .build();

            assertThat(list.getIsDefault()).isFalse();
        }

        @Test
        @DisplayName("sortOrder 미지정 시 0으로 설정된다")
        void defaultSortOrder() {
            ReminderList list = ReminderList.builder()
                    .name("개인")
                    .user(createTestUser())
                    .build();

            assertThat(list.getSortOrder()).isEqualTo(0);
        }

        @Test
        @DisplayName("showCompleted는 항상 false로 초기화된다")
        void showCompletedAlwaysFalse() {
            ReminderList list = ReminderList.builder()
                    .name("개인")
                    .user(createTestUser())
                    .build();

            assertThat(list.getShowCompleted()).isFalse();
        }

        @Test
        @DisplayName("생성 직후 id와 날짜 필드는 null이다")
        void idAndDatesAreNullBeforePersist() {
            ReminderList list = ReminderList.builder()
                    .name("개인")
                    .user(createTestUser())
                    .build();

            assertThat(list.getId()).isNull();
            assertThat(list.getCreatedAt()).isNull();
            assertThat(list.getUpdatedAt()).isNull();
        }
    }

    @Nested
    @DisplayName("Update 메서드 테스트")
    class UpdateTest {

        @Test
        @DisplayName("이름을 변경한다")
        void updateName() {
            ReminderList list = ReminderList.builder()
                    .name("개인")
                    .user(createTestUser())
                    .build();

            list.updateName("업무");

            assertThat(list.getName()).isEqualTo("업무");
        }

        @Test
        @DisplayName("색상을 변경한다")
        void updateColor() {
            ReminderList list = ReminderList.builder()
                    .name("개인")
                    .user(createTestUser())
                    .build();

            list.updateColor("RED");

            assertThat(list.getColor()).isEqualTo("RED");
        }

        @Test
        @DisplayName("아이콘을 변경한다")
        void updateIcon() {
            ReminderList list = ReminderList.builder()
                    .name("개인")
                    .user(createTestUser())
                    .build();

            list.updateIcon("star");

            assertThat(list.getIcon()).isEqualTo("star");
        }

        @Test
        @DisplayName("정렬 순서를 변경한다")
        void updateSortOrder() {
            ReminderList list = ReminderList.builder()
                    .name("개인")
                    .user(createTestUser())
                    .build();

            list.updateSortOrder(5);

            assertThat(list.getSortOrder()).isEqualTo(5);
        }

        @Test
        @DisplayName("완료 항목 표시를 토글한다")
        void toggleShowCompleted() {
            ReminderList list = ReminderList.builder()
                    .name("개인")
                    .user(createTestUser())
                    .build();

            assertThat(list.getShowCompleted()).isFalse();

            list.toggleShowCompleted();
            assertThat(list.getShowCompleted()).isTrue();

            list.toggleShowCompleted();
            assertThat(list.getShowCompleted()).isFalse();
        }
    }

    @Nested
    @DisplayName("@PrePersist / @PreUpdate 콜백 테스트")
    class LifecycleCallbackTest {

        @Test
        @DisplayName("onCreate 호출 시 createdAt과 updatedAt이 설정된다")
        void onCreateSetsTimestamps() {
            ReminderList list = ReminderList.builder()
                    .name("개인")
                    .user(createTestUser())
                    .build();

            assertThat(list.getCreatedAt()).isNull();
            assertThat(list.getUpdatedAt()).isNull();

            list.onCreate();

            assertThat(list.getCreatedAt()).isNotNull();
            assertThat(list.getUpdatedAt()).isNotNull();
            assertThat(list.getUpdatedAt()).isAfterOrEqualTo(list.getCreatedAt());
        }

        @Test
        @DisplayName("onUpdate 호출 시 updatedAt만 갱신된다")
        void onUpdateRefreshesUpdatedAt() throws InterruptedException {
            ReminderList list = ReminderList.builder()
                    .name("개인")
                    .user(createTestUser())
                    .build();

            list.onCreate();
            LocalDateTime originalCreatedAt = list.getCreatedAt();
            LocalDateTime originalUpdatedAt = list.getUpdatedAt();

            Thread.sleep(10); // 시간 차이 확보

            list.onUpdate();

            assertThat(list.getCreatedAt()).isEqualTo(originalCreatedAt);
            assertThat(list.getUpdatedAt()).isAfter(originalUpdatedAt);
        }
    }
}
