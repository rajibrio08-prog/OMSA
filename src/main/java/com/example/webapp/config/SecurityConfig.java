package com.example.webapp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())        // CSRF off for websockets
            .authorizeHttpRequests(auth -> auth
                .anyRequest().permitAll()        // EVERYTHING allowed — no login
            )
            .formLogin(login -> login.disable())  // Disable login form
            .httpBasic(basic -> basic.disable()); // Disable basic auth

        return http.build();
    }
}
