package com.example.validation;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record PointBatch(
        @NotNull
        @Size(min = 1, max = MAX_SIZE, message = "В пакете должно быть от 1 до 500 точек")
        List<@NotNull @Valid PointRequest> points) {
    public static final int MAX_SIZE = 500;
}
