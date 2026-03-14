package tony.ai.claudereminder.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import tony.ai.claudereminder.domain.ReminderList;
import tony.ai.claudereminder.domain.User;
import tony.ai.claudereminder.dto.request.ReminderCreateRequest;
import tony.ai.claudereminder.dto.request.ReminderUpdateRequest;
import tony.ai.claudereminder.dto.request.ReorderRequest;
import tony.ai.claudereminder.dto.response.ReminderResponse;
import tony.ai.claudereminder.enums.Priority;
import tony.ai.claudereminder.exception.ResourceNotFoundException;
import tony.ai.claudereminder.repository.ReminderListRepository;
import tony.ai.claudereminder.repository.ReminderRepository;
import tony.ai.claudereminder.repository.UserRepository;
import tony.ai.claudereminder.service.ports.in.ReminderService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class ReminderServiceTest {

    @Autowired
    private ReminderService reminderService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ReminderListRepository reminderListRepository;

    @Autowired
    private ReminderRepository reminderRepository;

    private User testUser;
    private ReminderList testList;

    @BeforeEach
    void setUp() {
        testUser = userRepository.save(
                User.builder().email("test@example.com").password("password123").name("테스트 유저").build()
        );
        testList = reminderListRepository.save(
                ReminderList.builder().name("업무").color("RED").sortOrder(0).user(testUser).build()
        );
    }

    private ReminderCreateRequest createRequest(String title) {
        return ReminderCreateRequest.builder()
                .title(title)
                .listId(testList.getId())
                .build();
    }

    @Nested
    @DisplayName("create")
    class CreateTest {

        @Test
        @DisplayName("리마인더를 생성한다")
        void createReminder() {
            ReminderCreateRequest request = ReminderCreateRequest.builder()
                    .title("회의 준비")
                    .notes("자료 준비")
                    .dueDate(LocalDate.of(2026, 3, 15))
                    .dueTime(LocalTime.of(14, 30))
                    .priority(Priority.HIGH)
                    .isFlagged(true)
                    .listId(testList.getId())
                    .build();

            ReminderResponse response = reminderService.create(request, testUser.getId());

            assertThat(response.getId()).isNotNull();
            assertThat(response.getTitle()).isEqualTo("회의 준비");
            assertThat(response.getNotes()).isEqualTo("자료 준비");
            assertThat(response.getDueDate()).isEqualTo(LocalDate.of(2026, 3, 15));
            assertThat(response.getDueTime()).isEqualTo(LocalTime.of(14, 30));
            assertThat(response.getPriority()).isEqualTo(Priority.HIGH);
            assertThat(response.getIsFlagged()).isTrue();
            assertThat(response.getIsCompleted()).isFalse();
            assertThat(response.getListId()).isEqualTo(testList.getId());
        }

        @Test
        @DisplayName("기본값으로 리마인더를 생성한다")
        void createWithDefaults() {
            ReminderResponse response = reminderService.create(createRequest("간단한 할일"), testUser.getId());

            assertThat(response.getPriority()).isEqualTo(Priority.NONE);
            assertThat(response.getIsFlagged()).isFalse();
            assertThat(response.getIsCompleted()).isFalse();
        }

        @Test
        @DisplayName("sortOrder가 자동 계산된다")
        void autoSortOrder() {
            ReminderResponse r1 = reminderService.create(createRequest("첫번째"), testUser.getId());
            ReminderResponse r2 = reminderService.create(createRequest("두번째"), testUser.getId());

            assertThat(r1.getSortOrder()).isEqualTo(0);
            assertThat(r2.getSortOrder()).isEqualTo(1);
        }

        @Test
        @DisplayName("존재하지 않는 리스트에 생성 시 예외가 발생한다")
        void createWithInvalidList() {
            ReminderCreateRequest request = ReminderCreateRequest.builder()
                    .title("테스트")
                    .listId(UUID.randomUUID())
                    .build();

            assertThatThrownBy(() -> reminderService.create(request, testUser.getId()))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("findByListId")
    class FindByListIdTest {

        @Test
        @DisplayName("리스트의 리마인더를 조회한다")
        void findByListId() {
            reminderService.create(createRequest("첫번째"), testUser.getId());
            reminderService.create(createRequest("두번째"), testUser.getId());

            List<ReminderResponse> responses = reminderService.findByListId(testList.getId(), testUser.getId());

            assertThat(responses).hasSize(2);
        }

        @Test
        @DisplayName("다른 사용자의 리스트를 조회하면 예외가 발생한다")
        void findByListIdWrongUser() {
            User otherUser = userRepository.save(
                    User.builder().email("other@example.com").password("pass").name("다른유저").build()
            );

            assertThatThrownBy(() -> reminderService.findByListId(testList.getId(), otherUser.getId()))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("update")
    class UpdateTest {

        @Test
        @DisplayName("리마인더 제목을 수정한다")
        void updateTitle() {
            ReminderResponse created = reminderService.create(createRequest("원래 제목"), testUser.getId());

            ReminderUpdateRequest request = ReminderUpdateRequest.builder().title("수정된 제목").build();
            ReminderResponse updated = reminderService.update(created.getId(), request, testUser.getId());

            assertThat(updated.getTitle()).isEqualTo("수정된 제목");
        }

        @Test
        @DisplayName("리마인더 리스트를 변경한다")
        void moveToAnotherList() {
            ReminderResponse created = reminderService.create(createRequest("이동할 리마인더"), testUser.getId());

            ReminderList otherList = reminderListRepository.save(
                    ReminderList.builder().name("개인").color("BLUE").sortOrder(1).user(testUser).build()
            );

            ReminderUpdateRequest request = ReminderUpdateRequest.builder().listId(otherList.getId()).build();
            ReminderResponse updated = reminderService.update(created.getId(), request, testUser.getId());

            assertThat(updated.getListId()).isEqualTo(otherList.getId());
        }

        @Test
        @DisplayName("null 필드는 변경하지 않는다")
        void updatePartial() {
            ReminderCreateRequest createReq = ReminderCreateRequest.builder()
                    .title("원래 제목")
                    .notes("원래 메모")
                    .priority(Priority.HIGH)
                    .listId(testList.getId())
                    .build();
            ReminderResponse created = reminderService.create(createReq, testUser.getId());

            ReminderUpdateRequest updateReq = ReminderUpdateRequest.builder().title("수정된 제목").build();
            ReminderResponse updated = reminderService.update(created.getId(), updateReq, testUser.getId());

            assertThat(updated.getTitle()).isEqualTo("수정된 제목");
            assertThat(updated.getNotes()).isEqualTo("원래 메모");
            assertThat(updated.getPriority()).isEqualTo(Priority.HIGH);
        }
    }

    @Nested
    @DisplayName("delete")
    class DeleteTest {

        @Test
        @DisplayName("리마인더를 삭제한다")
        void deleteReminder() {
            ReminderResponse created = reminderService.create(createRequest("삭제할 항목"), testUser.getId());

            reminderService.delete(created.getId(), testUser.getId());

            assertThat(reminderRepository.findById(created.getId())).isEmpty();
        }

        @Test
        @DisplayName("다른 사용자의 리마인더를 삭제하면 예외가 발생한다")
        void deleteOtherUsersReminder() {
            ReminderResponse created = reminderService.create(createRequest("테스트"), testUser.getId());

            User otherUser = userRepository.save(
                    User.builder().email("other@example.com").password("pass").name("다른유저").build()
            );

            assertThatThrownBy(() -> reminderService.delete(created.getId(), otherUser.getId()))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("toggleComplete")
    class ToggleCompleteTest {

        @Test
        @DisplayName("리마인더를 완료 처리한다")
        void toggleCompleteToTrue() {
            ReminderResponse created = reminderService.create(createRequest("완료할 항목"), testUser.getId());

            ReminderResponse toggled = reminderService.toggleComplete(created.getId(), testUser.getId());

            assertThat(toggled.getIsCompleted()).isTrue();
            assertThat(toggled.getCompletedAt()).isNotNull();
        }

        @Test
        @DisplayName("완료된 리마인더를 미완료로 되돌린다")
        void toggleCompleteToFalse() {
            ReminderResponse created = reminderService.create(createRequest("테스트"), testUser.getId());
            reminderService.toggleComplete(created.getId(), testUser.getId());

            ReminderResponse toggled = reminderService.toggleComplete(created.getId(), testUser.getId());

            assertThat(toggled.getIsCompleted()).isFalse();
            assertThat(toggled.getCompletedAt()).isNull();
        }
    }

    @Nested
    @DisplayName("toggleFlag")
    class ToggleFlagTest {

        @Test
        @DisplayName("리마인더에 깃발을 설정한다")
        void toggleFlagToTrue() {
            ReminderResponse created = reminderService.create(createRequest("깃발 항목"), testUser.getId());

            ReminderResponse toggled = reminderService.toggleFlag(created.getId(), testUser.getId());

            assertThat(toggled.getIsFlagged()).isTrue();
        }

        @Test
        @DisplayName("깃발을 해제한다")
        void toggleFlagToFalse() {
            ReminderCreateRequest request = ReminderCreateRequest.builder()
                    .title("깃발 항목")
                    .isFlagged(true)
                    .listId(testList.getId())
                    .build();
            ReminderResponse created = reminderService.create(request, testUser.getId());

            ReminderResponse toggled = reminderService.toggleFlag(created.getId(), testUser.getId());

            assertThat(toggled.getIsFlagged()).isFalse();
        }
    }

    @Nested
    @DisplayName("reorder")
    class ReorderTest {

        @Test
        @DisplayName("리마인더 순서를 변경한다")
        void reorder() {
            ReminderResponse r1 = reminderService.create(createRequest("첫번째"), testUser.getId());
            ReminderResponse r2 = reminderService.create(createRequest("두번째"), testUser.getId());

            ReorderRequest request = ReorderRequest.builder()
                    .items(List.of(
                            ReorderRequest.OrderItem.builder().id(r1.getId()).sortOrder(1).build(),
                            ReorderRequest.OrderItem.builder().id(r2.getId()).sortOrder(0).build()
                    ))
                    .build();

            reminderService.reorder(request, testUser.getId());

            ReminderResponse found1 = reminderService.findById(r1.getId(), testUser.getId());
            ReminderResponse found2 = reminderService.findById(r2.getId(), testUser.getId());

            assertThat(found1.getSortOrder()).isEqualTo(1);
            assertThat(found2.getSortOrder()).isEqualTo(0);
        }
    }
}
