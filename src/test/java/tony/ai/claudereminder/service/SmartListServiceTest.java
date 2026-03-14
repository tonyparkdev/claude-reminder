package tony.ai.claudereminder.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import tony.ai.claudereminder.domain.Reminder;
import tony.ai.claudereminder.domain.ReminderList;
import tony.ai.claudereminder.domain.User;
import tony.ai.claudereminder.dto.response.ReminderResponse;
import tony.ai.claudereminder.dto.response.SmartListCountResponse;
import tony.ai.claudereminder.enums.Priority;
import tony.ai.claudereminder.repository.ReminderListRepository;
import tony.ai.claudereminder.repository.ReminderRepository;
import tony.ai.claudereminder.repository.UserRepository;
import tony.ai.claudereminder.service.ports.in.SmartListService;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class SmartListServiceTest {

    @Autowired
    private SmartListService smartListService;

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

    private Reminder saveReminder(String title, LocalDate dueDate, boolean flagged, boolean completed) {
        Reminder reminder = reminderRepository.save(
                Reminder.builder()
                        .title(title)
                        .dueDate(dueDate)
                        .isFlagged(flagged)
                        .reminderList(testList)
                        .user(testUser)
                        .build()
        );
        if (completed) {
            reminder.toggleComplete();
            reminderRepository.save(reminder);
        }
        return reminder;
    }

    @Nested
    @DisplayName("today")
    class TodayTest {

        @Test
        @DisplayName("오늘 마감인 미완료 리마인더를 조회한다")
        void findTodayReminders() {
            saveReminder("오늘 할일", LocalDate.now(), false, false);
            saveReminder("내일 할일", LocalDate.now().plusDays(1), false, false);
            saveReminder("마감일 없음", null, false, false);

            List<ReminderResponse> result = smartListService.findTodayReminders(testUser.getId());

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getTitle()).isEqualTo("오늘 할일");
        }

        @Test
        @DisplayName("기한 지난 미완료 리마인더도 포함된다")
        void includesOverdue() {
            saveReminder("어제 할일", LocalDate.now().minusDays(1), false, false);

            List<ReminderResponse> result = smartListService.findTodayReminders(testUser.getId());

            assertThat(result).hasSize(1);
        }
    }

    @Nested
    @DisplayName("scheduled")
    class ScheduledTest {

        @Test
        @DisplayName("마감일이 있는 미완료 리마인더를 조회한다")
        void findScheduledReminders() {
            saveReminder("오늘", LocalDate.now(), false, false);
            saveReminder("내일", LocalDate.now().plusDays(1), false, false);
            saveReminder("마감일 없음", null, false, false);

            List<ReminderResponse> result = smartListService.findScheduledReminders(testUser.getId());

            assertThat(result).hasSize(2);
        }
    }

    @Nested
    @DisplayName("all")
    class AllTest {

        @Test
        @DisplayName("모든 미완료 리마인더를 조회한다")
        void findAllIncomplete() {
            saveReminder("할일 1", null, false, false);
            saveReminder("할일 2", null, false, false);
            saveReminder("완료됨", null, false, true);

            List<ReminderResponse> result = smartListService.findAllIncompleteReminders(testUser.getId());

            assertThat(result).hasSize(2);
        }
    }

    @Nested
    @DisplayName("flagged")
    class FlaggedTest {

        @Test
        @DisplayName("깃발이 설정된 미완료 리마인더를 조회한다")
        void findFlagged() {
            saveReminder("깃발 있음", null, true, false);
            saveReminder("깃발 없음", null, false, false);
            saveReminder("깃발+완료", null, true, true);

            List<ReminderResponse> result = smartListService.findFlaggedReminders(testUser.getId());

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getTitle()).isEqualTo("깃발 있음");
        }
    }

    @Nested
    @DisplayName("completed")
    class CompletedTest {

        @Test
        @DisplayName("완료된 리마인더를 조회한다")
        void findCompleted() {
            saveReminder("미완료", null, false, false);
            saveReminder("완료 1", null, false, true);
            saveReminder("완료 2", null, false, true);

            List<ReminderResponse> result = smartListService.findCompletedReminders(testUser.getId());

            assertThat(result).hasSize(2);
        }
    }

    @Nested
    @DisplayName("counts")
    class CountsTest {

        @Test
        @DisplayName("스마트 리스트 카운트를 반환한다")
        void getCounts() {
            saveReminder("오늘", LocalDate.now(), false, false);
            saveReminder("내일", LocalDate.now().plusDays(1), false, false);
            saveReminder("마감일 없음 + 깃발", null, true, false);
            saveReminder("완료됨", null, false, true);

            SmartListCountResponse counts = smartListService.getCounts(testUser.getId());

            assertThat(counts.getToday()).isEqualTo(1);
            assertThat(counts.getScheduled()).isEqualTo(2);
            assertThat(counts.getAll()).isEqualTo(3);
            assertThat(counts.getFlagged()).isEqualTo(1);
            assertThat(counts.getCompleted()).isEqualTo(1);
        }
    }

    @Nested
    @DisplayName("search")
    class SearchTest {

        @Test
        @DisplayName("제목으로 검색한다")
        void searchByTitle() {
            saveReminder("회의 준비", null, false, false);
            saveReminder("점심 약속", null, false, false);

            List<ReminderResponse> result = smartListService.search(testUser.getId(), "회의");

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getTitle()).isEqualTo("회의 준비");
        }

        @Test
        @DisplayName("검색어가 없으면 빈 결과를 반환한다")
        void searchEmpty() {
            saveReminder("회의 준비", null, false, false);

            List<ReminderResponse> result = smartListService.search(testUser.getId(), "존재하지않는검색어");

            assertThat(result).isEmpty();
        }
    }
}
