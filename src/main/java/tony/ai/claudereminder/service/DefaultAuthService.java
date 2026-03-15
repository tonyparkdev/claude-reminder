package tony.ai.claudereminder.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tony.ai.claudereminder.domain.ReminderList;
import tony.ai.claudereminder.domain.User;
import tony.ai.claudereminder.dto.request.LoginRequest;
import tony.ai.claudereminder.dto.request.SignUpRequest;
import tony.ai.claudereminder.dto.response.AuthResponse;
import tony.ai.claudereminder.dto.response.UserResponse;
import tony.ai.claudereminder.exception.DuplicateResourceException;
import tony.ai.claudereminder.exception.ResourceNotFoundException;
import tony.ai.claudereminder.exception.UnauthorizedException;
import tony.ai.claudereminder.repository.ReminderListRepository;
import tony.ai.claudereminder.repository.UserRepository;
import tony.ai.claudereminder.security.JwtTokenProvider;
import tony.ai.claudereminder.service.ports.in.AuthService;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DefaultAuthService implements AuthService {

    private final UserRepository userRepository;
    private final ReminderListRepository reminderListRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Override
    @Transactional
    public AuthResponse signup(SignUpRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("이미 사용 중인 이메일입니다: " + request.getEmail());
        }

        User user = userRepository.save(
                User.builder()
                        .email(request.getEmail())
                        .password(passwordEncoder.encode(request.getPassword()))
                        .name(request.getName())
                        .build()
        );

        reminderListRepository.save(
                ReminderList.builder()
                        .name("나의 리마인더")
                        .color("BLUE")
                        .icon("list")
                        .isDefault(true)
                        .sortOrder(0)
                        .user(user)
                        .build()
        );

        String accessToken = jwtTokenProvider.generateAccessToken(user.getId());
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getId());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UnauthorizedException("이메일 또는 비밀번호가 올바르지 않습니다."));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new UnauthorizedException("이메일 또는 비밀번호가 올바르지 않습니다.");
        }

        String accessToken = jwtTokenProvider.generateAccessToken(user.getId());
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getId());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    @Override
    public AuthResponse refresh(String refreshToken) {
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new UnauthorizedException("유효하지 않은 리프레시 토큰입니다.");
        }

        if (!jwtTokenProvider.isRefreshToken(refreshToken)) {
            throw new UnauthorizedException("리프레시 토큰이 아닙니다.");
        }

        UUID userId = jwtTokenProvider.getUserIdFromToken(refreshToken);
        if (!userRepository.existsById(userId)) {
            throw new UnauthorizedException("존재하지 않는 사용자입니다.");
        }

        String newAccessToken = jwtTokenProvider.generateAccessToken(userId);
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(userId);

        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .build();
    }

    @Override
    public UserResponse getCurrentUser(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("사용자", userId));
        return UserResponse.from(user);
    }
}
