package com.example.service;

public final class Geometry {
    private static final double EPS = 1e-9;

    private Geometry() {
    }

    public static boolean isHit(double x, double y, double r,
                                double offsetX, double offsetY, double angleDeg) {
        double[] base = toBase(x, y, offsetX, offsetY, angleDeg);
        return isHitBase(base[0], base[1], r);
    }

    public static double[] toBase(double x, double y, double offsetX, double offsetY, double angleDeg) {
        double a = Math.toRadians(angleDeg);
        double sx = x - offsetX;
        double sy = y - offsetY;
        return new double[] {sx * Math.cos(a) + sy * Math.sin(a), -sx * Math.sin(a) + sy * Math.cos(a)};
    }

    public static boolean isHitBase(double x, double y, double r) {
        boolean triangle = x <= EPS && x >= -r / 2 - EPS && y >= -EPS && y <= x + r / 2 + EPS;
        boolean circle = x >= -EPS && y >= -EPS && x * x + y * y <= r * r / 4 + EPS;
        boolean rectangle = x <= EPS && x >= -r / 2 - EPS && y <= EPS && y >= -r - EPS;
        return triangle || circle || rectangle;
    }
}
