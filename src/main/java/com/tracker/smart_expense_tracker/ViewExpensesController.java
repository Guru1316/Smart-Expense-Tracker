package com.tracker.smart_expense_tracker;

import com.tracker.smart_expense_tracker.database.Database;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class ViewExpensesController {

    @FXML private TableView<Expense> expensesTable;
    @FXML private TableColumn<Expense, Integer> colId;
    @FXML private TableColumn<Expense, Double> colAmount;
    @FXML private TableColumn<Expense, String> colCategory;
    @FXML private TableColumn<Expense, String> colDate;
    @FXML private TableColumn<Expense, String> colNotes;
    @FXML private TableColumn<Expense, Void> colActions;

    @FXML private TextField txtSearch;
    @FXML private ComboBox<String> cbFilterCategory;
    @FXML private DatePicker dateFrom;
    @FXML private DatePicker dateTo;

    private ObservableList<Expense> masterList = FXCollections.observableArrayList();
    private ObservableList<Expense> filteredList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        loadColumns();
        loadActionsColumn();
        loadCategoryFilter();
        loadData();

        // Double-click row for edit
        expensesTable.setRowFactory(tv -> {
            TableRow<Expense> row = new TableRow<>();
            row.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !row.isEmpty()) {
                    openEditWindow(row.getItem());
                }
            });
            return row;
        });
    }

    private void loadColumns() {
        colId.setCellValueFactory(c -> c.getValue().idProperty().asObject());
        colAmount.setCellValueFactory(c -> c.getValue().amountProperty().asObject());
        colCategory.setCellValueFactory(c -> c.getValue().categoryProperty());
        colDate.setCellValueFactory(c -> c.getValue().dateProperty());
        colNotes.setCellValueFactory(c -> c.getValue().notesProperty());
    }

    // ACTION BUTTONS COLUMN (Edit + Delete)
    private void loadActionsColumn() {
        colActions.setCellFactory(col -> new TableCell<>() {
            private final Button editBtn = new Button("✏️ Edit");
            private final Button deleteBtn = new Button("🗑 Delete");
            private final HBox box = new HBox(10, editBtn, deleteBtn);

            {
                editBtn.setOnAction(e -> openEditWindow(getTableView().getItems().get(getIndex())));
                deleteBtn.setOnAction(e -> deleteExpense(getTableView().getItems().get(getIndex())));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });
    }

    private void loadCategoryFilter() {
        cbFilterCategory.getItems().addAll(
                "All", "Groceries", "Transport", "Food", "Entertainment",
                "Shopping", "Bills", "Medical", "Other"
        );
        cbFilterCategory.setValue("All");
    }

    private void loadData() {
        try {
            Connection conn = Database.connect();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM expenses");

            masterList.clear();

            while (rs.next()) {
                masterList.add(new Expense(
                        rs.getInt("id"),
                        rs.getDouble("amount"),
                        rs.getString("category"),
                        rs.getString("date"),
                        rs.getString("notes")
                ));
            }

            applyFilters();
            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // APPLY FILTER BUTTON
    @FXML
    private void applyFilters() {
        filteredList.setAll(masterList);

        // Keyword search
        String keyword = txtSearch.getText().toLowerCase();
        filteredList.removeIf(exp ->
                !exp.getCategory().toLowerCase().contains(keyword) &&
                        !exp.getNotes().toLowerCase().contains(keyword)
        );

        // Category filter
        String category = cbFilterCategory.getValue();
        if (!category.equals("All")) {
            filteredList.removeIf(exp -> !exp.getCategory().equalsIgnoreCase(category));
        }

        // Date filters
        if (dateFrom.getValue() != null) {
            filteredList.removeIf(exp -> exp.getDate().compareTo(dateFrom.getValue().toString()) < 0);
        }
        if (dateTo.getValue() != null) {
            filteredList.removeIf(exp -> exp.getDate().compareTo(dateTo.getValue().toString()) > 0);
        }

        expensesTable.setItems(filteredList);
    }

    // CLEAR FILTERS
    @FXML
    private void clearFilters() {
        txtSearch.clear();
        cbFilterCategory.setValue("All");
        dateFrom.setValue(null);
        dateTo.setValue(null);
        applyFilters();
    }

    // DELETE EXPENSE
    private void deleteExpense(Expense exp) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Delete");
        alert.setHeaderText("Delete Expense #" + exp.getId());
        alert.setContentText("Are you sure? This action cannot be undone.");

        if (alert.showAndWait().get() == ButtonType.OK) {
            try {
                Connection conn = Database.connect();
                Statement stmt = conn.createStatement();
                stmt.executeUpdate("DELETE FROM expenses WHERE id=" + exp.getId());
                conn.close();

                loadData(); // refresh
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // OPEN EDIT WINDOW
    private void openEditWindow(Expense expense) {
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("views/edit_expense.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load(), 500, 400));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Edit Expense");

            // pass data
            EditExpenseController controller = loader.getController();
            controller.setExpense(expense, this);

            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // REFRESH from Edit Controller
    public void refreshAfterEdit() {
        loadData();
    }

    // BACK BUTTON
    @FXML
    private void goBack() {
        try {
            Stage stage = (Stage) txtSearch.getScene().getWindow();
            Scene scene = new Scene(
                    FXMLLoader.load(getClass().getResource("views/dashboard.fxml")),
                    stage.getWidth(),
                    stage.getHeight()
            );
            stage.setScene(scene);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
