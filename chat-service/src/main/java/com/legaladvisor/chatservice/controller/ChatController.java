package com.legaladvisor.chatservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.legaladvisor.chatservice.model.ChatMessageDocument;
import com.legaladvisor.chatservice.redis.RedisMessagePublisher;
import com.legaladvisor.chatservice.repository.ChatRepository;
import com.legaladvisor.chatservice.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Controller


public class ChatController {
    @Autowired
    private final ChatRepository chatRepository;
    private final RedisMessagePublisher publisher;
    private final ObjectMapper mapper;
    private final Map<String, String> activeRooms = new HashMap<>();
    private final ChatService chatService;
    public ChatController(ChatRepository chatRepository, RedisMessagePublisher publisher, ObjectMapper mapper, ChatService chatService) {
        this.chatRepository = chatRepository;
        this.publisher = publisher;
        this.mapper = mapper;
        this.chatService = chatService;
    }

    @MessageMapping("/chat.send")
    @SendTo("/topic/room.{roomId}")
    public void sendMessage(@Payload ChatMessageDocument incoming,
                            SimpMessageHeaderAccessor headerAccessor) throws Exception {
        String userId = (String) headerAccessor.getSessionAttributes().get("userId");

        incoming.setSenderId(userId); // automatically set the sender
        incoming.setCreatedAt(Instant.now());
        incoming.setPersisted(true);

        ChatMessageDocument saved = chatRepository.save(incoming);
        System.out.println("💾 Saved message ID: " + saved.getId());

        String json = mapper.writeValueAsString(saved);
        publisher.publish(json);
        System.out.println("🚀 Published message to Redis: " + json);
    }


    @GetMapping("/api/chat/test")
    @ResponseBody
    public String test() {
        return "Chat service is running ✅";
    }
    @GetMapping("/ws")
    public String test1() {
        return "WebSocket endpoint here!";
    }
    @PostMapping("/unlock")
    public Map<String, String> unlockChat(@RequestBody Map<String, String> body) {
        String clientId = body.get("clientId");
        String lawyerId = body.get("lawyerId");
        String roomId = UUID.randomUUID().toString();

        activeRooms.put(clientId + "-" + lawyerId, roomId);

        Map<String, String> res = new HashMap<>();
        res.put("roomId", roomId);
        res.put("status", "Chat unlocked ✅");
        return res;
    }

}
