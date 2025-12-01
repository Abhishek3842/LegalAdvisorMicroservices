package com.legaladvisor.authservice.Security;

import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.stereotype.Component;

import java.io.StringReader;
import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
@Component
public class JwtUtil {
    private final RSAPrivateKey privateKey;

    public JwtUtil() throws Exception {
        String pem = System.getenv().getOrDefault("JWT_PRIVATE_KEY_PEM", "");
        if (pem.isBlank()) {
            // dev fallback: generate ephemeral keypair (not for prod). Simpler: throw error to force env var.
            throw new IllegalStateException("JWT_PRIVATE_KEY_PEM env var not set");
        }
        // parse PEM
        String privPem = pem
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replace("\n", "")
                .replace("\\n", "")
                .replaceAll("\\s+", "");

        System.out.println("Decoded Base64 Key String: " + privPem);
        byte[] keyBytes = Base64.getDecoder().decode(privPem);
        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
        KeyFactory kf = KeyFactory.getInstance("RSA");
        privateKey = (RSAPrivateKey) kf.generatePrivate(spec);
    }

    public String createAccessToken(String subject, String role) throws JOSEException {
        JWSSigner signer = new RSASSASigner(privateKey);
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .subject(subject)
                .claim("role", role)
                .issueTime(Date.from(Instant.now()))
                .expirationTime(Date.from(Instant.now().plusSeconds(60 * 15))) // 15 minutes
                .build();

        SignedJWT signedJWT = new SignedJWT(new JWSHeader(JWSAlgorithm.RS256), claims);
        signedJWT.sign(signer);
        return signedJWT.serialize();
    }
}