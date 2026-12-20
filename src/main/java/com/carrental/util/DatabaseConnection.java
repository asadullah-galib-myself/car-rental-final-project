package com.carrental.util;

import com.carrental.exception.DatabaseException;
import java.sql.Connection;
import java.sql.SQLException;
import org.sqlite.SQLiteConfig;

/** Single place that knows where the database is and how to connect to it. */
public final class DatabaseConnection {
    private static final String URL = "jdbc:sqlite:car_rental.db";

    private DatabaseConnection() { }

    /**
     * Opens a new connection with foreign key enforcement switched on.
     * The caller closes it (use try-with-resources).
     */
    public static Connection getConnection() {
        try {
            SQLiteConfig config = new SQLiteConfig();
            config.enforceForeignKeys(true);
            config.setBusyTimeout(5000);
            return config.createConnection(URL);
        } catch (SQLException e) {
            throw new DatabaseException("Cannot open the database.", e);
        }
    }
}
