package com.tracker.smart_expense_tracker;

import com.tracker.smart_expense_tracker.database.Database;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.LocalDate;

public class AddExpenseController {

    @FXML private TextField txtAmount;
    @FXML private ComboBox<String> cbCategory;
    @FXML private DatePicker datePicker;
    @FXML private TextArea txtNotes;

    @FXML
    public void initialize() {
        cbCategory.getItems().addAll(
                "Groceries",
                "Transport",
                "Food",
                "Entertainment",
                "Shopping",
                "Bills",
                "Medical",
                "Other"
        );

        datePicker.setValue(LocalDate.now());
    }

    @FXML
    private void saveExpense() {
        try {
            Connection conn = Database.connect();
            String sql = "INSERT INTO expenses(amount, category, date, notes) VALUES (?, ?, ?, ?)";

            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setDouble(1, Double.parseDouble(txtAmount.getText()));
            stmt.setString(2, cbCategory.getValue());
            stmt.setString(3, datePicker.getValue().toString());
            stmt.setString(4, txtNotes.getText());

            stmt.executeUpdate();
            conn.close();

            goBack();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void goBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("views/dashboard.fxml"));
            Scene scene = new Scene(loader.load());

            Main.primaryStage.setScene(scene);
            Main.primaryStage.setMaximized(true);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
