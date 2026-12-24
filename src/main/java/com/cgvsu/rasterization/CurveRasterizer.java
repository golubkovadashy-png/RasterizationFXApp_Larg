package com.cgvsu.rasterization;

public class CurveRasterizer {
    private static final int STEPS = 200;

    public static void draw(
            PixelDrawer pd,
            LagrangeCurve curve,
            int width,
            int height,
            int color) {

        if (width <= 0 || height <= 0) {
            return;
        }

        LagrangeCurve.Point previous = curve.pointAt(0);

        for (int i = 0; i < curve.nodeCount() - 1; i++) {
            double start = curve.parameterAt(i);
            double end = curve.parameterAt(i + 1);

            for (int step = 1; step <= STEPS; step++) {
                double t = step == STEPS
                        ? end
                        : start + (end - start) * step / STEPS;

                LagrangeCurve.Point current = curve.pointAt(t);

                drawClippedLine(
                        pd, previous, current,
                        width, height, color);

                previous = current;
            }
        }
    }

    private static void drawClippedLine(
            PixelDrawer pd,
            LagrangeCurve.Point a,
            LagrangeCurve.Point b,
            int width,
            int height,
            int color) {

        double dx = b.x() - a.x();
        double dy = b.y() - a.y();

        if (!Double.isFinite(a.x())
                || !Double.isFinite(a.y())
                || !Double.isFinite(dx)
                || !Double.isFinite(dy)) {
            return;
        }

        double[] p = {-dx, dx, -dy, dy};

        double[] q = {
                a.x(),
                width - 1 - a.x(),
                a.y(),
                height - 1 - a.y()
        };

        double enter = 0;
        double leave = 1;

        for (int i = 0; i < 4; i++) {
            if (p[i] == 0) {
                if (q[i] < 0) {
                    return;
                }
            } else {
                double ratio = q[i] / p[i];

                if (p[i] < 0) {
                    enter = Math.max(enter, ratio);
                } else {
                    leave = Math.min(leave, ratio);
                }

                if (enter > leave) {
                    return;
                }
            }
        }

        int x1 = clamp(a.x() + enter * dx, width);
        int y1 = clamp(a.y() + enter * dy, height);
        int x2 = clamp(a.x() + leave * dx, width);
        int y2 = clamp(a.y() + leave * dy, height);

        Rasterization.drawLineBresenham(
                pd, x1, y1, x2, y2, color);
    }

    private static int clamp(double coordinate, int size) {
        return (int) Math.max(
                0,
                Math.min(size - 1, Math.round(coordinate)));
    }

    public static void main(String[] args) {
        LagrangeCurve curve = new LagrangeCurve(
                java.util.List.of(
                        new LagrangeCurve.Point(-1000, 50),
                        new LagrangeCurve.Point(1000, 50)));

        java.util.Set<String> pixels = new java.util.HashSet<>();

        PixelDrawer pd = (x, y, color) -> {
            if (x < 0 || x >= 100 || y < 0 || y >= 100) {
                throw new IllegalStateException(
                        "Пиксель за границами: " + x + ", " + y);
            }

            pixels.add(x + "," + y);
        };

        draw(pd, curve, 100, 100, 0xFF000000);

        System.out.println("Пикселей: " + pixels.size());
        System.out.println("Начало: " + pixels.contains("0,50"));
        System.out.println("Конец: " + pixels.contains("99,50"));
    }
}