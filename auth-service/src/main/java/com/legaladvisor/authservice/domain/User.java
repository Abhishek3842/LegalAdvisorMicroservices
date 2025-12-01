package com.legaladvisor.authservice.domain;



import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "users")
public class User {
    @Id
    @Column(nullable = false, updatable = false)
    private UUID id = UUID.randomUUID();

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private String role; // ROLE_CLIENT or ROLE_LAWYER
    @Column(name = "full_Name", nullable = false)
    private String fullName;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    // Constructors, getters, setters
    public User() {}

    public UUID getId() { return id; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public Instant getCreatedAt() { return createdAt; }
    public String getFullName() { return fullName; }   // 👈 Getter
    public void setFullName(String fullName) { this.fullName = fullName; }
}
