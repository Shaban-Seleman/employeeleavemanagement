package com.example.employeeleavemanagement.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    
    /**
     * Password encoder bean for BCrypt hashing
     * NOTE: For development only. Production should use external user management.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    /**
     * In-memory user details service with predefined users
     * NOTE: This is for DEVELOPMENT purposes only. 
     * Production applications should use a database-backed UserDetailsService.
     * 
     * Default users:
     * - admin/admin123 (ROLE_ADMIN) - Full access
     * - user/user123 (ROLE_USER) - Limited access
     */
    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
        UserDetails admin = User.builder()
                .username("admin")
                .password(passwordEncoder.encode("admin123"))
                .roles("ADMIN")
                .build();
        
        UserDetails user = User.builder()
                .username("user")
                .password(passwordEncoder.encode("user123"))
                .roles("USER")
                .build();
        
        return new InMemoryUserDetailsManager(admin, user);
    }
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
        // CSRF disabled for stateless REST API using Basic Authentication
        // For production with session-based auth or form login, CSRF should be enabled
        // Future enhancement: Consider JWT tokens for stateless authentication
        .csrf(csrf -> csrf.disable())
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/api/leave-management/employees/**").hasRole("ADMIN")
            .requestMatchers("/api/leave-requests/**").hasAnyRole("ADMIN", "USER")
            .anyRequest().authenticated()
        )
            .httpBasic(Customizer.withDefaults());
            // Frame options disabled only for H2 console access in development
            // Should be removed or restricted in production
            http.headers(headers -> headers.frameOptions(frameOptions -> frameOptions.disable()));
        return http.build();
    }

}
