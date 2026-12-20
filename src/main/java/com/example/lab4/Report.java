package com.example.lab4;

import java.time.LocalDateTime;

public record Report(long id, AreaVersionInfo versionA, AreaVersionInfo versionB, double r,
                     LocalDateTime createdAt, int totalPoints, int bothHit, int bothMiss,
                     int becameHit, int becameMiss) {
}