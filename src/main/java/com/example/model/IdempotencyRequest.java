package com.example.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;

@Entity
@Table(name = "idempotency_request",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "idem_key"}))
public class IdempotencyRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private AppUser user;

    @Column(name = "idem_key", nullable = false, length = 100)
    private String key;

    @Column(name = "request_hash", nullable = false, length = 64)
    private String requestHash;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected IdempotencyRequest() {
    }

    public IdempotencyRequest(AppUser user, String key, String requestHash) {
        this.user = user;
        this.key = key;
        this.requestHash = requestHash;
        this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getRequestHash() {
        return requestHash;
    }
}
