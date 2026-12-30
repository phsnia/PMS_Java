package com.example.pms_java.Presentation.Components.Dashboard;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DashboardDataTest {

    @Test
    void builderAddsKpisAndCharts() {
        DashboardData data = DashboardData.builder()
                .kpi("Active", "128", "+12 this week")
                .kpi("Overdue", "8")
                .lineChart("Trend", List.of("Jan", "Feb"), List.of(10.0, 20.0))
                .barChart("Status", List.of("A", "B"), List.of(5.0, 3.0))
                .build();

        assertThat(data.kpis()).containsExactly(
                Kpi.of("Active", "128", "+12 this week"),
                Kpi.of("Overdue", "8"));
        assertThat(data.charts()).hasSize(2);
        assertThat(data.charts().get(0).kind()).isEqualTo(ChartKind.LINE);
        assertThat(data.charts().get(1).kind()).isEqualTo(ChartKind.BAR);
        assertThat(data.isEmpty()).isFalse();
    }

    @Test
    void emptySnapshotHasNoCards() {
        DashboardData data = DashboardData.empty();

        assertThat(data.kpis()).isEmpty();
        assertThat(data.charts()).isEmpty();
        assertThat(data.isEmpty()).isTrue();
    }

    @Test
    void snapshotsAreDefensivelyCopiedAndUnmodifiable() {
        List<Kpi> kpis = new ArrayList<>(List.of(Kpi.of("Active", "1")));
        List<ChartData> charts = new ArrayList<>(
                List.of(ChartData.line("Trend", List.of("A"), List.of(1.0))));

        DashboardData data = DashboardData.of(kpis, charts);
        kpis.clear();
        charts.clear();

        assertThat(data.kpis()).containsExactly(Kpi.of("Active", "1"));
        assertThat(data.charts()).hasSize(1);
        assertThatThrownBy(() -> data.kpis().add(Kpi.of("New", "2")))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void chartSeriesMustMatchLabelCount() {
        assertThatThrownBy(() -> ChartData.line("Trend",
                List.of("Jan", "Feb"), List.of(1.0)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("label");
    }

    @Test
    void chartValuesMustBeFinite() {
        assertThatThrownBy(() -> ChartSeries.of("Trend",
                List.of(1.0, Double.NaN)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("finite");
    }

    @Test
    void chartAndKpiTextMustNotBeBlank() {
        assertThatThrownBy(() -> ChartData.line(" ", List.of(), List.of()))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Kpi.of(" ", "1"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Kpi.of("Active", " "))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void singleSeriesHelpersDefaultTheSeriesName() {
        ChartData chart = ChartData.bar("Status", List.of("A"), List.of(2.0));

        assertThat(chart.series()).hasSize(1);
        assertThat(chart.series().get(0).name()).isEqualTo("Values");
        assertThat(chart.labels()).containsExactly("A");
    }
}
