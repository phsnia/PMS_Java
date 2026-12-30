package com.example.pms_java.Presentation.Components.Icon;

import java.awt.geom.Path2D;

/**
 * @brief Minimal SVG path-data parser for the 24x24 Material icon viewport.
 * Supports M/L/H/V/C/S/Q/T/A/Z in absolute and relative form, including implicit repeated
 * arguments.
 */
final class SvgPath {

    private SvgPath() {
    }

    static Path2D.Double parse(String data) {
        if (data == null || data.isBlank()) {
            return new Path2D.Double();
        }
        Scanner scanner = new Scanner(data);
        Path2D.Double path = new Path2D.Double();
        double cx = 0;
        double cy = 0;
        double startX = 0;
        double startY = 0;
        double lastCtrlX = 0;
        double lastCtrlY = 0;
        char lastOp = 0;
        char cmd = 0;

        while (true) {
            scanner.skipSeparators();
            if (scanner.done()) {
                break;
            }
            char next = scanner.peek();
            if (isCommand(next)) {
                cmd = scanner.read();
            } else if (cmd == 0) {
                throw new IllegalArgumentException("SVG path must start with a command");
            }
            if (cmd == 'Z' || cmd == 'z') {
                path.closePath();
                cx = startX;
                cy = startY;
                lastOp = 'Z';
                cmd = 0;
                continue;
            }
            if (!scanner.hasNumber()) {
                if (cmd == 0) {
                    continue;
                }
                if (isCommand(scanner.peek())) {
                    continue;
                }
                throw new IllegalArgumentException("Expected number in SVG path at " + scanner.index());
            }
            boolean rel = Character.isLowerCase(cmd);
            char op = Character.toUpperCase(cmd);
            switch (op) {
                case 'M' -> {
                    double x = scanner.number() + (rel ? cx : 0);
                    double y = scanner.number() + (rel ? cy : 0);
                    path.moveTo(x, y);
                    cx = x;
                    cy = y;
                    startX = x;
                    startY = y;
                    lastOp = 'M';
                    cmd = rel ? 'l' : 'L';
                }
                case 'L' -> {
                    double x = scanner.number() + (rel ? cx : 0);
                    double y = scanner.number() + (rel ? cy : 0);
                    path.lineTo(x, y);
                    cx = x;
                    cy = y;
                    lastOp = 'L';
                }
                case 'H' -> {
                    double x = scanner.number() + (rel ? cx : 0);
                    path.lineTo(x, cy);
                    cx = x;
                    lastOp = 'H';
                }
                case 'V' -> {
                    double y = scanner.number() + (rel ? cy : 0);
                    path.lineTo(cx, y);
                    cy = y;
                    lastOp = 'V';
                }
                case 'C' -> {
                    double x1 = scanner.number() + (rel ? cx : 0);
                    double y1 = scanner.number() + (rel ? cy : 0);
                    double x2 = scanner.number() + (rel ? cx : 0);
                    double y2 = scanner.number() + (rel ? cy : 0);
                    double x = scanner.number() + (rel ? cx : 0);
                    double y = scanner.number() + (rel ? cy : 0);
                    path.curveTo(x1, y1, x2, y2, x, y);
                    lastCtrlX = x2;
                    lastCtrlY = y2;
                    cx = x;
                    cy = y;
                    lastOp = 'C';
                }
                case 'S' -> {
                    double x1 = lastOp == 'C' || lastOp == 'S' ? 2 * cx - lastCtrlX : cx;
                    double y1 = lastOp == 'C' || lastOp == 'S' ? 2 * cy - lastCtrlY : cy;
                    double x2 = scanner.number() + (rel ? cx : 0);
                    double y2 = scanner.number() + (rel ? cy : 0);
                    double x = scanner.number() + (rel ? cx : 0);
                    double y = scanner.number() + (rel ? cy : 0);
                    path.curveTo(x1, y1, x2, y2, x, y);
                    lastCtrlX = x2;
                    lastCtrlY = y2;
                    cx = x;
                    cy = y;
                    lastOp = 'S';
                }
                case 'Q' -> {
                    double x1 = scanner.number() + (rel ? cx : 0);
                    double y1 = scanner.number() + (rel ? cy : 0);
                    double x = scanner.number() + (rel ? cx : 0);
                    double y = scanner.number() + (rel ? cy : 0);
                    path.quadTo(x1, y1, x, y);
                    lastCtrlX = x1;
                    lastCtrlY = y1;
                    cx = x;
                    cy = y;
                    lastOp = 'Q';
                }
                case 'T' -> {
                    double x1 = lastOp == 'Q' || lastOp == 'T' ? 2 * cx - lastCtrlX : cx;
                    double y1 = lastOp == 'Q' || lastOp == 'T' ? 2 * cy - lastCtrlY : cy;
                    double x = scanner.number() + (rel ? cx : 0);
                    double y = scanner.number() + (rel ? cy : 0);
                    path.quadTo(x1, y1, x, y);
                    lastCtrlX = x1;
                    lastCtrlY = y1;
                    cx = x;
                    cy = y;
                    lastOp = 'T';
                }
                case 'A' -> {
                    double rx = scanner.number();
                    double ry = scanner.number();
                    double rotation = scanner.number();
                    boolean largeArc = scanner.flag();
                    boolean sweep = scanner.flag();
                    double x = scanner.number() + (rel ? cx : 0);
                    double y = scanner.number() + (rel ? cy : 0);
                    appendArc(path, cx, cy, rx, ry, rotation, largeArc, sweep, x, y);
                    cx = x;
                    cy = y;
                    lastOp = 'A';
                }
                default -> throw new IllegalArgumentException("Unsupported SVG command: " + cmd);
            }
        }
        return path;
    }

    private static void appendArc(Path2D.Double path, double x1, double y1,
                                  double rx, double ry, double rotation,
                                  boolean largeArc, boolean sweep,
                                  double x2, double y2) {
        if (rx == 0 || ry == 0 || (x1 == x2 && y1 == y2)) {
            path.lineTo(x2, y2);
            return;
        }
        rx = Math.abs(rx);
        ry = Math.abs(ry);
        double phi = Math.toRadians(rotation);
        double cosPhi = Math.cos(phi);
        double sinPhi = Math.sin(phi);
        double dx = (x1 - x2) / 2;
        double dy = (y1 - y2) / 2;
        double x1p = cosPhi * dx + sinPhi * dy;
        double y1p = -sinPhi * dx + cosPhi * dy;

        double scale = x1p * x1p / (rx * rx) + y1p * y1p / (ry * ry);
        if (scale > 1) {
            double factor = Math.sqrt(scale);
            rx *= factor;
            ry *= factor;
        }
        double rx2 = rx * rx;
        double ry2 = ry * ry;
        double num = rx2 * ry2 - rx2 * y1p * y1p - ry2 * x1p * x1p;
        double den = rx2 * y1p * y1p + ry2 * x1p * x1p;
        double coef = den == 0 ? 0 : Math.sqrt(Math.max(0, num / den)) * (largeArc == sweep ? -1 : 1);
        double cxp = coef * (rx * y1p / ry);
        double cyp = coef * (-ry * x1p / rx);
        double cx = cosPhi * cxp - sinPhi * cyp + (x1 + x2) / 2;
        double cy = sinPhi * cxp + cosPhi * cyp + (y1 + y2) / 2;

        double ux = (x1p - cxp) / rx;
        double uy = (y1p - cyp) / ry;
        double vx = (-x1p - cxp) / rx;
        double vy = (-y1p - cyp) / ry;
        double theta1 = Math.atan2(uy, ux);
        double delta = Math.atan2(ux * vy - uy * vx, ux * vx + uy * vy);
        if (!sweep && delta > 0) {
            delta -= 2 * Math.PI;
        } else if (sweep && delta < 0) {
            delta += 2 * Math.PI;
        }
        int segments = Math.max(1, (int) Math.ceil(Math.abs(delta) / (Math.PI / 16)));
        for (int i = 1; i <= segments; i++) {
            double t = theta1 + delta * i / segments;
            double px = cosPhi * rx * Math.cos(t) - sinPhi * ry * Math.sin(t) + cx;
            double py = sinPhi * rx * Math.cos(t) + cosPhi * ry * Math.sin(t) + cy;
            path.lineTo(px, py);
        }
    }

    private static boolean isCommand(char c) {
        return "MmLlHhVvCcSsQqTtAaZz".indexOf(c) >= 0;
    }

    private static final class Scanner {
        private final String source;
        private int index;

        private Scanner(String source) {
            this.source = source;
        }

        private int index() {
            return index;
        }

        private boolean done() {
            return index >= source.length();
        }

        private char peek() {
            return source.charAt(index);
        }

        private char read() {
            return source.charAt(index++);
        }

        private void skipSeparators() {
            while (!done()) {
                char c = source.charAt(index);
                if (Character.isWhitespace(c) || c == ',') {
                    index++;
                } else {
                    break;
                }
            }
        }

        private boolean hasNumber() {
            skipSeparators();
            if (done()) {
                return false;
            }
            char c = source.charAt(index);
            return Character.isDigit(c) || c == '+' || c == '-' || c == '.';
        }

        private double number() {
            skipSeparators();
            int start = index;
            if (!done() && (source.charAt(index) == '+' || source.charAt(index) == '-')) {
                index++;
            }
            while (!done() && Character.isDigit(source.charAt(index))) {
                index++;
            }
            if (!done() && source.charAt(index) == '.') {
                index++;
                while (!done() && Character.isDigit(source.charAt(index))) {
                    index++;
                }
            }
            if (!done() && (source.charAt(index) == 'e' || source.charAt(index) == 'E')) {
                int mark = index++;
                if (!done() && (source.charAt(index) == '+' || source.charAt(index) == '-')) {
                    index++;
                }
                if (!done() && Character.isDigit(source.charAt(index))) {
                    while (!done() && Character.isDigit(source.charAt(index))) {
                        index++;
                    }
                } else {
                    index = mark;
                }
            }
            if (index == start) {
                throw new IllegalArgumentException("Expected number in SVG path at " + start);
            }
            return Double.parseDouble(source.substring(start, index));
        }

        private boolean flag() {
            skipSeparators();
            if (done()) {
                throw new IllegalArgumentException("Expected arc flag in SVG path");
            }
            char c = read();
            if (c != '0' && c != '1') {
                throw new IllegalArgumentException("Arc flag must be 0 or 1 at " + (index - 1));
            }
            return c == '1';
        }
    }
}
