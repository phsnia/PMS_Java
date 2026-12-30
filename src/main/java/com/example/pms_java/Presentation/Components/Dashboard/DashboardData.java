package com.example.pms_java.Presentation.Components.Dashboard;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @brief Immutable dashboard snapshot: KPI tiles followed by chart cards.
 * Build it after loading data, then hand it to `Dashboard.setData(DashboardData)` on the EDT.
 * Values are already aggregated and formatted by the screen.
 */
public final class DashboardData {
    private final List<Kpi> kpis;
    private final List<ChartData> charts;

    private DashboardData(List<Kpi> kpis, List<ChartData> charts) {
        this.kpis = List.copyOf(kpis);
        this.charts = List.copyOf(charts);
    }

    /**
     * @brief Returns a snapshot without cards.
     */
    public static DashboardData empty() {
        return new DashboardData(List.of(), List.of());
    }

    /**
     * @brief Creates a snapshot from existing lists, which are copied.
     */
    public static DashboardData of(List<Kpi> kpis, List<ChartData> charts) {
        Objects.requireNonNull(kpis, "kpis");
        Objects.requireNonNull(charts, "charts");
        return new DashboardData(kpis, charts);
    }

    /**
     * @brief Starts building a snapshot card by card.
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * @brief Returns the KPI tiles in display order.
     */
    public List<Kpi> kpis() {
        return kpis;
    }

    /**
     * @brief Returns the chart cards in display order.
     */
    public List<ChartData> charts() {
        return charts;
    }

    /**
     * @brief Returns whether there are no cards at all.
     */
    public boolean isEmpty() {
        return kpis.isEmpty() && charts.isEmpty();
    }

    /**
     * @brief Mutable builder used by screens to assemble a values-only snapshot.
     */
    public static final class Builder {
        private final List<Kpi> kpis = new ArrayList<>();
        private final List<ChartData> charts = new ArrayList<>();

        private Builder() {
        }

        /**
         * @brief Adds a KPI tile.
         */
        public Builder kpi(Kpi kpi) {
            kpis.add(Objects.requireNonNull(kpi, "kpi"));
            return this;
        }

        /**
         * @brief Adds a KPI tile without a caption.
         */
        public Builder kpi(String label, String value) {
            return kpi(Kpi.of(label, value));
        }

        /**
         * @brief Adds a KPI tile with supporting text.
         */
        public Builder kpi(String label, String value, String caption) {
            return kpi(Kpi.of(label, value, caption));
        }

        /**
         * @brief Adds a chart card.
         */
        public Builder chart(ChartData chart) {
            charts.add(Objects.requireNonNull(chart, "chart"));
            return this;
        }

        /**
         * @brief Adds a line chart with one series.
         */
        public Builder lineChart(String title, List<String> labels, List<Double> values) {
            return chart(ChartData.line(title, labels, values));
        }

        /**
         * @brief Adds a line chart with any number of series.
         */
        public Builder lineChart(String title, List<String> labels, ChartSeries... series) {
            return chart(ChartData.line(title, labels, series));
        }

        /**
         * @brief Adds a bar chart with one series.
         */
        public Builder barChart(String title, List<String> labels, List<Double> values) {
            return chart(ChartData.bar(title, labels, values));
        }

        /**
         * @brief Adds a bar chart with any number of series.
         */
        public Builder barChart(String title, List<String> labels, ChartSeries... series) {
            return chart(ChartData.bar(title, labels, series));
        }

        /**
         * @brief Returns an immutable snapshot of the cards added so far.
         */
        public DashboardData build() {
            return new DashboardData(kpis, charts);
        }
    }
}
