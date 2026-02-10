package com.backend.taskmanagementsystem.config;

import com.backend.taskmanagementsystem.service.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.UserDetailsService;

@Configuration
public class Applicationconfig {

    @Bean
    public UserDetailsService userDetailsService(CustomUserDetailsService customUserDetailsService) {
        // Delegate to your service implementation
        return customUserDetailsService;
    }

    // ❌ Do NOT add another PasswordEncoder bean here — it's already in SecurityConfig
}
