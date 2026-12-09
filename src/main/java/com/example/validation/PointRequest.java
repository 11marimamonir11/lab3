package com.example.validation;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;

public class PointRequest implements Serializable {
    @NotNull(message = "Введите X")
    @ValidX
    private Double x;

    @NotNull(message = "Выберите Y")
    @Min(value = -5, message = "Y должен быть от -5 до 3")
    @Max(value = 3, message = "Y должен быть от -5 до 3")
    private Integer y;

    @NotNull(message = "Выберите R")
    @ValidR
    private Double r;

    public PointRequest() {
    }

    public PointRequest(Double x, Integer y, Double r) {
        this.x = x;
        this.y = y;
        this.r = r;
    }

    public Double getX() {
        return x;
    }

    public void setX(Double x) {
        this.x = x;
    }

    public Integer getY() {
        return y;
    }

    public void setY(Integer y) {
        this.y = y;
    }

    public Double getR() {
        return r;
    }

    public void setR(Double r) {
        this.r = r;
    }
}
