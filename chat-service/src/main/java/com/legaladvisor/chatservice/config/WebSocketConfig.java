package com.legaladvisor.chatservice.config;


import com.legaladvisor.chatservice.security.JwtHandshakeInterceptor;
import com.legaladvisor.chatservice.security.JwtUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
    private final JwtUtils jwtUtils;

    public WebSocketConfig(JwtUtils jwtUtils) {
        this.jwtUtils = jwtUtils;
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // ✅ Correct endpoint — SockJS fallback for browser clients
        registry.addEndpoint("/ws")
//                .addInterceptors(new JwtHandshakeInterceptor())
                .setAllowedOriginPatterns("*")
                .withSockJS();
        registry.addEndpoint("/ws/websocket")
                .addInterceptors(new JwtHandshakeInterceptor(jwtUtils))
                .setAllowedOriginPatterns("*");
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // ✅ Prefix for client subscriptions
        registry.enableSimpleBroker("/topic");
        // ✅ Prefix for client messages to controller
        registry.setApplicationDestinationPrefixes("/app");
    }


}
