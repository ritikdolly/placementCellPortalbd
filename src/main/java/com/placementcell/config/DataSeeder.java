package com.placementcell.config;

import com.placementcell.entity.User;
import com.placementcell.entity.enums.Role;
import com.placementcell.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Seeds a default Placement Admin account on first startup if none exists.
 */
@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataSeeder {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner seedAdminUser() {
        return args -> {
            if (userRepository.findByRole(Role.ROLE_PLACEMENT_ADMIN).isEmpty()) {
                User admin = User.builder()
                        .email("admin@placementcell.com")
                        .password(passwordEncoder.encode("admin123"))
                        .role(Role.ROLE_PLACEMENT_ADMIN)
                        .isVerified(true)
                        .isActive(true)
                        .build();
                userRepository.save(admin);
                log.info("Default Placement Admin created → email: admin@placementcell.com / password: admin123");
            }
        };
    }
}
