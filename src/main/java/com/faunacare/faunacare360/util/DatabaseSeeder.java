package com.faunacare.faunacare360.util;

import com.faunacare.faunacare360.config.DatabaseConfig;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.Statement;

public class DatabaseSeeder {
    public static void main(String[] args) {
        System.out.println(">> Database Seeder starting...");
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement()) {

            System.out.println(">> Reading seed file...");
            String sql = new String(Files.readAllBytes(Paths.get("database/insert_demo_records.sql")));

            System.out.println(">> Executing inserts...");
            stmt.execute(sql);

            System.out.println(">> Seed data successfully inserted!");
        } catch (Exception e) {
            System.err.println("!! Error seeding database: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
