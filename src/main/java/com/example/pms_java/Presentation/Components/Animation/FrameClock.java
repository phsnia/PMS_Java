package com.example.pms_java.Presentation.Components.Animation;

import java.awt.DisplayMode;
import java.awt.EventQueue;
import java.awt.GraphicsConfiguration;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Semaphore;

/**
 * @brief Runs every active animation once per display frame, on the EDT.
 * Used by the components of this library; screens use `Transition` instead.
 *
 * `javax.swing.Timer` follows the coarse Windows clock (15.6 ms steps), so a 16 ms timer really
 * fires every 31 ms. One shared thread that sleeps until the next frame is precise, and lets
 * animations that run together share one repaint. The thread ends when nothing is animating.
 */
public final class FrameClock {
    private static final int DEFAULT_RATE = 60;
    private static final Set<Runnable> FRAMES = new LinkedHashSet<>();
    private static long periodNanos = 1_000_000_000L / DEFAULT_RATE;
    private static Thread thread;

    private FrameClock() {
    }

    /**
     * @brief Calls `frame` once per display frame until it is stopped; starting it twice has no effect.
     * @param frame callback, run on the EDT
     * @param screen where the animation is shown; `null` uses 60 frames per second
     */
    public static synchronized void start(Runnable frame, GraphicsConfiguration screen) {
        int rate = screen == null ? DisplayMode.REFRESH_RATE_UNKNOWN
                : screen.getDevice().getDisplayMode().getRefreshRate();
        periodNanos = 1_000_000_000L / (rate == DisplayMode.REFRESH_RATE_UNKNOWN ? DEFAULT_RATE : rate);
        FRAMES.add(frame);
        if (thread == null) {
            thread = new Thread(FrameClock::run, "swing-animation");
            thread.setDaemon(true);
            thread.start();
        }
    }

    /**
     * @brief Stops calling `frame`; does nothing when it is not running.
     */
    public static synchronized void stop(Runnable frame) {
        FRAMES.remove(frame);
    }

    static synchronized boolean isRunning(Runnable frame) {
        return FRAMES.contains(frame);
    }

    private static synchronized List<Runnable> frames() {
        return List.copyOf(FRAMES);
    }

    /**
     * Returns the frame period, or `0` after retiring the thread because nothing is animating.
     */
    private static synchronized long periodOrRetire() {
        if (FRAMES.isEmpty()) {
            thread = null;
            return 0;
        }
        return periodNanos;
    }

    private static void run() {
        Semaphore painted = new Semaphore(0);
        long next = System.nanoTime();
        try {
            for (long period = periodOrRetire(); period > 0; period = periodOrRetire()) {
                EventQueue.invokeLater(() -> {
                    try {
                        frames().forEach(Runnable::run);
                    } finally {
                        // Queued behind the repaint of this frame, so a slow EDT is never flooded.
                        EventQueue.invokeLater(painted::release);
                    }
                });
                painted.acquire();
                long now = System.nanoTime();
                next = Math.max(next + period, now);
                Thread.sleep((next - now) / 1_000_000, (int) ((next - now) % 1_000_000));
            }
        } catch (InterruptedException ex) {
            synchronized (FrameClock.class) {
                FRAMES.clear();
                thread = null;
            }
        }
    }
}
