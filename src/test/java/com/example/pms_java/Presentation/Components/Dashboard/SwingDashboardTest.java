package com.example.pms_java.Presentation.Components.Dashboard;

import com.example.pms_java.Presentation.Components.Core.Theme;
import org.junit.jupiter.api.Test;

import javax.swing.JComponent;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static javax.swing.SwingUtilities.invokeAndWait;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SwingDashboardTest {

    @Test
    void setDataBuildsKpiTilesAndChartCards() {
        onEdt(() -> {
            SwingDashboard dashboard = new SwingDashboard();
            dashboard.setTitle("Library overview");
            dashboard.setData(sampleData());

            assertThat(dashboard.titleLabel().getText()).isEqualTo("Library overview");
            assertThat(dashboard.kpiTiles()).hasSize(2);
            assertThat(dashboard.kpiTiles().get(0).labelText()).isEqualTo("Active");
            assertThat(dashboard.kpiTiles().get(0).valueText()).isEqualTo("128");
            assertThat(dashboard.kpiTiles().get(0).captionText()).isEqualTo("+12 this week");
            assertThat(dashboard.kpiTiles().get(1).captionText()).isEmpty();

            assertThat(dashboard.chartCards()).hasSize(2);
            assertThat(dashboard.chartCards().get(0).titleText()).isEqualTo("Trend");
            assertThat(dashboard.chartCards().get(0).canvas().data().kind())
                    .isEqualTo(ChartKind.LINE);
            assertThat(dashboard.chartCards().get(1).canvas().data().kind())
                    .isEqualTo(ChartKind.BAR);
            assertThat(dashboard.emptyLabel().isVisible()).isFalse();
        });
    }

    @Test
    void emptyDataShowsTheEmptyStateAndClearsCards() {
        onEdt(() -> {
            SwingDashboard dashboard = new SwingDashboard();
            assertThat(dashboard.emptyLabel().isVisible()).isTrue();

            dashboard.setData(sampleData());
            assertThat(dashboard.emptyLabel().isVisible()).isFalse();

            dashboard.setData(DashboardData.empty());
            assertThat(dashboard.kpiTiles()).isEmpty();
            assertThat(dashboard.chartCards()).isEmpty();
            assertThat(dashboard.emptyLabel().isVisible()).isTrue();
        });
    }

    @Test
    void refreshRunsOnlyWhenAHandlerIsRegistered() {
        onEdt(() -> {
            SwingDashboard dashboard = new SwingDashboard();
            AtomicInteger calls = new AtomicInteger();

            assertThat(dashboard.refreshButton().isVisible()).isFalse();
            dashboard.refresh();
            assertThat(calls.get()).isZero();

            dashboard.setRefreshHandler(calls::incrementAndGet);
            assertThat(dashboard.refreshButton().isVisible()).isTrue();
            dashboard.refresh();
            dashboard.refresh();
            assertThat(calls.get()).isEqualTo(2);

            dashboard.setRefreshHandler(null);
            assertThat(dashboard.refreshButton().isVisible()).isFalse();
            dashboard.refresh();
            assertThat(calls.get()).isEqualTo(2);
        });
    }

    @Test
    void blankTitleAndNullDataAreRejected() {
        onEdt(() -> {
            SwingDashboard dashboard = new SwingDashboard();

            assertThatThrownBy(() -> dashboard.setTitle(" "))
                    .isInstanceOf(IllegalArgumentException.class);
            assertThatThrownBy(() -> dashboard.setData(null))
                    .isInstanceOf(NullPointerException.class);
        });
    }

    @Test
    void lineBarSinglePointEmptyAndMultiSeriesChartsPaint() {
        onEdt(() -> {
            ChartData line = ChartData.line("Trend",
                    List.of("Jan", "Feb", "Mar"), List.of(10.0, 20.0, 15.0));
            ChartData bar = ChartData.bar("Status",
                    List.of("A", "B"), List.of(5.0, 3.0));
            ChartData single = ChartData.line("Single",
                    List.of("Only"), List.of(7.0));
            ChartData empty = ChartData.line("Empty", List.of(), List.of());
            ChartData multi = ChartData.line("Multi", List.of("A", "B"),
                    ChartSeries.of("One", List.of(1.0, 2.0)),
                    ChartSeries.of("Two", List.of(2.0, 1.0)));

            assertThat(nonBackgroundPixels(paint(new ChartCanvas(line)))).isGreaterThan(100);
            assertThat(nonBackgroundPixels(paint(new ChartCanvas(bar)))).isGreaterThan(100);
            assertThat(nonBackgroundPixels(paint(new ChartCanvas(single)))).isGreaterThan(100);
            assertThat(nonBackgroundPixels(paint(new ChartCanvas(empty)))).isGreaterThan(0);
            assertThat(nonBackgroundPixels(paint(new ChartCanvas(multi)))).isGreaterThan(100);
        });
    }

    @Test
    void chartCanvasExposesAnAccessibleSummary() {
        onEdt(() -> {
            ChartCanvas canvas = new ChartCanvas(ChartData.bar("Status",
                    List.of("A", "B"), List.of(1.0, 2.0)));

            assertThat(canvas.getAccessibleContext().getAccessibleName())
                    .isEqualTo("Status");
            assertThat(canvas.getAccessibleContext().getAccessibleDescription())
                    .contains("Bar chart")
                    .contains("2 data point");
        });
    }

    private static DashboardData sampleData() {
        return DashboardData.builder()
                .kpi("Active", "128", "+12 this week")
                .kpi("Overdue", "8")
                .lineChart("Trend", List.of("Jan", "Feb", "Mar"),
                        List.of(10.0, 20.0, 15.0))
                .barChart("Status", List.of("A", "B"), List.of(5.0, 3.0))
                .build();
    }

    private static BufferedImage paint(JComponent component) {
        component.setSize(360, 200);
        BufferedImage image = new BufferedImage(360, 200, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        try {
            component.paint(graphics);
        } finally {
            graphics.dispose();
        }
        return image;
    }

    private static int nonBackgroundPixels(BufferedImage image) {
        int surface = Theme.surface().getRGB() & 0xFFFFFF;
        int count = 0;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if ((image.getRGB(x, y) & 0xFFFFFF) != surface) {
                    count++;
                }
            }
        }
        return count;
    }

    private static void onEdt(Runnable action) {
        try {
            invokeAndWait(action);
        } catch (InvocationTargetException ex) {
            Throwable cause = ex.getCause();
            if (cause instanceof RuntimeException runtime) {
                throw runtime;
            }
            if (cause instanceof Error error) {
                throw error;
            }
            throw new RuntimeException(cause);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(ex);
        }
    }
}
