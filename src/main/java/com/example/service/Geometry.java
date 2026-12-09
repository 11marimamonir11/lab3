package com.example.service;

public final class Geometry {
    private static final double EPS = 1e-9;

    private Geometry() {
    }

    public static boolean isHit(double x, double y, double r,
                                double offsetX, double offsetY, double angleDeg) {
        double a = Math.toRadians(angleDeg);
        double sx = x - offsetX;
        double sy = y - offsetY;
        double baseX = sx * Math.cos(a) + sy * Math.sin(a);
        double baseY = -sx * Math.sin(a) + sy * Math.cos(a);
        return isHitBase(baseX, baseY, r);
    }

    static boolean isHitBase(double x, double y, double r) {
        boolean circle = x <= EPS && y >= -EPS && x * x + y * y <= r * r + EPS;
        boolean rectangle = x >= -EPS && x <= r + EPS && y >= -EPS && y <= r / 2 + EPS;
        boolean triangle = x >= -EPS && x <= r + EPS && y <= EPS && y >= x / 2 - r / 2 - EPS;
        return circle || rectangle || triangle;
    }
}
