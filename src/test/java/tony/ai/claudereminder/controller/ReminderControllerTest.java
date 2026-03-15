package tony.ai.claudereminder.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tony.ai.claudereminder.domain.Reminder;
import tony.ai.claudereminder.domain.ReminderList;
import tony.ai.claudereminder.domain.User;
import tony.ai.claudereminder.repository.ReminderListRepository;
import tony.ai.claudereminder.repository.ReminderRepository;
import tony.ai.claudereminder.repository.UserRepository;
import tony.ai.claudereminder.security.JwtTokenProvider;

import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ReminderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ReminderListRepository reminderListRepository;

    @Autowired
    private ReminderRepository reminderRepository;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    private User testUser;
    private ReminderList testList;
    private String accessToken;

    @BeforeEach
    void setUp() {
        testUser = userRepository.save(
                User.builder().email("test@example.com").password("password123").name("테스트 유저").build()
        );
        testList = reminderListRepository.save(
                ReminderList.builder().name("업무").color("RED").sortOrder(0).user(testUser).build()
        );
        accessToken = jwtTokenProvider.generateAccessToken(testUser.getId());
    }

    private Reminder createTestReminder(String title) {
        return reminderRepository.save(
                Reminder.builder()
                        .title(title)
                        .reminderList(testList)
                        .user(testUser)
                        .build()
        );
    }

    @Nested
    @DisplayName("POST /api/reminders")
    class CreateTest {

        @Test
        @DisplayName("리마인더를 생성하면 201을 반환한다")
        void createReminder() throws Exception {
            String body = """
                    {"title": "회의 준비", "listId": "%s"}
                    """.formatted(testList.getId());

            mockMvc.perform(post("/api/reminders")
                            .contentType(MediaType.APPLICATION_JSON)
                            .header("Authorization", "Bearer " + accessToken)
                            .content(body))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.data.title").value("회의 준비"))
                    .andExpect(jsonPath("$.data.isCompleted").value(false))
                    .andExpect(jsonPath("$.data.listId").value(testList.getId().toString()));
        }

        @Test
        @DisplayName("title이 비어있으면 400을 반환한다")
        void createWithBlankTitle() throws Exception {
            String body = """
                    {"title": "", "listId": "%s"}
                    """.formatted(testList.getId());

            mockMvc.perform(post("/api/reminders")
                            .contentType(MediaType.APPLICATION_JSON)
                            .header("Authorization", "Bearer " + accessToken)
                            .content(body))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        }

        @Test
        @DisplayName("인증 없이 생성하면 401을 반환한다")
        void createWithoutAuth() throws Exception {
            String body = """
                    {"title": "회의 준비", "listId": "%s"}
                    """.formatted(testList.getId());

            mockMvc.perform(post("/api/reminders")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Nested
    @DisplayName("GET /api/reminders")
    class FindByListIdTest {

        @Test
        @DisplayName("리스트의 리마인더를 조회하면 200을 반환한다")
        void findByListId() throws Exception {
            createTestReminder("할일 1");
            createTestReminder("할일 2");

            mockMvc.perform(get("/api/reminders")
                            .param("listId", testList.getId().toString())
                            .header("Authorization", "Bearer " + accessToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data", hasSize(2)));
        }
    }

    @Nested
    @DisplayName("GET /api/reminders/{reminderId}")
    class FindByIdTest {

        @Test
        @DisplayName("ID로 리마인더를 조회하면 200을 반환한다")
        void findById() throws Exception {
            Reminder reminder = createTestReminder("회의 준비");

            mockMvc.perform(get("/api/reminders/{reminderId}", reminder.getId())
                            .header("Authorization", "Bearer " + accessToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.title").value("회의 준비"));
        }

        @Test
        @DisplayName("존재하지 않는 ID로 조회하면 404를 반환한다")
        void findByIdNotFound() throws Exception {
            mockMvc.perform(get("/api/reminders/{reminderId}", UUID.randomUUID())
                            .header("Authorization", "Bearer " + accessToken))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("PATCH /api/reminders/{reminderId}/complete")
    class ToggleCompleteTest {

        @Test
        @DisplayName("완료 토글하면 200을 반환한다")
        void toggleComplete() throws Exception {
            Reminder reminder = createTestReminder("완료할 항목");

            mockMvc.perform(patch("/api/reminders/{reminderId}/complete", reminder.getId())
                            .header("Authorization", "Bearer " + accessToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.isCompleted").value(true))
                    .andExpect(jsonPath("$.data.completedAt").isNotEmpty());
        }
    }

    @Nested
    @DisplayName("PATCH /api/reminders/{reminderId}/flag")
    class ToggleFlagTest {

        @Test
        @DisplayName("깃발 토글하면 200을 반환한다")
        void toggleFlag() throws Exception {
            Reminder reminder = createTestReminder("깃발 항목");

            mockMvc.perform(patch("/api/reminders/{reminderId}/flag", reminder.getId())
                            .header("Authorization", "Bearer " + accessToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.isFlagged").value(true));
        }
    }

    @Nested
    @DisplayName("DELETE /api/reminders/{reminderId}")
    class DeleteTest {

        @Test
        @DisplayName("리마인더를 삭제하면 200을 반환한다")
        void deleteReminder() throws Exception {
            Reminder reminder = createTestReminder("삭제할 항목");

            mockMvc.perform(delete("/api/reminders/{reminderId}", reminder.getId())
                            .header("Authorization", "Bearer " + accessToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message").value("success"));
        }
    }
}
