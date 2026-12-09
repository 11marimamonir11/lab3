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

import java.io.Serializable;
import java.time.Instant;

@Entity
@Table(name = "area_version")
public class AreaVersion implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, updatable = false)
    private int number;

    @Column(name = "offset_x", nullable = false, updatable = false)
    private double offsetX;

    @Column(name = "offset_y", nullable = false, updatable = false)
    private double offsetY;

    @Column(name = "angle_deg", nullable = false, updatable = false)
    private double angleDeg;

    @Column(name = "published_at", nullable = false, updatable = false)
    private Instant publishedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "published_by", updatable = false)
    private AppUser publishedBy;

    protected AreaVersion() {
    }

    public AreaVersion(int number, AreaDraft draft, AppUser publishedBy) {
        this.number = number;
        this.offsetX = draft.getOffsetX();
        this.offsetY = draft.getOffsetY();
        this.angleDeg = draft.getAngleDeg();
        this.publishedAt = Instant.now();
        this.publishedBy = publishedBy;
    }

    public Long getId() {
        return id;
    }

    public int getNumber() {
        return number;
    }

    public double getOffsetX() {
        return offsetX;
    }

    public double getOffsetY() {
        return offsetY;
    }

    public double getAngleDeg() {
        return angleDeg;
    }

    public Instant getPublishedAt() {
        return publishedAt;
    }

    public AppUser getPublishedBy() {
        return publishedBy;
    }
}
