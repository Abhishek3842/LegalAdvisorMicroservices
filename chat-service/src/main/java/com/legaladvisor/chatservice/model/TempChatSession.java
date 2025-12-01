package com.legaladvisor.chatservice.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "temp_chat_sessions")
public class TempChatSession {
    @Id
    private String tempId;   // random UUID assigned to both sides
    private String clientId; // may be null before payment
    private String lawyerId; // may be null before payment
    private boolean paymentCompleted;
}
