package com.example.service;

import java.time.Instant;

public record HistoryFilter(Long versionId, Boolean hit, Instant from, Instant to) {
    public static final HistoryFilter NONE = new HistoryFilter(null, null, null, null);
}
