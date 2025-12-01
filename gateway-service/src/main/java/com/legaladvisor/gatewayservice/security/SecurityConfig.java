package com.legaladvisor.gatewayservice.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
@Configuration
@EnableWebFluxSecurity

public class SecurityConfig {
    @Autowired
    private JwtAuthenticationFilter jwtFilter;
    public SecurityConfig(JwtAuthenticationFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }
    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(exchange -> exchange
                        .pathMatchers("/api/auth/**").permitAll()
                        .pathMatchers("/actuator/**").permitAll()
                        .pathMatchers("/api/client/**").permitAll()
                        .pathMatchers("/api/lawyer/**").permitAll()
                        .pathMatchers("/api/chat/**").permitAll()
                        .pathMatchers("/ws/**").permitAll()           // Allow WebSocket handshake path
                        .pathMatchers("/app/**").permitAll()          // Allow STOMP messaging prefix
                        .pathMatchers("/topic/**").permitAll()        // Allow topic subscriptions
                        .pathMatchers("/api/chat/**").permitAll()
                        .pathMatchers("/api/complaints/**").permitAll()// Allow chat REST APIs if any
                        .pathMatchers("/api/documents/**").permitAll()
                        .pathMatchers("/api/webhook/**").permitAll()
                        .pathMatchers("/api/payments/**").permitAll()
                        .anyExchange().authenticated()

                )
                .securityContextRepository(jwtFilter)
                .build();
    }
}
