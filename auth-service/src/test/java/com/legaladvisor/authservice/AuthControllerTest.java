package com.legaladvisor.authservice;

import com.fasterxml.jackson.databind.ObjectMapper;

import com.legaladvisor.authservice.Security.JwtUtil;
import com.legaladvisor.authservice.controller.AuthController;
import com.legaladvisor.authservice.dto.LoginDto;
import com.legaladvisor.authservice.dto.SignUpDto;
import com.legaladvisor.authservice.repo.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
public class AuthControllerTest {
    @Autowired MockMvc mockMvc;
    @MockBean
    UserRepository userRepository;
    @MockBean
    JwtUtil jwtUtil;

    @Autowired ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
    }

    @Test
    void signup_shouldReturnCreated() throws Exception {
        SignUpDto dto = new SignUpDto();
        dto.setEmail("test@example.com");
        dto.setPassword("password");
        dto.setRole("ROLE_CLIENT");

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated());
    }

    @Test
    void login_unknownUser_shouldReturnUnauthorized() throws Exception {
        LoginDto dto = new LoginDto();
        dto.setEmail("nope@example.com");
        dto.setPassword("pass");
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isUnauthorized());
    }
}
