package com.tracker.smart_expense_tracker.services;

import com.tracker.smart_expense_tracker.database.Database;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ChartDataService {

    // --------------------------------------------------
    // AVAILABLE YEARS
    // --------------------------------------------------
    public ObservableList<String> getAvailableYears() {
        ObservableList<String> list = FXCollections.observableArrayList();
        list.add("All");

        try (Connection conn = Database.connect();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT DISTINCT YEAR(date) AS y FROM expenses ORDER BY y")) {

            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(rs.getString("y"));

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // --------------------------------------------------
    // AVAILABLE MONTHS
    // --------------------------------------------------
    public ObservableList<String> getAvailableMonths() {
        return FXCollections.observableArrayList(
                "All", "01", "02", "03", "04", "05", "06",
                "07", "08", "09", "10", "11", "12"
        );
    }

    // --------------------------------------------------
    // ALL CATEGORIES
    // --------------------------------------------------
    public ObservableList<String> getAllCategories() {
        ObservableList<String> list = FXCollections.observableArrayList();
        list.add("All");

        try (Connection conn = Database.connect();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT DISTINCT category FROM expenses")) {

            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(rs.getString("category"));

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // --------------------------------------------------
    // PIE CHART
    // --------------------------------------------------
    public ObservableList<PieChart.Data> loadCategoryPieChart(String category, String year, String month) {

        ObservableList<PieChart.Data> data = FXCollections.observableArrayList();

        try (Connection conn = Database.connect()) {

            StringBuilder sql = new StringBuilder(
                    "SELECT category, SUM(amount) AS total FROM expenses WHERE 1=1 ");

            if (!category.equals("All")) sql.append(" AND category = ? ");
            if (!year.equals("All")) sql.append(" AND YEAR(date) = ? ");
            if (!month.equals("All")) sql.append(" AND MONTH(date) = ? ");

            sql.append(" GROUP BY category ORDER BY total DESC");

            PreparedStatement ps = conn.prepareStatement(sql.toString());

            int i = 1;
            if (!category.equals("All")) ps.setString(i++, category);
            if (!year.equals("All")) ps.setString(i++, year);
            if (!month.equals("All")) ps.setString(i++, month);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                data.add(new PieChart.Data(rs.getString("category"), rs.getDouble("total")));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return data;
    }

    // --------------------------------------------------
    // CATEGORY TOTALS
    // --------------------------------------------------
    public XYChart.Series<String, Number> loadCategoryTotals(String category, String year, String month) {

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Category Totals");

        try (Connection conn = Database.connect()) {

            StringBuilder sql = new StringBuilder(
                    "SELECT category, SUM(amount) AS total FROM expenses WHERE 1=1 ");

            if (!category.equals("All")) sql.append(" AND category = ? ");
            if (!year.equals("All")) sql.append(" AND YEAR(date) = ? ");
            if (!month.equals("All")) sql.append(" AND MONTH(date) = ? ");

            sql.append(" GROUP BY category ORDER BY total DESC");

            PreparedStatement ps = conn.prepareStatement(sql.toString());

            int i = 1;
            if (!category.equals("All")) ps.setString(i++, category);
            if (!year.equals("All")) ps.setString(i++, year);
            if (!month.equals("All")) ps.setString(i++, month);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                series.getData().add(new XYChart.Data<>(rs.getString("category"), rs.getDouble("total")));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return series;
    }

    // --------------------------------------------------
    // MONTHLY TREND (FIXED STRICT SQL)
    // --------------------------------------------------
    public XYChart.Series<String, Number> loadMonthlyTrend(String year) {

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Monthly Trend");

        try (Connection conn = Database.connect()) {

            StringBuilder sql = new StringBuilder(
                    "SELECT DATE_FORMAT(date,'%b') AS m, SUM(amount) AS total " +
                            "FROM expenses WHERE 1=1 ");

            if (!year.equals("All")) sql.append(" AND YEAR(date) = ? ");

            sql.append(" GROUP BY MONTH(date) ORDER BY MONTH(date)");

            PreparedStatement ps = conn.prepareStatement(sql.toString());

            if (!year.equals("All")) ps.setString(1, year);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                series.getData().add(new XYChart.Data<>(rs.getString("m"), rs.getDouble("total")));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return series;
    }

    // --------------------------------------------------
    // YEARLY TREND
    // --------------------------------------------------
    public XYChart.Series<String, Number> loadYearlyTrend() {

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Yearly Trend");

        try (Connection conn = Database.connect();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT YEAR(date) AS y, SUM(amount) AS total " +
                             "FROM expenses GROUP BY YEAR(date) ORDER BY y")) {

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                series.getData().add(new XYChart.Data<>(rs.getString("y"), rs.getDouble("total")));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return series;
    }

    // --------------------------------------------------
    // DAILY TREND
    // --------------------------------------------------
    public XYChart.Series<String, Number> loadDailyTrend(String year, String month) {

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Daily Trend");

        try (Connection conn = Database.connect()) {

            StringBuilder sql = new StringBuilder(
                    "SELECT DAY(date) AS d, SUM(amount) AS total FROM expenses WHERE 1=1 ");

            if (!year.equals("All")) sql.append(" AND YEAR(date) = ? ");
            if (!month.equals("All")) sql.append(" AND MONTH(date) = ? ");

            sql.append(" GROUP BY d ORDER BY d");

            PreparedStatement ps = conn.prepareStatement(sql.toString());

            int i = 1;
            if (!year.equals("All")) ps.setString(i++, year);
            if (!month.equals("All")) ps.setString(i++, month);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                series.getData().add(new XYChart.Data<>(
                        String.valueOf(rs.getInt("d")),
                        rs.getDouble("total")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return series;
    }

    // --------------------------------------------------
    // SCATTER (SAFE — NO GROUPING)
    // --------------------------------------------------
    public XYChart.Series<String, Number> loadScatterData(String year, String month) {

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Amount vs Date");

        try (Connection conn = Database.connect()) {

            StringBuilder sql = new StringBuilder(
                    "SELECT DATE_FORMAT(date, '%Y-%m-%d') AS d, amount FROM expenses WHERE 1=1 ");

            if (!year.equals("All")) sql.append(" AND YEAR(date) = ? ");
            if (!month.equals("All")) sql.append(" AND MONTH(date) = ? ");

            sql.append(" ORDER BY date");

            PreparedStatement ps = conn.prepareStatement(sql.toString());

            int i = 1;
            if (!year.equals("All")) ps.setString(i++, year);
            if (!month.equals("All")) ps.setString(i++, month);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                series.getData().add(new XYChart.Data<>(rs.getString("d"), rs.getDouble("amount")));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return series;
    }

    // --------------------------------------------------
    // CATEGORY COMPARISON
    // --------------------------------------------------
    public XYChart.Series<String, Number> loadCategoryComparison(String year, String month) {

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Comparison");

        try (Connection conn = Database.connect()) {

            StringBuilder sql = new StringBuilder(
                    "SELECT category, SUM(amount) AS total FROM expenses WHERE 1=1 ");

            if (!year.equals("All")) sql.append(" AND YEAR(date) = ? ");
            if (!month.equals("All")) sql.append(" AND MONTH(date) = ? ");

            sql.append(" GROUP BY category ORDER BY total DESC");

            PreparedStatement ps = conn.prepareStatement(sql.toString());

            int i = 1;
            if (!year.equals("All")) ps.setString(i++, year);
            if (!month.equals("All")) ps.setString(i++, month);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                series.getData().add(new XYChart.Data<>(
                        rs.getString("category"),
                        rs.getDouble("total")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return series;
    }

    // --------------------------------------------------
    // TOP 5 DAYS (FIXED)
    // --------------------------------------------------
    public XYChart.Series<String, Number> loadTop5Days(String year, String month) {

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Top 5 Days");

        try (Connection conn = Database.connect()) {

            StringBuilder sql = new StringBuilder(
                    "SELECT DATE_FORMAT(date,'%Y-%m-%d') AS d, SUM(amount) AS total " +
                            "FROM expenses WHERE 1=1 ");

            if (!year.equals("All")) sql.append(" AND YEAR(date) = ? ");
            if (!month.equals("All")) sql.append(" AND MONTH(date) = ? ");

            sql.append(" GROUP BY d ORDER BY total DESC LIMIT 5");

            PreparedStatement ps = conn.prepareStatement(sql.toString());

            int i = 1;
            if (!year.equals("All")) ps.setString(i++, year);
            if (!month.equals("All")) ps.setString(i++, month);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                series.getData().add(new XYChart.Data<>(
                        rs.getString("d"),
                        rs.getDouble("total")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return series;
    }

    // --------------------------------------------------
    // WEEKLY HEATMAP
    // --------------------------------------------------
    public XYChart.Series<String, Number> loadWeeklyHeatmap(String year, String month) {

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Weekly Heatmap");

        try (Connection conn = Database.connect()) {

            StringBuilder sql = new StringBuilder(
                    "SELECT DAYNAME(date) AS d, SUM(amount) AS total FROM expenses WHERE 1=1 ");

            if (!year.equals("All")) sql.append(" AND YEAR(date) = ? ");
            if (!month.equals("All")) sql.append(" AND MONTH(date) = ? ");

            sql.append(" GROUP BY d ORDER BY FIELD(d,'Monday','Tuesday','Wednesday','Thursday','Friday','Saturday','Sunday')");

            PreparedStatement ps = conn.prepareStatement(sql.toString());

            int i = 1;
            if (!year.equals("All")) ps.setString(i++, year);
            if (!month.equals("All")) ps.setString(i++, month);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                series.getData().add(new XYChart.Data<>(
                        rs.getString("d"),
                        rs.getDouble("total")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return series;
    }

    // --------------------------------------------------
    // STACKED BAR (FULLY FIXED STRICT MODE)
    // --------------------------------------------------
    public ObservableList<XYChart.Series<String, Number>> loadMonthVsCategory(String year) {

        ObservableList<XYChart.Series<String, Number>> list = FXCollections.observableArrayList();

        try (Connection conn = Database.connect()) {

            // Fetch all categories
            PreparedStatement catStmt = conn.prepareStatement(
                    "SELECT DISTINCT category FROM expenses ORDER BY category");
            ResultSet catRS = catStmt.executeQuery();

            while (catRS.next()) {

                String category = catRS.getString("category");

                XYChart.Series<String, Number> series = new XYChart.Series<>();
                series.setName(category);

                StringBuilder sql = new StringBuilder(
                        "SELECT DATE_FORMAT(date,'%b') AS m, SUM(amount) AS total " +
                                "FROM expenses WHERE category = ? ");

                if (!year.equals("All")) sql.append(" AND YEAR(date) = ? ");

                sql.append(" GROUP BY MONTH(date) ORDER BY MONTH(date)");

                PreparedStatement ps = conn.prepareStatement(sql.toString());
                ps.setString(1, category);

                if (!year.equals("All"))
                    ps.setString(2, year);

                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    series.getData().add(new XYChart.Data<>(
                            rs.getString("m"),
                            rs.getDouble("total")
                    ));
                }

                list.add(series);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }
}
