package com.example.lab4;

import com.example.service.Geometry;

import java.util.List;
import java.util.stream.IntStream;

public final class VariantArea {
    public static final List<Double> X_VALUES = IntStream.rangeClosed(0, 20)
            .mapToObj(i -> Math.round((-5 + i * 0.4) * 10) / 10.0)
            .toList();
    public static final List<Double> Y_VALUES = List.of(-2.0, -1.5, -1.0, -0.5, 0.0, 0.5, 1.0, 1.5, 2.0);
    public static final List<Double> R_VALUES = List.of(1.0, 1.5, 2.0, 2.5, 3.0);

    private static final double EPS = 1e-9;
    private static final double SCALE = 30;
    private static final double ORIGIN = 200;

    private VariantArea() {
    }

    public static boolean isHit(double x, double y, double r, AreaVersionInfo version) {
        double[] base = Geometry.toBase(x, y, version.offsetX(), version.offsetY(), version.angleDeg());
        return isHitBase(base[0], base[1], r);
    }

    static boolean isHitBase(double x, double y, double r) {
        boolean triangle = x <= EPS && x >= -r / 2 - EPS && y >= -EPS && y <= x + r / 2 + EPS;
        boolean circle = x >= -EPS && y >= -EPS && x * x + y * y <= r * r / 4 + EPS;
        boolean rectangle = x <= EPS && x >= -r / 2 - EPS && y <= EPS && y >= -r - EPS;
        return triangle || circle || rectangle;
    }

    public static String outline(double r) {
        double half = r / 2 * SCALE;
        double full = r * SCALE;
        return "M " + -half + " " + full + " L " + -half + " 0 L 0 " + -half
                + " A " + half + " " + half + " 0 0 1 " + half + " 0 L 0 0 L 0 " + full + " Z";
    }

    public static String transform(AreaVersionInfo version) {
        return "translate(" + svgX(version.offsetX()) + " " + svgY(version.offsetY()) + ") rotate("
                + -version.angleDeg() + ")";
    }

    public static double svgX(double x) {
        return ORIGIN + x * SCALE;
    }

    public static double svgY(double y) {
        return ORIGIN - y * SCALE;
    }
}