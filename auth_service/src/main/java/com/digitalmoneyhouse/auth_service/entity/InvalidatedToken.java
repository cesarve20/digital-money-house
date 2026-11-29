package com.digitalmoneyhouse.auth_service.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "invalidated_tokens")
public class InvalidatedToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 512)
    private String token;

    @Column(nullable = false)
    private LocalDateTime invalidatedAt;

    public InvalidatedToken() {}

    public InvalidatedToken(String token, LocalDateTime invalidatedAt) {
        this.token = token;
        this.invalidatedAt = invalidatedAt;
    }

    public Long getId() { return id; }
    public String getToken() { return token; }
    public LocalDateTime getInvalidatedAt() { return invalidatedAt; }
}