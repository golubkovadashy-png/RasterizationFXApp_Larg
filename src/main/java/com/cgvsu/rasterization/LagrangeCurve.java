package com.cgvsu.rasterization;

import java.util.ArrayList;
import java.util.List;

public class LagrangeCurve {
    public record Point(double x, double y) {}

    private final double[] parameters;
    private final LagrangePolynomial xPolynomial;
    private final LagrangePolynomial yPolynomial;

    public LagrangeCurve(List<Point> source) {
        List<Point> points = new ArrayList<>();

        for (Point point : source) {
            if (!Double.isFinite(point.x())
                    || !Double.isFinite(point.y())) {
                throw new IllegalArgumentException(
                        "Координаты должны быть конечными");
            }

            // Соседние одинаковые точки объединяем.
            if (points.isEmpty()
                    || !points.get(points.size() - 1).equals(point)) {
                points.add(point);
            }
        }

        if (points.isEmpty()) {
            throw new IllegalArgumentException(
                    "Нужна хотя бы одна точка");
        }

        int count = points.size();
        parameters = new double[count];

        double[] x = new double[count];
        double[] y = new double[count];

        for (int i = 0; i < count; i++) {
            x[i] = points.get(i).x();
            y[i] = points.get(i).y();

            if (i > 0) {
                double distance = Math.hypot(
                        x[i] - x[i - 1],
                        y[i] - y[i - 1]);

                parameters[i] = parameters[i - 1] + distance;
            }
        }

        double totalLength = parameters[count - 1];

        if (totalLength > 0) {
            for (int i = 0; i < count; i++) {
                parameters[i] /= totalLength;
            }
        }

        xPolynomial = new LagrangePolynomial(parameters, x);
        yPolynomial = new LagrangePolynomial(parameters, y);
    }

    public Point pointAt(double t) {
        return new Point(
                xPolynomial.valueAt(t),
                yPolynomial.valueAt(t));
    }

    public int nodeCount() {
        return parameters.length;
    }

    public double parameterAt(int index) {
        return parameters[index];
    }
}