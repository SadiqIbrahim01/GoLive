package com.golive.backend;

import org.flywaydb.core.Flyway;

/**
 * Flyway Repair Utility
 *
 * Use this to fix migration checksum mismatches.
 * Run this as a Java application (main method) when you encounter:
 * "Migration checksum mismatch for migration version X"
 *
 * This updates the checksum in the database to match the local file.
 */
public class FlywayRepair {

    public static void main(String[] args) {
        System.out.println("🔧 Starting Flyway Repair...");

        // Get database connection from environment or use defaults
        String url = System.getenv().getOrDefault("DB_URL", "jdbc:postgresql://localhost:5433/golive_platform");
        String username = System.getenv().getOrDefault("DB_USERNAME", "postgres");
        String password = System.getenv().getOrDefault("DB_PASSWORD", "Password123");

        try {
            Flyway flyway = Flyway.configure()
                    .dataSource(url, username, password)
                    .locations("classpath:db/migration")
                    .load();

            // Repair the schema history
            flyway.repair();

            System.out.println("✅ Flyway repair complete!");
            System.out.println("📋 Repaired checksums for all migrations");
            System.out.println("🚀 You can now restart your application");

        } catch (Exception e) {
            System.err.println("❌ Flyway repair failed:");
            e.printStackTrace();
            System.exit(1);
        }
    }
}