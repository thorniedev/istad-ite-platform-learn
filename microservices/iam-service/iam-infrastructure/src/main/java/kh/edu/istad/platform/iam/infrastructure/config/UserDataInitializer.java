package kh.edu.istad.platform.iam.infrastructure.config;

import kh.edu.istad.platform.iam.application.port.out.RoleRepositoryPort;
import kh.edu.istad.platform.iam.application.port.out.UserRepositoryPort;
import kh.edu.istad.platform.iam.domain.model.Role;
import kh.edu.istad.platform.iam.domain.model.User;
import kh.edu.istad.platform.iam.domain.model.UserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.UUID;

@Configuration
@RequiredArgsConstructor
public class UserDataInitializer {

    private final UserRepositoryPort userRepository;
    private final RoleRepositoryPort roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;

    @Bean
    public ApplicationRunner initUsers() {
        return args -> {
            // 1. Advance PostgreSQL identity sequences past Liquibase pre-seeded IDs
            jdbcTemplate.execute("SELECT setval(pg_get_serial_sequence('users', 'id'), COALESCE((SELECT MAX(id) FROM users), 1))");
            jdbcTemplate.execute("SELECT setval(pg_get_serial_sequence('user_roles', 'id'), COALESCE((SELECT MAX(id) FROM user_roles), 1))");
            jdbcTemplate.execute("SELECT setval(pg_get_serial_sequence('roles', 'id'), COALESCE((SELECT MAX(id) FROM roles), 1))");
            jdbcTemplate.execute("SELECT setval(pg_get_serial_sequence('permissions', 'id'), COALESCE((SELECT MAX(id) FROM permissions), 1))");
            jdbcTemplate.execute("SELECT setval(pg_get_serial_sequence('role_permissions', 'id'), COALESCE((SELECT MAX(id) FROM role_permissions), 1))");

            // 2. Seed custom user if not exists
            if (!userRepository.existsByUsername("kimchanthorn")) {
                Role adminRole = roleRepository.findByName("ADMIN").orElse(null);
                Instant now = Instant.now();

                User user = User.builder()
                        .uuid(UUID.randomUUID())
                        .username("kimchanthorn")
                        .email("kimchanthon46@gmail.com")
                        .emailVerified(true)
                        .passwordHash(passwordEncoder.encode("supersecret"))
                        .givenName("Chanthorn")
                        .familyName("Kim")
                        .gender("Male")
                        .locale("en")
                        .enabled(true)
                        .accountNonExpired(true)
                        .accountNonLocked(true)
                        .credentialsNonExpired(true)
                        .createdAt(now)
                        .createdBy("SYSTEM")
                        .updatedAt(now)
                        .updatedBy("SYSTEM")
                        .build();

                if (adminRole != null) {
                    user.getRoles().add(UserRole.builder()
                            .role(adminRole)
                            .assignedAt(now)
                            .assignedBy("SYSTEM")
                            .build());
                }

                userRepository.save(user);
            }
        };
    }
}