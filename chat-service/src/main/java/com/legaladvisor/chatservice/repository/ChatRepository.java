package com.legaladvisor.chatservice.repository;

import com.legaladvisor.chatservice.model.ChatMessageDocument;
import java.util.Optional;
import com.legaladvisor.chatservice.model.ChatRoom;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
public interface ChatRepository extends MongoRepository<ChatMessageDocument, String> {
    List<ChatMessageDocument> findByRoomId(String roomId);

}
