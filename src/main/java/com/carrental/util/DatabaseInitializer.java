package com.carrental.util;

import com.carrental.exception.DatabaseException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import javax.swing.JOptionPane;

/** Creates the schema and, on first start only, loads the sample data. */
public final class DatabaseInitializer {
    private static final String SCRIPT = "/db/init_database.sql";

    private DatabaseInitializer() { }

    public static void initialize() {
        String[] sections = readScript().split("--SEED");
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                execute(connection, sections[0]);
                if (isEmpty(connection)) {
                    execute(connection, sections[1]);
                    hashSeedPasswords(connection);
                }
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Database initialization failed.", e);
        }
    }

    private static String readScript() {
        try (InputStream in = DatabaseInitializer.class.getResourceAsStream(SCRIPT)) {
            if (in == null) {
                throw new IOException("Missing resource " + SCRIPT);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DatabaseException("Cannot read the database script.", e);
        }
    }

    /** Statements are separated by --@@ because triggers contain semicolons. */
    private static void execute(Connection connection, String section) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            for (String sql : section.split("--@@")) {
                if (!sql.isBlank()) {
                    statement.execute(sql.trim());
                }
            }
        }
    }

    private static boolean isEmpty(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT COUNT(*) FROM users")) {
            return result.next() && result.getInt(1) == 0;
        }
    }

    /** Replaces the readable PLAIN: passwords of the seed script with hashes. */
    private static void hashSeedPasswords(Connection connection) throws SQLException {
        try (Statement query = connection.createStatement();
             ResultSet users = query.executeQuery(
                     "SELECT id, password_hash FROM users WHERE password_hash LIKE 'PLAIN:%'");
             PreparedStatement update = connection.prepareStatement(
                     "UPDATE users SET password_hash = ? WHERE id = ?")) {
            while (users.next()) {
                update.setString(1, PasswordHasher.hash(users.getString(2).substring(6)));
                update.setInt(2, users.getInt(1));
                update.executeUpdate();
            }
        }
    }

    /** Temporary entry point to verify Step 1; Main.java replaces it in Step 4. */
    public static void main(String[] args) {
        try {
            initialize();
            JOptionPane.showMessageDialog(null, "Database is ready.");
        } catch (DatabaseException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
