package com.carrental.repository;

import com.carrental.exception.DatabaseException;
import com.carrental.exception.ValidationException;
import com.carrental.exception.VehicleUnavailableException;
import com.carrental.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Shared JDBC helpers: parameterized queries and translation of SQL errors. */
public abstract class JdbcRepository {
    @FunctionalInterface
    protected interface Binder {
        void bind(PreparedStatement ps) throws SQLException;
    }

    @FunctionalInterface
    protected interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    protected static final Binder NO_PARAMS = ps -> { };

    protected Connection open() {
        return DatabaseConnection.getConnection();
    }

    protected static Binder bindAll(List<Object> params) {
        return ps -> {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
        };
    }

    protected <T> List<T> query(String sql, Binder binder, RowMapper<T> mapper) {
        try (Connection c = open(); PreparedStatement ps = c.prepareStatement(sql)) {
            binder.bind(ps);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(mapper.map(rs));
                }
                return result;
            }
        } catch (SQLException e) {
            throw translate(e);
        }
    }

    protected <T> Optional<T> queryOne(String sql, Binder binder, RowMapper<T> mapper) {
        return query(sql, binder, mapper).stream().findFirst();
    }

    protected int execute(String sql, Binder binder) {
        try (Connection c = open(); PreparedStatement ps = c.prepareStatement(sql)) {
            binder.bind(ps);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw translate(e);
        }
    }

    /** Runs an INSERT and returns the generated id. */
    protected int insert(String sql, Binder binder) {
        try (Connection c = open();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            binder.bind(ps);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw translate(e);
        }
    }

    /** Turns constraint failures into messages a user can understand. */
    protected RuntimeException translate(SQLException e) {
        String message = String.valueOf(e.getMessage());
        if (message.contains("DOUBLE_BOOKING")) {
            return new VehicleUnavailableException("The vehicle is already booked for these dates.");
        }
        if (message.contains("UNIQUE constraint failed")) {
            return new ValidationException(
                    "This value already exists (username, e-mail, license plate and names must be unique).");
        }
        if (message.contains("FOREIGN KEY constraint failed")) {
            return new ValidationException("The record is linked to other data and cannot be changed or deleted.");
        }
        if (message.contains("CHECK constraint failed")) {
            return new ValidationException("The database rejected the value. Check dates, prices and limits.");
        }
        return new DatabaseException("Database operation failed.", e);
    }

    protected static Integer getInteger(ResultSet rs, String column) throws SQLException {
        int value = rs.getInt(column);
        return rs.wasNull() ? null : value;
    }

    protected static void setInteger(PreparedStatement ps, int index, Integer value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.INTEGER);
        } else {
            ps.setInt(index, value);
        }
    }
}
