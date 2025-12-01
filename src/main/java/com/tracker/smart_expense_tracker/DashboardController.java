package com.tracker.smart_expense_tracker;

import com.tracker.smart_expense_tracker.database.Database;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class DashboardController {

    @FXML private Button btnDashboard;
    @FXML private Button btnAddExpense;
    @FXML private Button btnViewExpenses;
    @FXML private Button btnAnalytics;

    @FXML private Button btnExportCSV;

    @FXML private Label lblTotalExpenses;
    @FXML private Label lblToday;
    @FXML private Label lblTopCategory;

    @FXML
    public void initialize() {

        loadDashboardData();

        btnAddExpense.setOnAction(e -> loadPage("add_expense.fxml"));
        btnViewExpenses.setOnAction(e -> loadPage("view_expenses.fxml"));
        btnAnalytics.setOnAction(e -> loadPage("charts.fxml"));

        // NEW
        btnExportCSV.setOnAction(e -> CSVExportUtil.exportExpensesToCSV());
    }

    private void loadDashboardData() {
        try {
            Connection conn = Database.connect();
            Statement stmt = conn.createStatement();

            // Total Expenses
            ResultSet rs1 = stmt.executeQuery("SELECT SUM(amount) AS total FROM expenses");
            if (rs1.next())
                lblTotalExpenses.setText("₹" + rs1.getDouble("total"));

            // Today's Spending
            ResultSet rs2 = stmt.executeQuery("SELECT SUM(amount) AS today FROM expenses WHERE date = CURDATE()");
            if (rs2.next())
                lblToday.setText("₹" + rs2.getDouble("today"));

            // Top Category
            ResultSet rs3 = stmt.executeQuery("SELECT category, COUNT(*) AS cnt FROM expenses GROUP BY category ORDER BY cnt DESC LIMIT 1");
            if (rs3.next())
                lblTopCategory.setText(rs3.getString("category"));

            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadPage(String fxml) {
        try {
            Stage stage = (Stage) btnDashboard.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("views/" + fxml));
            Scene newScene = new Scene(loader.load(), stage.getWidth(), stage.getHeight());
            stage.setScene(newScene);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
