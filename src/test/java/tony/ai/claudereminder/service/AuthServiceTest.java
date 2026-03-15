package tony.ai.claudereminder.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import tony.ai.claudereminder.domain.User;
import tony.ai.claudereminder.dto.request.LoginRequest;
import tony.ai.claudereminder.dto.request.SignUpRequest;
import tony.ai.claudereminder.dto.response.AuthResponse;
import tony.ai.claudereminder.dto.response.UserResponse;
import tony.ai.claudereminder.exception.DuplicateResourceException;
import tony.ai.claudereminder.exception.UnauthorizedException;
import tony.ai.claudereminder.repository.ReminderListRepository;
import tony.ai.claudereminder.repository.UserRepository;
import tony.ai.claudereminder.security.JwtTokenProvider;
import tony.ai.claudereminder.service.ports.in.AuthService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class AuthServiceTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ReminderListRepository reminderListRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Nested
    @DisplayName("signup")
    class SignupTest {

        @Test
        @DisplayName("회원가입 성공 시 JWT 토큰을 반환한다")
        void signupSuccess() {
            SignUpRequest request = SignUpRequest.builder()
                    .email("newuser@example.com")
                    .password("password123")
                    .name("새 유저")
                    .build();

            AuthResponse response = authService.signup(request);

            assertThat(response.getAccessToken()).isNotBlank();
            assertThat(response.getRefreshToken()).isNotBlank();
            assertThat(response.getTokenType()).isEqualTo("Bearer");
        }

        @Test
        @DisplayName("회원가입 시 비밀번호가 BCrypt로 해시된다")
        void signupPasswordHashed() {
            SignUpRequest request = SignUpRequest.builder()
                    .email("newuser@example.com")
                    .password("password123")
                    .name("새 유저")
                    .build();

            authService.signup(request);

            User user = userRepository.findByEmail("newuser@example.com").orElseThrow();
            assertThat(passwordEncoder.matches("password123", user.getPassword())).isTrue();
            assertThat(user.getPassword()).isNotEqualTo("password123");
        }

        @Test
        @DisplayName("회원가입 시 기본 리스트가 자동 생성된다")
        void signupCreatesDefaultList() {
            SignUpRequest request = SignUpRequest.builder()
                    .email("newuser@example.com")
                    .password("password123")
                    .name("새 유저")
                    .build();

            authService.signup(request);

            User user = userRepository.findByEmail("newuser@example.com").orElseThrow();
            var lists = reminderListRepository.findByUserIdOrderBySortOrderAsc(user.getId());
            assertThat(lists).hasSize(1);
            assertThat(lists.get(0).getName()).isEqualTo("나의 리마인더");
            assertThat(lists.get(0).getIsDefault()).isTrue();
        }

        @Test
        @DisplayName("중복 이메일로 회원가입 시 예외가 발생한다")
        void signupDuplicateEmail() {
            SignUpRequest request = SignUpRequest.builder()
                    .email("dup@example.com")
                    .password("password123")
                    .name("유저 1")
                    .build();
            authService.signup(request);

            SignUpRequest duplicate = SignUpRequest.builder()
                    .email("dup@example.com")
                    .password("password456")
                    .name("유저 2")
                    .build();

            assertThatThrownBy(() -> authService.signup(duplicate))
                    .isInstanceOf(DuplicateResourceException.class);
        }
    }

    @Nested
    @DisplayName("login")
    class LoginTest {

        @Test
        @DisplayName("로그인 성공 시 JWT 토큰을 반환한다")
        void loginSuccess() {
            authService.signup(SignUpRequest.builder()
                    .email("login@example.com")
                    .password("password123")
                    .name("유저")
                    .build());

            LoginRequest loginRequest = LoginRequest.builder()
                    .email("login@example.com")
                    .password("password123")
                    .build();

            AuthResponse response = authService.login(loginRequest);

            assertThat(response.getAccessToken()).isNotBlank();
            assertThat(response.getRefreshToken()).isNotBlank();
        }

        @Test
        @DisplayName("잘못된 비밀번호로 로그인 시 예외가 발생한다")
        void loginWrongPassword() {
            authService.signup(SignUpRequest.builder()
                    .email("login@example.com")
                    .password("password123")
                    .name("유저")
                    .build());

            LoginRequest loginRequest = LoginRequest.builder()
                    .email("login@example.com")
                    .password("wrongpassword")
                    .build();

            assertThatThrownBy(() -> authService.login(loginRequest))
                    .isInstanceOf(UnauthorizedException.class);
        }

        @Test
        @DisplayName("존재하지 않는 이메일로 로그인 시 예외가 발생한다")
        void loginNonexistentEmail() {
            LoginRequest loginRequest = LoginRequest.builder()
                    .email("nonexistent@example.com")
                    .password("password123")
                    .build();

            assertThatThrownBy(() -> authService.login(loginRequest))
                    .isInstanceOf(UnauthorizedException.class);
        }
    }

    @Nested
    @DisplayName("refresh")
    class RefreshTest {

        @Test
        @DisplayName("유효한 리프레시 토큰으로 새 토큰을 발급한다")
        void refreshSuccess() {
            AuthResponse signupResponse = authService.signup(SignUpRequest.builder()
                    .email("refresh@example.com")
                    .password("password123")
                    .name("유저")
                    .build());

            AuthResponse refreshResponse = authService.refresh(signupResponse.getRefreshToken());

            assertThat(refreshResponse.getAccessToken()).isNotBlank();
            assertThat(refreshResponse.getRefreshToken()).isNotBlank();
            assertThat(jwtTokenProvider.validateToken(refreshResponse.getAccessToken())).isTrue();
        }

        @Test
        @DisplayName("액세스 토큰으로 리프레시 시 예외가 발생한다")
        void refreshWithAccessToken() {
            AuthResponse signupResponse = authService.signup(SignUpRequest.builder()
                    .email("refresh@example.com")
                    .password("password123")
                    .name("유저")
                    .build());

            assertThatThrownBy(() -> authService.refresh(signupResponse.getAccessToken()))
                    .isInstanceOf(UnauthorizedException.class);
        }

        @Test
        @DisplayName("유효하지 않은 토큰으로 리프레시 시 예외가 발생한다")
        void refreshWithInvalidToken() {
            assertThatThrownBy(() -> authService.refresh("invalid-token"))
                    .isInstanceOf(UnauthorizedException.class);
        }
    }

    @Nested
    @DisplayName("getCurrentUser")
    class GetCurrentUserTest {

        @Test
        @DisplayName("현재 사용자 정보를 반환한다")
        void getCurrentUser() {
            AuthResponse signupResponse = authService.signup(SignUpRequest.builder()
                    .email("me@example.com")
                    .password("password123")
                    .name("나")
                    .build());

            var userId = jwtTokenProvider.getUserIdFromToken(signupResponse.getAccessToken());
            UserResponse userResponse = authService.getCurrentUser(userId);

            assertThat(userResponse.getEmail()).isEqualTo("me@example.com");
            assertThat(userResponse.getName()).isEqualTo("나");
        }
    }
}
