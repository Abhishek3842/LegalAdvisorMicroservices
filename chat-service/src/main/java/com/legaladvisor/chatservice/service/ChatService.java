package com.legaladvisor.chatservice.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.legaladvisor.chatservice.model.ChatMessageDocument;
import com.legaladvisor.chatservice.redis.RedisMessagePublisher;
import com.legaladvisor.chatservice.repository.ChatRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;


@Service

public class ChatService {
    private final ChatRepository chatRepository;
    private final RedisMessagePublisher publisher;
    private final ObjectMapper mapper;

    public ChatService(ChatRepository chatRepository, RedisMessagePublisher publisher, ObjectMapper mapper) {
        this.chatRepository = chatRepository;
        this.publisher = publisher;
        this.mapper = mapper;
    }

    public ChatMessageDocument processMessage(ChatMessageDocument msg) {
        try {
            msg.setCreatedAt(Instant.now());
            msg.setPersisted(true);
            ChatMessageDocument saved = chatRepository.save(msg);
            publisher.publish(mapper.writeValueAsString(saved));
            return saved;
        } catch (Exception e) {
            throw new RuntimeException("Error saving chat message", e);
        }
    }
}
