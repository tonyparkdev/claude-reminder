package tony.ai.claudereminder.controller;

import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tony.ai.claudereminder.domain.ReminderList;
import tony.ai.claudereminder.domain.User;
import tony.ai.claudereminder.dto.request.ListCreateRequest;
import tony.ai.claudereminder.dto.request.ListUpdateRequest;
import tony.ai.claudereminder.dto.request.ReorderRequest;
import tony.ai.claudereminder.repository.ReminderListRepository;
import tony.ai.claudereminder.repository.UserRepository;
import tony.ai.claudereminder.security.JwtTokenProvider;

import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ReminderListControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ReminderListRepository reminderListRepository;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    private User testUser;
    private String accessToken;

    @BeforeEach
    void setUp() {
        testUser = userRepository.save(
                User.builder()
                        .email("test@example.com")
                        .password("password123")
                        .name("테스트 유저")
                        .build()
        );
        accessToken = jwtTokenProvider.generateAccessToken(testUser.getId());
    }

    @Nested
    @DisplayName("POST /api/lists")
    class CreateTest {

        @Test
        @DisplayName("리스트를 생성하면 201을 반환한다")
        void createList() throws Exception {
            ListCreateRequest request = ListCreateRequest.builder()
                    .name("업무")
                    .color("RED")
                    .icon("briefcase")
                    .build();

            mockMvc.perform(post("/api/lists")
                            .contentType(MediaType.APPLICATION_JSON)
                            .header("Authorization", "Bearer " + accessToken)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.message").value("success"))
                    .andExpect(jsonPath("$.data.id").isNotEmpty())
                    .andExpect(jsonPath("$.data.name").value("업무"))
                    .andExpect(jsonPath("$.data.color").value("RED"))
                    .andExpect(jsonPath("$.data.icon").value("briefcase"))
                    .andExpect(jsonPath("$.data.isDefault").value(false))
                    .andExpect(jsonPath("$.data.showCompleted").value(false));
        }

        @Test
        @DisplayName("name이 비어있으면 400을 반환한다")
        void createListWithBlankName() throws Exception {
            ListCreateRequest request = ListCreateRequest.builder()
                    .name("")
                    .build();

            mockMvc.perform(post("/api/lists")
                            .contentType(MediaType.APPLICATION_JSON)
                            .header("Authorization", "Bearer " + accessToken)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        }

        @Test
        @DisplayName("인증 없이 생성하면 401을 반환한다")
        void createListWithoutAuth() throws Exception {
            ListCreateRequest request = ListCreateRequest.builder()
                    .name("업무")
                    .build();

            mockMvc.perform(post("/api/lists")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Nested
    @DisplayName("GET /api/lists")
    class FindAllTest {

        @Test
        @DisplayName("전체 리스트를 조회하면 200을 반환한다")
        void findAll() throws Exception {
            createTestList("업무", "RED");
            createTestList("개인", "BLUE");

            mockMvc.perform(get("/api/lists")
                            .header("Authorization", "Bearer " + accessToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message").value("success"))
                    .andExpect(jsonPath("$.data", hasSize(2)))
                    .andExpect(jsonPath("$.data[0].name").value("업무"))
                    .andExpect(jsonPath("$.data[1].name").value("개인"));
        }

        @Test
        @DisplayName("리스트가 없으면 빈 배열을 반환한다")
        void findAllEmpty() throws Exception {
            mockMvc.perform(get("/api/lists")
                            .header("Authorization", "Bearer " + accessToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data", hasSize(0)));
        }
    }

    @Nested
    @DisplayName("GET /api/lists/{listId}")
    class FindByIdTest {

        @Test
        @DisplayName("ID로 리스트를 조회하면 200을 반환한다")
        void findById() throws Exception {
            ReminderList list = createTestList("업무", "RED");

            mockMvc.perform(get("/api/lists/{listId}", list.getId())
                            .header("Authorization", "Bearer " + accessToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.id").value(list.getId().toString()))
                    .andExpect(jsonPath("$.data.name").value("업무"))
                    .andExpect(jsonPath("$.data.color").value("RED"));
        }

        @Test
        @DisplayName("존재하지 않는 ID로 조회하면 404를 반환한다")
        void findByIdNotFound() throws Exception {
            mockMvc.perform(get("/api/lists/{listId}", UUID.randomUUID())
                            .header("Authorization", "Bearer " + accessToken))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.code").value("NOT_FOUND"));
        }

        @Test
        @DisplayName("다른 사용자의 리스트를 조회하면 404를 반환한다")
        void findByIdWrongUser() throws Exception {
            ReminderList list = createTestList("업무", "RED");

            User otherUser = userRepository.save(
                    User.builder().email("other@example.com").password("pass").name("다른유저").build()
            );
            String otherToken = jwtTokenProvider.generateAccessToken(otherUser.getId());

            mockMvc.perform(get("/api/lists/{listId}", list.getId())
                            .header("Authorization", "Bearer " + otherToken))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("PUT /api/lists/{listId}")
    class UpdateTest {

        @Test
        @DisplayName("리스트를 수정하면 200을 반환한다")
        void updateList() throws Exception {
            ReminderList list = createTestList("업무", "RED");

            ListUpdateRequest request = ListUpdateRequest.builder()
                    .name("개인")
                    .color("GREEN")
                    .build();

            mockMvc.perform(put("/api/lists/{listId}", list.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .header("Authorization", "Bearer " + accessToken)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.name").value("개인"))
                    .andExpect(jsonPath("$.data.color").value("GREEN"))
                    .andExpect(jsonPath("$.data.icon").value("list"));
        }

        @Test
        @DisplayName("null 필드는 변경하지 않는다")
        void updatePartial() throws Exception {
            ReminderList list = createTestList("업무", "RED");

            ListUpdateRequest request = ListUpdateRequest.builder()
                    .name("개인")
                    .build();

            mockMvc.perform(put("/api/lists/{listId}", list.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .header("Authorization", "Bearer " + accessToken)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.name").value("개인"))
                    .andExpect(jsonPath("$.data.color").value("RED"));
        }
    }

    @Nested
    @DisplayName("DELETE /api/lists/{listId}")
    class DeleteTest {

        @Test
        @DisplayName("리스트를 삭제하면 200을 반환한다")
        void deleteList() throws Exception {
            ReminderList list = createTestList("업무", "RED");

            mockMvc.perform(delete("/api/lists/{listId}", list.getId())
                            .header("Authorization", "Bearer " + accessToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message").value("success"));
        }

        @Test
        @DisplayName("기본 리스트를 삭제하면 400을 반환한다")
        void deleteDefaultList() throws Exception {
            ReminderList defaultList = reminderListRepository.save(
                    ReminderList.builder()
                            .name("나의 리마인더")
                            .isDefault(true)
                            .sortOrder(0)
                            .user(testUser)
                            .build()
            );

            mockMvc.perform(delete("/api/lists/{listId}", defaultList.getId())
                            .header("Authorization", "Bearer " + accessToken))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("BAD_REQUEST"))
                    .andExpect(jsonPath("$.message").value(containsString("기본 리스트")));
        }
    }

    @Nested
    @DisplayName("PATCH /api/lists/reorder")
    class ReorderTest {

        @Test
        @DisplayName("리스트 순서를 변경하면 200을 반환한다")
        void reorder() throws Exception {
            ReminderList first = createTestList("첫번째", "RED");
            ReminderList second = createTestList("두번째", "BLUE");

            ReorderRequest request = ReorderRequest.builder()
                    .items(List.of(
                            ReorderRequest.OrderItem.builder()
                                    .id(first.getId()).sortOrder(1).build(),
                            ReorderRequest.OrderItem.builder()
                                    .id(second.getId()).sortOrder(0).build()
                    ))
                    .build();

            mockMvc.perform(patch("/api/lists/reorder")
                            .contentType(MediaType.APPLICATION_JSON)
                            .header("Authorization", "Bearer " + accessToken)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message").value("success"));
        }
    }

    private ReminderList createTestList(String name, String color) {
        return reminderListRepository.save(
                ReminderList.builder()
                        .name(name)
                        .color(color)
                        .sortOrder(0)
                        .user(testUser)
                        .build()
        );
    }
}
