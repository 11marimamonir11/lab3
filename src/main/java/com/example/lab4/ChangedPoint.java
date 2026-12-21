package com.example.lab4;

public record ChangedPoint(double x, double y, boolean hitA, boolean hitB) {
    public double svgX() {
        return VariantArea.svgX(x);
    }

    public double svgY() {
        return VariantArea.svgY(y);
    }
}
