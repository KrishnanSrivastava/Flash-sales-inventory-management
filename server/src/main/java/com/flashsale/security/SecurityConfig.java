// server/src/main/java/com/flashsale/security/SecurityConfig.java

package com.flashsale.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Main Spring Security configuration.
 * Configured for a stateless REST API using JWT and Bot Protection filters.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtFilter jwtFilter;
    private final BotFilter botFilter;

    public SecurityConfig(JwtFilter jwtFilter, BotFilter botFilter) {
        this.jwtFilter = jwtFilter;
        this.botFilter = botFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(Customizer.withDefaults())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // 1. Whitelist Auth endpoints
                .requestMatchers("/api/auth/**").permitAll()
                
                // 2. Whitelist Swagger UI and OpenAPI docs
                .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                
                // 3. Whitelist public actuator/health endpoints
                .requestMatchers("/api/public/**", "/actuator/health").permitAll()
                
                // 4. Require authentication for everything else
                .anyRequest().authenticated()
            )
            // Bot filter runs first to drop malicious traffic early and save CPU cycles
            .addFilterBefore(botFilter, UsernamePasswordAuthenticationFilter.class)
            // JWT filter handles authentication for requests that pass the bot check
            .addFilterAfter(jwtFilter, BotFilter.class);

        return http.build();
    }
}