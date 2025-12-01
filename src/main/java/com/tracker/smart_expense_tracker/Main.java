package com.tracker.smart_expense_tracker;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    public static Stage primaryStage; // GLOBAL STATIC STAGE

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;

        FXMLLoader loader = new FXMLLoader(getClass().getResource("views/dashboard.fxml"));
        Scene scene = new Scene(loader.load(), 1000, 700);

        stage.setTitle("Smart Expense Tracker");
        stage.setScene(scene);
        stage.setMaximized(true);   // start maximized
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
