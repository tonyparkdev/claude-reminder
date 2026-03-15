package tony.ai.claudereminder.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tony.ai.claudereminder.domain.ReminderList;
import tony.ai.claudereminder.domain.User;
import tony.ai.claudereminder.repository.ReminderListRepository;
import tony.ai.claudereminder.repository.UserRepository;

@Slf4j
@Component
@Profile("!test")
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final ReminderListRepository reminderListRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (userRepository.existsByEmail("test@example.com")) {
            log.info("테스트 데이터가 이미 존재합니다.");
            return;
        }

        User testUser = userRepository.save(
                User.builder()
                        .email("test@example.com")
                        .password(passwordEncoder.encode("password123"))
                        .name("테스트 유저")
                        .build()
        );
        log.info("테스트 유저 생성 완료: {}", testUser.getId());

        ReminderList defaultList = reminderListRepository.save(
                ReminderList.builder()
                        .name("나의 리마인더")
                        .color("BLUE")
                        .icon("list")
                        .isDefault(true)
                        .sortOrder(0)
                        .user(testUser)
                        .build()
        );
        log.info("기본 리스트 생성 완료: {}", defaultList.getId());
    }
}
