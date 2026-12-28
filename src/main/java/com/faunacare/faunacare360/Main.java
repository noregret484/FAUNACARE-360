package com.faunacare.faunacare360;

import com.faunacare.faunacare360.config.DatabaseConfig;
import com.faunacare.faunacare360.ui.MainMenuUI;
import com.faunacare.faunacare360.util.UITheme;

import java.sql.Connection;

public class Main {
    public static void main(String[] args) {
        System.out.println(UITheme.GRAY + ">> Initializing FaunaCare 360 Enterprise Environment..." + UITheme.RESET);
        
        try {
            DatabaseConfig.initialize();
            try (Connection conn = DatabaseConfig.getConnection()) {
                if (conn.isValid(3)) {
                    System.out.println(UITheme.GREEN + ">> PostgreSQL single-source database connectivity confirmed." + UITheme.RESET);
                }
            }
        } catch (Exception e) {
            int width = UITheme.DEFAULT_WIDTH;
            System.err.println();
            System.err.println(UITheme.RED + "#".repeat(width) + UITheme.RESET);
            System.err.println(UITheme.RED + "#" + UITheme.RESET + " " + UITheme.BOLD_RED + "FATAL ERROR: Unable to connect to PostgreSQL database." + UITheme.RESET + " ".repeat(Math.max(1, width - 2 - UITheme.visibleLength("FATAL ERROR: Unable to connect to PostgreSQL database.") - 2)) + UITheme.RED + "#" + UITheme.RESET);
            System.err.println(UITheme.RED + "#" + UITheme.RESET + " " + UITheme.GRAY + "Details: " + e.getMessage() + UITheme.RESET + " ".repeat(Math.max(1, width - 2 - UITheme.visibleLength("Details: " + e.getMessage()) - 2)) + UITheme.RED + "#" + UITheme.RESET);
            System.err.println(UITheme.RED + "#" + UITheme.RESET + " " + UITheme.WHITE + "Ensure PostgreSQL is running and credentials in application.properties or .env are valid." + UITheme.RESET + " ".repeat(Math.max(1, width - 2 - UITheme.visibleLength("Ensure PostgreSQL is running and credentials in application.properties or .env are valid.") - 2)) + UITheme.RED + "#" + UITheme.RESET);
            System.err.println(UITheme.RED + "#".repeat(width) + UITheme.RESET);
            System.exit(1);
        }

        MainMenuUI app = new MainMenuUI();
        app.run();
    }
}
