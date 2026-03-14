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
import tony.ai.claudereminder.dto.request.ListCreateRequest;
import tony.ai.claudereminder.dto.request.ListUpdateRequest;
import tony.ai.claudereminder.dto.request.ReorderRequest;
import tony.ai.claudereminder.dto.response.ListResponse;
import tony.ai.claudereminder.exception.ResourceNotFoundException;
import tony.ai.claudereminder.repository.ReminderListRepository;
import tony.ai.claudereminder.repository.UserRepository;
import tony.ai.claudereminder.service.ports.in.ReminderListService;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class ReminderListServiceTest {

    @Autowired
    private ReminderListService reminderListService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ReminderListRepository reminderListRepository;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = userRepository.save(
                User.builder()
                        .email("test@example.com")
                        .password("password123")
                        .name("테스트 유저")
                        .build()
        );
    }

    @Nested
    @DisplayName("create")
    class CreateTest {

        @Test
        @DisplayName("리스트를 생성한다")
        void createList() {
            ListCreateRequest request = ListCreateRequest.builder()
                    .name("업무")
                    .color("RED")
                    .icon("briefcase")
                    .build();

            ListResponse response = reminderListService.create(request, testUser.getId());

            assertThat(response.getId()).isNotNull();
            assertThat(response.getName()).isEqualTo("업무");
            assertThat(response.getColor()).isEqualTo("RED");
            assertThat(response.getIcon()).isEqualTo("briefcase");
            assertThat(response.getIsDefault()).isFalse();
            assertThat(response.getShowCompleted()).isFalse();
            assertThat(response.getCreatedAt()).isNotNull();
            assertThat(response.getUpdatedAt()).isNotNull();
        }

        @Test
        @DisplayName("color, icon 미지정 시 기본값이 설정된다")
        void createListWithDefaults() {
            ListCreateRequest request = ListCreateRequest.builder()
                    .name("개인")
                    .build();

            ListResponse response = reminderListService.create(request, testUser.getId());

            assertThat(response.getColor()).isEqualTo("BLUE");
            assertThat(response.getIcon()).isEqualTo("list");
        }

        @Test
        @DisplayName("생성 시 sortOrder가 자동 계산된다")
        void sortOrderAutoIncrement() {
            ListCreateRequest first = ListCreateRequest.builder().name("첫번째").build();
            ListCreateRequest second = ListCreateRequest.builder().name("두번째").build();
            ListCreateRequest third = ListCreateRequest.builder().name("세번째").build();

            ListResponse r1 = reminderListService.create(first, testUser.getId());
            ListResponse r2 = reminderListService.create(second, testUser.getId());
            ListResponse r3 = reminderListService.create(third, testUser.getId());

            assertThat(r1.getSortOrder()).isEqualTo(0);
            assertThat(r2.getSortOrder()).isEqualTo(1);
            assertThat(r3.getSortOrder()).isEqualTo(2);
        }

        @Test
        @DisplayName("존재하지 않는 userId로 생성 시 예외가 발생한다")
        void createWithInvalidUser() {
            ListCreateRequest request = ListCreateRequest.builder().name("개인").build();
            UUID invalidUserId = UUID.randomUUID();

            assertThatThrownBy(() -> reminderListService.create(request, invalidUserId))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("findAllByUserId")
    class FindAllTest {

        @Test
        @DisplayName("사용자의 전체 리스트를 sortOrder 순으로 조회한다")
        void findAll() {
            reminderListService.create(ListCreateRequest.builder().name("세번째").build(), testUser.getId());
            reminderListService.create(ListCreateRequest.builder().name("첫번째").build(), testUser.getId());
            reminderListService.create(ListCreateRequest.builder().name("두번째").build(), testUser.getId());

            List<ListResponse> lists = reminderListService.findAllByUserId(testUser.getId());

            assertThat(lists).hasSize(3);
            assertThat(lists.get(0).getSortOrder()).isEqualTo(0);
            assertThat(lists.get(1).getSortOrder()).isEqualTo(1);
            assertThat(lists.get(2).getSortOrder()).isEqualTo(2);
        }

        @Test
        @DisplayName("리스트가 없으면 빈 리스트를 반환한다")
        void findAllEmpty() {
            List<ListResponse> lists = reminderListService.findAllByUserId(testUser.getId());

            assertThat(lists).isEmpty();
        }
    }

    @Nested
    @DisplayName("findById")
    class FindByIdTest {

        @Test
        @DisplayName("ID로 리스트를 조회한다")
        void findById() {
            ListResponse created = reminderListService.create(
                    ListCreateRequest.builder().name("업무").color("RED").build(),
                    testUser.getId()
            );

            ListResponse found = reminderListService.findById(created.getId(), testUser.getId());

            assertThat(found.getId()).isEqualTo(created.getId());
            assertThat(found.getName()).isEqualTo("업무");
            assertThat(found.getColor()).isEqualTo("RED");
        }

        @Test
        @DisplayName("존재하지 않는 ID로 조회 시 예외가 발생한다")
        void findByIdNotFound() {
            UUID invalidId = UUID.randomUUID();

            assertThatThrownBy(() -> reminderListService.findById(invalidId, testUser.getId()))
                    .isInstanceOf(ResourceNotFoundException.class);
        }

        @Test
        @DisplayName("다른 사용자의 리스트를 조회하면 예외가 발생한다")
        void findByIdWrongUser() {
            ListResponse created = reminderListService.create(
                    ListCreateRequest.builder().name("업무").build(),
                    testUser.getId()
            );

            User otherUser = userRepository.save(
                    User.builder().email("other@example.com").password("pass").name("다른유저").build()
            );

            assertThatThrownBy(() -> reminderListService.findById(created.getId(), otherUser.getId()))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("update")
    class UpdateTest {

        @Test
        @DisplayName("리스트 이름을 수정한다")
        void updateName() {
            ListResponse created = reminderListService.create(
                    ListCreateRequest.builder().name("업무").build(), testUser.getId()
            );

            ListUpdateRequest request = ListUpdateRequest.builder().name("개인").build();
            ListResponse updated = reminderListService.update(created.getId(), request, testUser.getId());

            assertThat(updated.getName()).isEqualTo("개인");
        }

        @Test
        @DisplayName("리스트 색상과 아이콘을 수정한다")
        void updateColorAndIcon() {
            ListResponse created = reminderListService.create(
                    ListCreateRequest.builder().name("업무").build(), testUser.getId()
            );

            ListUpdateRequest request = ListUpdateRequest.builder()
                    .color("GREEN")
                    .icon("star")
                    .build();
            ListResponse updated = reminderListService.update(created.getId(), request, testUser.getId());

            assertThat(updated.getColor()).isEqualTo("GREEN");
            assertThat(updated.getIcon()).isEqualTo("star");
        }

        @Test
        @DisplayName("showCompleted를 변경한다")
        void updateShowCompleted() {
            ListResponse created = reminderListService.create(
                    ListCreateRequest.builder().name("업무").build(), testUser.getId()
            );
            assertThat(created.getShowCompleted()).isFalse();

            ListUpdateRequest request = ListUpdateRequest.builder().showCompleted(true).build();
            ListResponse updated = reminderListService.update(created.getId(), request, testUser.getId());

            assertThat(updated.getShowCompleted()).isTrue();
        }

        @Test
        @DisplayName("null 필드는 변경하지 않는다")
        void updatePartial() {
            ListResponse created = reminderListService.create(
                    ListCreateRequest.builder().name("업무").color("RED").icon("briefcase").build(),
                    testUser.getId()
            );

            ListUpdateRequest request = ListUpdateRequest.builder().name("개인").build();
            ListResponse updated = reminderListService.update(created.getId(), request, testUser.getId());

            assertThat(updated.getName()).isEqualTo("개인");
            assertThat(updated.getColor()).isEqualTo("RED");
            assertThat(updated.getIcon()).isEqualTo("briefcase");
        }
    }

    @Nested
    @DisplayName("delete")
    class DeleteTest {

        @Test
        @DisplayName("리스트를 삭제한다")
        void deleteList() {
            ListResponse created = reminderListService.create(
                    ListCreateRequest.builder().name("업무").build(), testUser.getId()
            );

            reminderListService.delete(created.getId(), testUser.getId());

            assertThat(reminderListRepository.findById(created.getId())).isEmpty();
        }

        @Test
        @DisplayName("기본 리스트는 삭제할 수 없다")
        void cannotDeleteDefault() {
            ReminderList defaultList = reminderListRepository.save(
                    ReminderList.builder()
                            .name("나의 리마인더")
                            .isDefault(true)
                            .sortOrder(0)
                            .user(testUser)
                            .build()
            );

            assertThatThrownBy(() -> reminderListService.delete(defaultList.getId(), testUser.getId()))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("기본 리스트");
        }

        @Test
        @DisplayName("다른 사용자의 리스트를 삭제하면 예외가 발생한다")
        void deleteOtherUsersListThrows() {
            ListResponse created = reminderListService.create(
                    ListCreateRequest.builder().name("업무").build(), testUser.getId()
            );

            User otherUser = userRepository.save(
                    User.builder().email("other@example.com").password("pass").name("다른유저").build()
            );

            assertThatThrownBy(() -> reminderListService.delete(created.getId(), otherUser.getId()))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("reorder")
    class ReorderTest {

        @Test
        @DisplayName("여러 리스트의 정렬 순서를 일괄 변경한다")
        void reorder() {
            ListResponse first = reminderListService.create(
                    ListCreateRequest.builder().name("첫번째").build(), testUser.getId()
            );
            ListResponse second = reminderListService.create(
                    ListCreateRequest.builder().name("두번째").build(), testUser.getId()
            );
            ListResponse third = reminderListService.create(
                    ListCreateRequest.builder().name("세번째").build(), testUser.getId()
            );

            ReorderRequest request = ReorderRequest.builder()
                    .items(List.of(
                            ReorderRequest.OrderItem.builder()
                                    .id(first.getId()).sortOrder(2).build(),
                            ReorderRequest.OrderItem.builder()
                                    .id(second.getId()).sortOrder(0).build(),
                            ReorderRequest.OrderItem.builder()
                                    .id(third.getId()).sortOrder(1).build()
                    ))
                    .build();

            reminderListService.reorder(request, testUser.getId());

            ListResponse foundFirst = reminderListService.findById(first.getId(), testUser.getId());
            ListResponse foundSecond = reminderListService.findById(second.getId(), testUser.getId());
            ListResponse foundThird = reminderListService.findById(third.getId(), testUser.getId());

            assertThat(foundFirst.getSortOrder()).isEqualTo(2);
            assertThat(foundSecond.getSortOrder()).isEqualTo(0);
            assertThat(foundThird.getSortOrder()).isEqualTo(1);
        }

        @Test
        @DisplayName("다른 사용자의 리스트 순서를 변경하면 예외가 발생한다")
        void reorderOtherUsersListThrows() {
            ListResponse created = reminderListService.create(
                    ListCreateRequest.builder().name("업무").build(), testUser.getId()
            );

            User otherUser = userRepository.save(
                    User.builder().email("other@example.com").password("pass").name("다른유저").build()
            );

            ReorderRequest request = ReorderRequest.builder()
                    .items(List.of(
                            ReorderRequest.OrderItem.builder()
                                    .id(created.getId()).sortOrder(5).build()
                    ))
                    .build();

            assertThatThrownBy(() -> reminderListService.reorder(request, otherUser.getId()))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }
}
