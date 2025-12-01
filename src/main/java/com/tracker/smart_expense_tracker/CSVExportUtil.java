package com.tracker.smart_expense_tracker;

import com.tracker.smart_expense_tracker.database.Database;

import java.io.File;
import java.io.FileWriter;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class CSVExportUtil {

    public static void exportExpensesToCSV() {

        // Safe folder inside your project
        String folderPath = "E:/JavaFx Projects/Smart Expense tracker/exports";

        try {
            File folder = new File(folderPath);

            // Auto-create folder if not exists
            if (!folder.exists()) {
                folder.mkdirs();
            }

            // Final CSV file path
            String filePath = folderPath + "/expenses_export.csv";

            Connection conn = Database.connect();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM expenses");

            FileWriter csvWriter = new FileWriter(filePath);

            csvWriter.append("ID,Amount,Category,Date,Notes\n");

            while (rs.next()) {
                csvWriter.append(rs.getInt("id") + ",")
                        .append(rs.getDouble("amount") + ",")
                        .append(rs.getString("category") + ",")
                        .append(rs.getString("date") + ",")
                        .append(rs.getString("notes") + "\n");
            }

            csvWriter.flush();
            csvWriter.close();
            conn.close();

            System.out.println("CSV saved at: " + filePath);

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
