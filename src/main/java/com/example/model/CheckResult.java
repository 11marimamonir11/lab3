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

import java.time.Instant;

@Entity
@Table(name = "check_result")
public class CheckResult {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private AppUser user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "area_version_id")
    private AreaVersion areaVersion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_id")
    private IdempotencyRequest request;

    @Column(nullable = false)
    private double x;

    @Column(nullable = false)
    private int y;

    @Column(nullable = false)
    private double r;

    @Column(nullable = false)
    private boolean hit;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected CheckResult() {
    }

    public CheckResult(AppUser user, AreaVersion areaVersion, IdempotencyRequest request,
                       double x, int y, double r, boolean hit) {
        this.user = user;
        this.areaVersion = areaVersion;
        this.request = request;
        this.x = x;
        this.y = y;
        this.r = r;
        this.hit = hit;
        this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public double getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public double getR() {
        return r;
    }

    public boolean isHit() {
        return hit;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public AreaVersion getAreaVersion() {
        return areaVersion;
    }
}
