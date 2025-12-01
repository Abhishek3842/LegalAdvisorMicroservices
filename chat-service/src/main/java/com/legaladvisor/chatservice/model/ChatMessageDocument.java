package com.legaladvisor.chatservice.model;

import org.springframework.data.annotation.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "chat_messages")
public class ChatMessageDocument {
    @Id
    private String id;
    private String roomId;       // chat room id (temp or real)
    private String senderId;      // user id or temp id
    private String receiverId;    // optional
    private String content;
    private Instant createdAt;
    private boolean persisted;

    public String getRoomId() {
        return roomId;
    }

    public void setRoomId(String roomId) {
        this.roomId = roomId;
    }
}
