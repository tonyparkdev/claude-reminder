package tony.ai.claudereminder.service.ports.in;

import tony.ai.claudereminder.dto.request.LoginRequest;
import tony.ai.claudereminder.dto.request.SignUpRequest;
import tony.ai.claudereminder.dto.response.AuthResponse;
import tony.ai.claudereminder.dto.response.UserResponse;

import java.util.UUID;

public interface AuthService {

    AuthResponse signup(SignUpRequest request);

    AuthResponse login(LoginRequest request);

    AuthResponse refresh(String refreshToken);

    UserResponse getCurrentUser(UUID userId);
}
