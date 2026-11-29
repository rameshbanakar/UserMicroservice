package com.example.user.Configuration;

import com.example.user.Service.JWTService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@RequiredArgsConstructor
@Configuration
public class SecurityConfig {

    private final JWTService jwtService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JWTService jWTService) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(org.springframework.security.config.http.SessionCreationPolicy.STATELESS)
                )
                .authorizeHttpRequests(authorize -> authorize
                        // Use permitAll() to avoid 403 errors if a token is accidentally sent
                        .requestMatchers(HttpMethod.POST, "/user/**", "/error").permitAll()

                        // Removed the extra escaped quotes around the actuator path
//                        .requestMatchers(HttpMethod.GET, "/actuator/beans").permitAll()

                        // Require a valid JWT for everything else
                        .anyRequest().authenticated()).addFilterBefore(new JwtFilter(jwtService),UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        // Creates a BCrypt hasher with a default strength of 10
        return new BCryptPasswordEncoder();
    }
}