package com.legaladvisor.chatservice.controller;


import com.legaladvisor.chatservice.model.ChatMessageDocument;
import com.legaladvisor.chatservice.model.ChatRoom;
import com.legaladvisor.chatservice.repository.ChatRepository;
import com.legaladvisor.chatservice.service.ChatRoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatRoomController {
    private final ChatRoomService chatRoomService;
    private final ChatRepository chatRepository;
    @PostMapping("/start")
    public ResponseEntity<ChatRoom> startChat(@RequestBody Map<String, String> body) {
        String clientId = body.get("clientId");
        String lawyerId = body.get("lawyerId");
        ChatRoom room = chatRoomService.getOrCreateRoom(clientId, lawyerId);
        return ResponseEntity.ok(room);
    }
    @GetMapping("/messages/{roomId}")
    public List<ChatMessageDocument> getMessages(@PathVariable String roomId) {
        return chatRepository.findByRoomId(roomId);
    }
}
