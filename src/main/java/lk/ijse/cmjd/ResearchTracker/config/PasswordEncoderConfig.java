package lk.ijse.cmjd.ResearchTracker.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * PasswordEncoder is intentionally kept in its own configuration class,
 * separate from SecurityConfig. Previously it was a @Bean method inside
 * SecurityConfig, which also had an @Autowired UserService field.
 * That created a circular dependency:
 *   SecurityConfig -> UserService -> PasswordEncoder -> (method on) SecurityConfig
 * Keeping it here means nothing needs SecurityConfig itself to be built
 * before a PasswordEncoder is available.
 */
@Configuration
public class PasswordEncoderConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
