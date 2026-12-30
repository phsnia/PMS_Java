package com.example.pms_java.Presentation.Components.Layout;

import javax.swing.JComponent;

/**
 * @brief Places components in columns that line up across rows, modelled on the MUI `Grid`.
 * An item that does not fit in the current row starts the next one. Items are always as wide as their columns,
 * even beyond their maximum size. Setters return this component for chaining.
 * @param <T> Swing peer type exposed by `peer()`
 */
public interface Grid<T extends JComponent> {

    /**
     * @brief Adds a component that shares the free columns of its row.
     * @raise NullPointerException when `child` is `null`
     */
    Grid<T> add(JComponent child);

    /**
     * @brief Adds a component that spans a number of columns; more than the grid has means a full row.
     * @raise IllegalArgumentException when `span` is below 1
     * @raise NullPointerException when `child` is `null`
     */
    Grid<T> add(JComponent child, int span);

    /**
     * @brief Adds a component with a size that can change with the width of the grid.
     * @raise NullPointerException when an argument is `null`
     */
    Grid<T> add(JComponent child, GridSize size);

    /**
     * @brief Sets the number of columns, default 12.
     * @raise IllegalArgumentException when `columns` is below 1
     */
    Grid<T> columns(int columns);

    /**
     * @brief Returns the number of columns.
     */
    int columns();

    /**
     * @brief Sets the space between rows and between columns in pixels, default 0.
     * @raise IllegalArgumentException when `pixels` is negative
     */
    Grid<T> gap(int pixels);

    /**
     * @brief Sets the space between rows and the space between columns in pixels.
     * @raise IllegalArgumentException when a value is negative
     */
    Grid<T> gap(int rows, int columns);

    /**
     * @brief Returns the space between rows in pixels.
     */
    int rowGap();

    /**
     * @brief Returns the space between columns in pixels.
     */
    int columnGap();

    /**
     * @brief Sets the vertical position of items in their row, default `STRETCH`.
     * @raise NullPointerException when `align` is `null`
     */
    Grid<T> align(Align align);

    /**
     * @brief Returns the vertical position of items in their row.
     */
    Align align();

    /**
     * @brief Returns the Swing component to add to a layout. Remove items from it as from any panel.
     */
    T peer();
}
