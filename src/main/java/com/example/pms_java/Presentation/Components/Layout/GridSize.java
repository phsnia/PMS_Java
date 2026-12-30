package com.example.pms_java.Presentation.Components.Layout;

import java.util.EnumMap;
import java.util.Map;

/**
 * @brief Width of an item in a `Grid`, which can change with the width of the grid.
 * Instances do not change; `from` returns a new one.
 */
public final class GridSize {
    static final int GROW = 0;
    static final int AUTO = -1;

    private final Map<Breakpoint, Integer> sizes;

    private GridSize(Map<Breakpoint, Integer> sizes) {
        this.sizes = sizes;
    }

    /**
     * @brief Spans a number of columns; more than the grid has means a full row.
     * @raise IllegalArgumentException when `span` is below 1
     */
    public static GridSize of(int span) {
        if (span < 1) {
            throw new IllegalArgumentException("span must be at least 1");
        }
        return new GridSize(new EnumMap<>(Map.of(Breakpoint.XS, span)));
    }

    /**
     * @brief Shares the free columns of the row equally with the other growing items.
     */
    public static GridSize grow() {
        return new GridSize(new EnumMap<>(Map.of(Breakpoint.XS, GROW)));
    }

    /**
     * @brief Keeps the natural width of the component.
     */
    public static GridSize auto() {
        return new GridSize(new EnumMap<>(Map.of(Breakpoint.XS, AUTO)));
    }

    /**
     * @brief Returns this size with another span from a grid width upwards.
     * @raise IllegalArgumentException when `span` is below 1
     * @raise NullPointerException when `breakpoint` is `null`
     */
    public GridSize from(Breakpoint breakpoint, int span) {
        return from(breakpoint, of(span));
    }

    /**
     * @brief Returns this size with another one from a grid width upwards, such as `GridSize.auto()`.
     * @raise NullPointerException when an argument is `null`
     */
    public GridSize from(Breakpoint breakpoint, GridSize size) {
        Map<Breakpoint, Integer> copy = new EnumMap<>(sizes);
        copy.put(breakpoint, size.at(breakpoint.minWidth()));
        return new GridSize(copy);
    }

    /**
     * Returns the span for a grid width, or `GROW` or `AUTO`.
     */
    int at(int width) {
        int size = GROW;
        for (Map.Entry<Breakpoint, Integer> entry : sizes.entrySet()) {
            if (width >= entry.getKey().minWidth() || entry.getKey() == Breakpoint.XS) {
                size = entry.getValue();
            }
        }
        return size;
    }
}
