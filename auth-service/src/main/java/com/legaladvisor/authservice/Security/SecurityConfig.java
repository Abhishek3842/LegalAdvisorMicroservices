package com.legaladvisor.authservice.Security;

import com.legaladvisor.authservice.Security.JwtAuthenticatorFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {
    @Bean
    @Autowired
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        String publicKeyPem = System.getenv().getOrDefault("JWT_PUBLIC_KEY_PEM", "");

        // Disable CSRF using new method in Spring Security 6.1+
        http.csrf(AbstractHttpConfigurer::disable);

        http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/actuator/**").permitAll()
                .requestMatchers("/api/client/**").permitAll()
                .anyRequest().authenticated()
        );

        // Add JWT filter before username/password filter
        http.addFilterBefore(new JwtAuthenticatorFilter(publicKeyPem),
                UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
