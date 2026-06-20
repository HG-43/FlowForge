package com.flowforge.config;

import com.flowforge.entity.User;
import com.flowforge.entity.enums.Role;
import com.flowforge.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private final com.flowforge.repository.SystemSettingRepository systemSettingRepository;

    @Override
    public void run(String... args) {
        upsertDemoUser("admin@flowforge.io", "Admin@123", "System", "Admin", Role.ADMIN);
        upsertDemoUser("manager@flowforge.io", "Manager@123", "Jane", "Manager", Role.MANAGER);
        upsertDemoUser("employee@flowforge.io", "Employee@123", "John", "Employee", Role.EMPLOYEE);
        seedDefaultSettings();
    }

    private void seedDefaultSettings() {
        if (!systemSettingRepository.existsById("organization.name")) {
            systemSettingRepository.save(com.flowforge.entity.SystemSetting.builder()
                    .settingKey("organization.name")
                    .settingValue("FlowForge")
                    .updatedAt(java.time.Instant.now())
                    .build());
        }
    }

    /** Ensures demo accounts exist and always have the documented passwords. */
    private void upsertDemoUser(String email, String rawPassword, String firstName, String lastName, Role role) {
        userRepository.findByEmail(email).ifPresentOrElse(
                user -> {
                    user.setPassword(passwordEncoder.encode(rawPassword));
                    user.setActive(true);
                    user.setRole(role);
                    userRepository.save(user);
                },
                () -> userRepository.save(User.builder()
                        .email(email)
                        .password(passwordEncoder.encode(rawPassword))
                        .firstName(firstName)
                        .lastName(lastName)
                        .role(role)
                        .active(true)
                        .build())
        );
    }
}
