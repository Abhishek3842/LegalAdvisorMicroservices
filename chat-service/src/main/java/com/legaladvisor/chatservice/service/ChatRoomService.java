package com.legaladvisor.chatservice.service;

import com.legaladvisor.chatservice.model.ChatRoom;
import com.legaladvisor.chatservice.repository.ChatRepository;
import com.legaladvisor.chatservice.repository.ChatRoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.UUID;
@Service
@RequiredArgsConstructor
public class ChatRoomService {
    private final ChatRoomRepository chatRoomRepository;

    public ChatRoom getOrCreateRoom(String clientId, String lawyerId) {
        return chatRoomRepository.findByClientIdAndLawyerId(clientId, lawyerId)
                .orElseGet(() -> {
                    ChatRoom room = ChatRoom.builder()
                            .clientId(clientId)
                            .lawyerId(lawyerId)
                            .roomId("chat_" + clientId + "_" + lawyerId + "_" + UUID.randomUUID())
                            .build();
                    return chatRoomRepository.save(room);
                });
    }
}
