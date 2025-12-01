package com.tracker.smart_expense_tracker;

import com.tracker.smart_expense_tracker.database.Database;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class EditExpenseController {

    @FXML private TextField txtAmount;
    @FXML private ComboBox<String> cbCategory;
    @FXML private DatePicker datePicker;
    @FXML private TextArea txtNotes;

    private Expense expense;
    private ViewExpensesController parentController;

    // Called from ViewExpensesController
    public void setExpense(Expense expense, ViewExpensesController controller) {
        this.expense = expense;
        this.parentController = controller;

        txtAmount.setText(String.valueOf(expense.getAmount()));
        cbCategory.getItems().addAll("Groceries","Transport","Food","Entertainment",
                "Shopping","Bills","Medical","Other");
        cbCategory.setValue(expense.getCategory());

        datePicker.setValue(java.time.LocalDate.parse(expense.getDate()));
        txtNotes.setText(expense.getNotes());
    }

    @FXML
    private void updateExpense() {
        try {
            double newAmount = Double.parseDouble(txtAmount.getText());
            String newCategory = cbCategory.getValue();
            String newDate = datePicker.getValue().toString();
            String newNotes = txtNotes.getText();

            Connection conn = Database.connect();
            PreparedStatement stmt = conn.prepareStatement(
                    "UPDATE expenses SET amount=?, category=?, date=?, notes=? WHERE id=?"
            );

            stmt.setDouble(1, newAmount);
            stmt.setString(2, newCategory);
            stmt.setString(3, newDate);
            stmt.setString(4, newNotes);
            stmt.setInt(5, expense.getId());

            stmt.executeUpdate();
            conn.close();

            // Refresh parent table
            parentController.refreshAfterEdit();

            // Close edit window
            Stage stage = (Stage) txtAmount.getScene().getWindow();
            stage.close();

        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Error updating expense!").show();
        }
    }
}
