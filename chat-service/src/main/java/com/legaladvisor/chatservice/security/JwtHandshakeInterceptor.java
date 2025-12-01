package com.legaladvisor.chatservice.security;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.List;
import java.util.Map;

import java.util.Map;

public class JwtHandshakeInterceptor implements HandshakeInterceptor {
    private static final String PUBLIC_KEY_PEM = """
            -----BEGIN PUBLIC KEY-----
            MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAyLkxxP3k4aN3zGUI4n6NvbuistNqXN9ggRCZ7pFc1RZ8Rf0wDrAPiTDpzkV7Ux5HKgeBEOBLY3o20jsQJQx/kuZJdvHh7mW7CrtyEs90zECiig3qqJ+n2d+ze/lyS8VbxYIwEAEunt2TsRKyly2mEc+fPGuGqCT3UP9iSj9+DyH9RcBNCfKlvThs0R5JKfNTwuMmEUeT7qSFKtXRd6d3gWEtutL2SSm+aqgbgDj5KeJciXJn9RVDfEKKJJoeOevvkwCiDSOYPZGtp8gYJIc2E9aCKT4jANK0cLkZp02ctBOCgL+xaDzUWm5qbL0HENeyoiOjc/Yn3HB2UnE9KNrVZQIDAQAB
            -----END PUBLIC KEY-----
            """;

    public JwtHandshakeInterceptor(JwtUtils jwtUtils) {
    }

    private PublicKey getPublicKey() throws Exception {
        String key = PUBLIC_KEY_PEM
                .replaceAll("\\n", "")
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "");
        byte[] decoded = Base64.getDecoder().decode(key);
        return KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(decoded));
    }

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) {
        try {
            // Try header first
            List<String> authHeaders = request.getHeaders().get("Authorization");
            String token = null;

            if (authHeaders != null && !authHeaders.isEmpty()) {
                token = authHeaders.get(0).replace("Bearer ", "");
            }

            // Fallback: query param (for browser clients)
            if (token == null || token.isBlank()) {
                URI uri = request.getURI();
                String query = uri.getQuery();
                if (query != null && query.contains("token=")) {
                    token = query.split("token=")[1].split("&")[0];
                    token = token.replace("Bearer%20", "").replace("Bearer+", "");
                }
            }

            if (token == null || token.isBlank()) {
                System.out.println("❌ No token found — rejecting connection");
                return false;
            }

            PublicKey publicKey = getPublicKey();

            // Validate RS256 token
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(publicKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            attributes.put("userId", claims.getSubject());
            System.out.println("✅ WebSocket verified for userId: " + claims.getSubject());
            return true;

        } catch (Exception e) {
            System.out.println("❌ JWT verification failed: " + e.getMessage());
            return false;
        }
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                               WebSocketHandler wsHandler, Exception exception) {}


}
