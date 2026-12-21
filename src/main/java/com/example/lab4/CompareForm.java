package com.example.lab4;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

public class CompareForm {

    @NotNull(message = "Выберите версию A")
    private Long versionA;

    @NotNull(message = "Выберите версию B")
    private Long versionB;

    @NotNull(message = "Выберите одно значение R")
    @Size(min = 1, max = 1, message = "Выберите ровно одно значение R")
    private List<Double> r = new ArrayList<>();

    public Long getVersionA() {
        return versionA;
    }

    public void setVersionA(Long versionA) {
        this.versionA = versionA;
    }

    public Long getVersionB() {
        return versionB;
    }

    public void setVersionB(Long versionB) {
        this.versionB = versionB;
    }

    public List<Double> getR() {
        return r;
    }

    public void setR(List<Double> r) {
        this.r = r;
    }
}