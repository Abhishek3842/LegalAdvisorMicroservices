package com.legaladvisor.chatservice.redis;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
@Component
public class RedisMessagePublisher {
    private final RedisTemplate<String, Object> redisTemplate;
    private final String channel = "chat:messages";


    public RedisMessagePublisher(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void publish(Object payload) {
        redisTemplate.convertAndSend(channel, payload);
        System.out.println("📤 Publishing to Redis: " + payload);

    }
}
