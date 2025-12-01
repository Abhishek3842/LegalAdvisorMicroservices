package com.legaladvisor.chatservice.redis;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.legaladvisor.chatservice.model.ChatMessageDocument;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.data.redis.connection.Message;

import java.nio.charset.StandardCharsets;

@Component
public class RedisMessageSubscriber implements MessageListener {
    private final SimpMessagingTemplate template;
    private final ObjectMapper objectMapper;

    public RedisMessageSubscriber(SimpMessagingTemplate template, ObjectMapper objectMapper) {
        this.template = template;
        this.objectMapper = objectMapper;
    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        try {
            // ✅ Decode message body as UTF-8 string
            String body = new String(message.getBody(), StandardCharsets.UTF_8);
            System.out.println("📥 Received raw Redis message: " + body);

            // ✅ Convert JSON to ChatMessageDocument
            ChatMessageDocument msg = objectMapper.readValue(body, ChatMessageDocument.class);

            // ✅ Forward the message to WebSocket topic
            template.convertAndSend("/topic/room." + msg.getRoomId(), msg);

            System.out.println("💬 Broadcasted message to WebSocket: " + msg);
        } catch (Exception e) {
            System.err.println("❌ Error while processing Redis message:");
            e.printStackTrace();
        }
    }
}
