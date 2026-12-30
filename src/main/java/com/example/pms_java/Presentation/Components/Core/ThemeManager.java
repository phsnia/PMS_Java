package com.example.pms_java.Presentation.Components.Core;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import javax.swing.SwingUtilities;

/**
 * @brief Holds the active theme and coordinates runtime application.
 */
public final class ThemeManager {
    private static volatile ThemePalette current = AntTheme.PALETTE;
    private static final List<Runnable> listeners = new CopyOnWriteArrayList<>();

    private ThemeManager() {
    }

    /**
     * @brief Returns the active palette.
     */
    public static ThemePalette current() {
        return current;
    }

    /**
     * @brief Returns every built-in palette in display order.
     */
    public static List<ThemePalette> list() {
        return ThemeRegistry.all();
    }

    /**
     * @brief Activates a theme and repaints every open window; does nothing when it is already active.
     * Safe to call from any thread; blocks until the EDT has applied the theme.
     * @param id palette id, for example `ant`
     * @return the active palette
     * @raise IllegalArgumentException when no theme has this id
     */
    public static ThemePalette setTheme(String id) {
        ThemePalette next = ThemeRegistry.require(id);
        if (next.equals(current)) {
            return current;
        }
        current = next;
        runOnEdt(() -> {
            Theme.install();
            Theme.refreshAll();
            notifyListeners();
        });
        return current;
    }

    /**
     * @brief Restores the default theme and repaints every open window.
     */
    public static void reset() {
        current = AntTheme.PALETTE;
        runOnEdt(() -> {
            Theme.install();
            Theme.refreshAll();
            notifyListeners();
        });
    }

    /**
     * @brief Registers a listener invoked on the EDT after the active theme changes.
     */
    public static void addListener(Runnable listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    /**
     * @brief Removes a previously registered theme change listener.
     */
    public static void removeListener(Runnable listener) {
        listeners.remove(listener);
    }

    private static void notifyListeners() {
        for (Runnable listener : listeners) {
            listener.run();
        }
    }

    private static void runOnEdt(Runnable action) {
        if (SwingUtilities.isEventDispatchThread()) {
            action.run();
            return;
        }
        try {
            SwingUtilities.invokeAndWait(action);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while applying theme", ex);
        } catch (java.lang.reflect.InvocationTargetException ex) {
            Throwable cause = ex.getCause();
            if (cause instanceof RuntimeException runtime) {
                throw runtime;
            }
            throw new IllegalStateException("Failed to apply theme", cause);
        }
    }
}
