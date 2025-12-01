package com.legaladvisor.chatservice.repository;

import com.legaladvisor.chatservice.model.ChatRoom;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface ChatRoomRepository extends MongoRepository<ChatRoom, String> {
    Optional<ChatRoom> findByClientIdAndLawyerId(String clientId, String lawyerId);
}
