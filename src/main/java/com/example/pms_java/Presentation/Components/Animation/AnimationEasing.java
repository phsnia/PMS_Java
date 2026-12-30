package com.example.pms_java.Presentation.Components.Animation;

/**
 * @brief Easing curves matching MUI's cubic-bezier presets.
 */
public enum AnimationEasing {
    LINEAR(0, 0, 1, 1),
    EASE_IN(0.4, 0, 1, 1),
    EASE_OUT(0, 0, 0.2, 1),
    EASE_IN_OUT(0.4, 0, 0.2, 1);

    private final double x1;
    private final double y1;
    private final double x2;
    private final double y2;

    AnimationEasing(double x1, double y1, double x2, double y2) {
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
    }

    /**
     * @brief Maps linear progress to eased progress.
     * @param t linear progress; values outside 0..1 are clamped
     * @return eased progress in 0..1
     * @raise IllegalArgumentException when `t` is NaN
     */
    public double apply(double t) {
        if (Double.isNaN(t)) {
            throw new IllegalArgumentException("progress cannot be NaN");
        }
        double x = Math.max(0, Math.min(1, t));
        if (this == LINEAR) {
            return x;
        }
        double s = solveForX(x);
        return bezier(s, y1, y2);
    }

    private double solveForX(double x) {
        double low = 0;
        double high = 1;
        double s = x;
        for (int i = 0; i < 24; i++) {
            double value = bezier(s, x1, x2);
            if (Math.abs(value - x) < 1e-6) {
                break;
            }
            if (value < x) {
                low = s;
            } else {
                high = s;
            }
            s = (low + high) / 2;
        }
        return s;
    }

    private static double bezier(double s, double p1, double p2) {
        double inv = 1 - s;
        return 3 * inv * inv * s * p1 + 3 * inv * s * s * p2 + s * s * s;
    }
}
