package com.example.service;

import java.io.Serializable;
import java.time.Instant;

public record HistoryRow(long id, double x, int y, double r, boolean hit,
                         Instant createdAt, long versionId, int versionNumber) implements Serializable {
}
