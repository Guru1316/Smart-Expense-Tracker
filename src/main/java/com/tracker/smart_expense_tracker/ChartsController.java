package com.tracker.smart_expense_tracker;

import com.tracker.smart_expense_tracker.services.ChartDataService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class ChartsController {

    // ------------------ CHART REFERENCES (MATCH EXACT FXML IDs) ---------------------
    @FXML private PieChart pieCategorySplit;
    @FXML private BarChart<String, Number> barCategoryTotals;

    @FXML private LineChart<String, Number> lineMonthlyTrend;
    @FXML private LineChart<String, Number> lineYearlyTrend;

    @FXML private AreaChart<String, Number> areaDailyTrend;
    @FXML private BarChart<String, Number> barCategoryComparison;

    @FXML private ScatterChart<String, Number> scatterAmountDate;
    @FXML private BarChart<String, Number> barTop5Days;

    @FXML private BarChart<String, Number> barWeeklyHeatmap;
    @FXML private StackedBarChart<String, Number> stackedMonthVsCategory;

    // ------------------ FILTERS ---------------------
    @FXML private ComboBox<String> filterYear;
    @FXML private ComboBox<String> filterMonth;
    @FXML private ComboBox<String> filterCategory;

    @FXML private VBox chartsContainer;

    private final ChartDataService service = new ChartDataService();

    // --------------------------------------------------
    // INITIALIZE
    // --------------------------------------------------
    @FXML
    public void initialize() {
        loadFilterOptions();
        loadAllCharts();
    }

    // --------------------------------------------------
    // LOAD FILTER OPTIONS
    // --------------------------------------------------
    private void loadFilterOptions() {

        filterYear.getItems().setAll(service.getAvailableYears());
        filterMonth.getItems().setAll(service.getAvailableMonths());
        filterCategory.getItems().setAll(service.getAllCategories());

        filterYear.setValue("All");
        filterMonth.setValue("All");
        filterCategory.setValue("All");

        filterYear.setOnAction(e -> loadAllCharts());
        filterMonth.setOnAction(e -> loadAllCharts());
        filterCategory.setOnAction(e -> loadAllCharts());
    }

    // --------------------------------------------------
    // RELOAD ALL CHARTS BASED ON FILTERS
    // --------------------------------------------------
    private void loadAllCharts() {

        String year = filterYear.getValue();
        String month = filterMonth.getValue();
        String category = filterCategory.getValue();

        if (year == null) year = "All";
        if (month == null) month = "All";
        if (category == null) category = "All";

        // 1) Pie Chart
        pieCategorySplit.setData(service.loadCategoryPieChart(category, year, month));

        // 2) Category Totals
        barCategoryTotals.getData().setAll(service.loadCategoryTotals(category, year, month));

        // 3) Monthly Trend
        lineMonthlyTrend.getData().setAll(service.loadMonthlyTrend(year));

        // 4) Yearly Trend
        lineYearlyTrend.getData().setAll(service.loadYearlyTrend());

        // 5) Daily Trend
        areaDailyTrend.getData().setAll(service.loadDailyTrend(year, month));

        // 6) Category Comparison
        barCategoryComparison.getData().setAll(service.loadCategoryComparison(year, month));

        // 7) Scatter
        scatterAmountDate.getData().setAll(service.loadScatterData(year, month));

        // 8) Top 5 days
        barTop5Days.getData().setAll(service.loadTop5Days(year, month));

        // 9) Heatmap
        barWeeklyHeatmap.getData().setAll(service.loadWeeklyHeatmap(year, month));

        // 10) Stacked Bar
        stackedMonthVsCategory.getData().setAll(service.loadMonthVsCategory(year));
    }

    // --------------------------------------------------
    // APPLY FILTER BUTTON
    // --------------------------------------------------
    @FXML
    private void applyFilters() {
        loadAllCharts();
    }

    // --------------------------------------------------
    // RESET FILTERS BUTTON
    // --------------------------------------------------
    @FXML
    private void resetFilters() {
        filterYear.setValue("All");
        filterMonth.setValue("All");
        filterCategory.setValue("All");

        loadAllCharts();
    }

    // --------------------------------------------------
    // BACK BUTTON
    // --------------------------------------------------
    @FXML
    private void goBack() {
        try {
            Stage stage = (Stage) chartsContainer.getScene().getWindow();
            Scene scene = new Scene(
                    FXMLLoader.load(Main.class.getResource("views/dashboard.fxml")),
                    stage.getWidth(),
                    stage.getHeight()
            );
            stage.setScene(scene);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
