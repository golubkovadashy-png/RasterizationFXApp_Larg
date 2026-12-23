package com.cgvsu.rasterization;

public class LagrangePolynomial {
    private final double[] nodes;
    private final double[] values;

    public LagrangePolynomial(double[] nodes, double[] values) {
        if (nodes.length == 0 || nodes.length != values.length) {
            throw new IllegalArgumentException(
                    "Нужны непустые массивы одинаковой длины");
        }

        for (int i = 0; i < nodes.length; i++) {
            if (!Double.isFinite(nodes[i])
                    || !Double.isFinite(values[i])) {
                throw new IllegalArgumentException(
                        "Значения должны быть конечными");
            }

            for (int j = 0; j < i; j++) {
                if (nodes[i] == nodes[j]) {
                    throw new IllegalArgumentException(
                            "Узлы должны различаться");
                }
            }
        }

        this.nodes = nodes.clone();
        this.values = values.clone();
    }

    public double valueAt(double t) {
        double result = 0;

        for (int i = 0; i < nodes.length; i++) {
            double basis = 1;

            for (int j = 0; j < nodes.length; j++) {
                if (i != j) {
                    basis *= (t - nodes[j])
                            / (nodes[i] - nodes[j]);
                }
            }

            result += values[i] * basis;
        }

        return result;
    }

    public static void main(String[] args) {
        LagrangePolynomial line = new LagrangePolynomial(
                new double[]{0, 1},
                new double[]{2, 6});

        LagrangePolynomial square = new LagrangePolynomial(
                new double[]{0, 1, 2},
                new double[]{0, 1, 4});

        System.out.println(line.valueAt(0.5));
        System.out.println(square.valueAt(1.5));
    }
}