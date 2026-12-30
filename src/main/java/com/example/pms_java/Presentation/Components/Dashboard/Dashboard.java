package com.example.pms_java.Presentation.Components.Dashboard;

import javax.swing.JComponent;

/**
 * @brief Values-only dashboard of KPI tiles and small charts.
 * The screen owns querying, aggregation, formatting, and refresh scheduling; the component
 * renders an immutable `DashboardData` snapshot.
 * @param <P> Swing peer type exposed by `peer()`
 */
public interface Dashboard<P extends JComponent> {

    /**
     * @brief Sets the heading shown above the cards, default `Dashboard`.
     * @raise IllegalArgumentException when the title is blank
     */
    Dashboard<P> setTitle(String title);

    /**
     * @brief Replaces every card with the supplied immutable snapshot.
     */
    Dashboard<P> setData(DashboardData data);

    /**
     * @brief Registers the Refresh action.
     * The handler runs on the EDT and is expected to load data off the EDT, then call
     * `setData(DashboardData)`. Pass `null` to remove the button.
     */
    Dashboard<P> setRefreshHandler(Runnable handler);

    /**
     * @brief Runs the registered refresh handler, or does nothing when none is set.
     */
    Dashboard<P> refresh();

    /**
     * @brief Returns the Swing component to add to a layout.
     */
    P peer();
}
