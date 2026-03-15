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
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import tony.ai.claudereminder.dto.request.SignUpRequest;
import tony.ai.claudereminder.dto.response.AuthResponse;
import tony.ai.claudereminder.service.ports.in.AuthService;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AuthService authService;

    @Nested
    @DisplayName("POST /api/auth/signup")
    class SignupTest {

        @Test
        @DisplayName("회원가입 성공 시 201과 토큰을 반환한다")
        void signup() throws Exception {
            String body = """
                    {"email": "new@example.com", "password": "password123", "name": "새유저"}
                    """;

            mockMvc.perform(post("/api/auth/signup")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                    .andExpect(jsonPath("$.data.refreshToken").isNotEmpty())
                    .andExpect(jsonPath("$.data.tokenType").value("Bearer"));
        }

        @Test
        @DisplayName("잘못된 이메일 형식이면 400을 반환한다")
        void signupInvalidEmail() throws Exception {
            String body = """
                    {"email": "invalid-email", "password": "password123", "name": "유저"}
                    """;

            mockMvc.perform(post("/api/auth/signup")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        }

        @Test
        @DisplayName("비밀번호가 8자 미만이면 400을 반환한다")
        void signupShortPassword() throws Exception {
            String body = """
                    {"email": "new@example.com", "password": "short", "name": "유저"}
                    """;

            mockMvc.perform(post("/api/auth/signup")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        }

        @Test
        @DisplayName("중복 이메일이면 409를 반환한다")
        void signupDuplicate() throws Exception {
            String body = """
                    {"email": "dup@example.com", "password": "password123", "name": "유저1"}
                    """;

            mockMvc.perform(post("/api/auth/signup")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isCreated());

            mockMvc.perform(post("/api/auth/signup")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.code").value("CONFLICT"));
        }
    }

    @Nested
    @DisplayName("POST /api/auth/login")
    class LoginTest {

        @BeforeEach
        void setUp() {
            authService.signup(SignUpRequest.builder()
                    .email("login@example.com")
                    .password("password123")
                    .name("유저")
                    .build());
        }

        @Test
        @DisplayName("로그인 성공 시 200과 토큰을 반환한다")
        void login() throws Exception {
            String body = """
                    {"email": "login@example.com", "password": "password123"}
                    """;

            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                    .andExpect(jsonPath("$.data.refreshToken").isNotEmpty());
        }

        @Test
        @DisplayName("잘못된 비밀번호면 401을 반환한다")
        void loginWrongPassword() throws Exception {
            String body = """
                    {"email": "login@example.com", "password": "wrongpassword"}
                    """;

            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
        }
    }

    @Nested
    @DisplayName("POST /api/auth/refresh")
    class RefreshTest {

        @Test
        @DisplayName("리프레시 토큰으로 새 토큰을 발급한다")
        void refresh() throws Exception {
            AuthResponse signup = authService.signup(SignUpRequest.builder()
                    .email("refresh@example.com")
                    .password("password123")
                    .name("유저")
                    .build());

            String body = """
                    {"refreshToken": "%s"}
                    """.formatted(signup.getRefreshToken());

            mockMvc.perform(post("/api/auth/refresh")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                    .andExpect(jsonPath("$.data.refreshToken").isNotEmpty());
        }
    }

    @Nested
    @DisplayName("GET /api/auth/me")
    class MeTest {

        @Test
        @DisplayName("인증된 사용자 정보를 반환한다")
        void me() throws Exception {
            AuthResponse signup = authService.signup(SignUpRequest.builder()
                    .email("me@example.com")
                    .password("password123")
                    .name("나")
                    .build());

            mockMvc.perform(get("/api/auth/me")
                            .header("Authorization", "Bearer " + signup.getAccessToken()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.email").value("me@example.com"))
                    .andExpect(jsonPath("$.data.name").value("나"));
        }

        @Test
        @DisplayName("인증 없이 호출하면 401을 반환한다")
        void meWithoutAuth() throws Exception {
            mockMvc.perform(get("/api/auth/me"))
                    .andExpect(status().isUnauthorized());
        }
    }
}
