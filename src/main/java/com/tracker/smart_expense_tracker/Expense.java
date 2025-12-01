package com.tracker.smart_expense_tracker;

import javafx.beans.property.*;

public class Expense {

    private IntegerProperty id;
    private DoubleProperty amount;
    private StringProperty category;
    private StringProperty date;
    private StringProperty notes;

    public Expense(int id, double amount, String category, String date, String notes) {
        this.id = new SimpleIntegerProperty(id);
        this.amount = new SimpleDoubleProperty(amount);
        this.category = new SimpleStringProperty(category);
        this.date = new SimpleStringProperty(date);
        this.notes = new SimpleStringProperty(notes);
    }

    // GETTERS
    public int getId() { return id.get(); }
    public double getAmount() { return amount.get(); }
    public String getCategory() { return category.get(); }
    public String getDate() { return date.get(); }
    public String getNotes() { return notes.get(); }

    // SETTERS
    public void setId(int id) { this.id.set(id); }
    public void setAmount(double amount) { this.amount.set(amount); }
    public void setCategory(String category) { this.category.set(category); }
    public void setDate(String date) { this.date.set(date); }
    public void setNotes(String notes) { this.notes.set(notes); }

    // PROPERTY METHODS (VERY IMPORTANT)
    public IntegerProperty idProperty() { return id; }
    public DoubleProperty amountProperty() { return amount; }
    public StringProperty categoryProperty() { return category; }
    public StringProperty dateProperty() { return date; }
    public StringProperty notesProperty() { return notes; }
}
