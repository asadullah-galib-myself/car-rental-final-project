package com.carrental.repository;

import com.carrental.interfaces.IUserRepository;
import com.carrental.model.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** SQLite implementation of the user repository. */
public class UserRepository extends JdbcRepository implements IUserRepository {
    private static final String SELECT =
            "SELECT id, first_name, last_name, username, password_hash, role, email, phone FROM users";

    private User map(ResultSet rs) throws SQLException {
        String first = rs.getString("first_name");
        String last = rs.getString("last_name");
        String email = rs.getString("email");
        String phone = rs.getString("phone");
        User user = switch (Role.valueOf(rs.getString("role"))) {
            case ADMIN -> new Administrator(first, last, email, phone);
            case MANAGER -> new Manager(first, last, email, phone);
            case CUSTOMER -> new Customer(first, last, email, phone);
        };
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        return user;
    }

    @Override
    public Optional<User> findById(int id) {
        return queryOne(SELECT + " WHERE id = ?", ps -> ps.setInt(1, id), this::map);
    }

    @Override
    public List<User> findAll() {
        return query(SELECT + " ORDER BY id", NO_PARAMS, this::map);
    }

    @Override
    public User add(User user) {
        int id = insert("INSERT INTO users (first_name, last_name, username, password_hash, role, email, phone) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)", ps -> {
            ps.setString(1, user.getFirstName());
            ps.setString(2, user.getLastName());
            ps.setString(3, user.getUsername());
            ps.setString(4, user.getPasswordHash());
            ps.setString(5, user.getRole().name());
            ps.setString(6, user.getEmail());
            ps.setString(7, user.getPhone());
        });
        user.setId(id);
        return user;
    }

    @Override
    public void update(User user) {
        execute("UPDATE users SET first_name = ?, last_name = ?, username = ?, email = ?, phone = ? WHERE id = ?",
                ps -> {
                    ps.setString(1, user.getFirstName());
                    ps.setString(2, user.getLastName());
                    ps.setString(3, user.getUsername());
                    ps.setString(4, user.getEmail());
                    ps.setString(5, user.getPhone());
                    ps.setInt(6, user.getId());
                });
    }

    @Override
    public void delete(int id) {
        execute("DELETE FROM users WHERE id = ?", ps -> ps.setInt(1, id));
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return queryOne(SELECT + " WHERE username = ?", ps -> ps.setString(1, username), this::map);
    }

    @Override
    public boolean usernameExists(String username) {
        return findByUsername(username).isPresent();
    }

    @Override
    public List<User> search(String text, Role role) {
        StringBuilder sql = new StringBuilder(SELECT + " WHERE 1 = 1");
        List<Object> params = new ArrayList<>();
        if (text != null && !text.isBlank()) {
            sql.append(" AND (first_name || ' ' || last_name LIKE ? OR username LIKE ? OR IFNULL(email, '') LIKE ?)");
            String like = "%" + text.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (role != null) {
            sql.append(" AND role = ?");
            params.add(role.name());
        }
        sql.append(" ORDER BY id");
        return query(sql.toString(), bindAll(params), this::map);
    }

    @Override
    public String getPasswordHash(int userId) {
        return queryOne("SELECT password_hash FROM users WHERE id = ?",
                ps -> ps.setInt(1, userId), rs -> rs.getString(1)).orElse("");
    }

    @Override
    public void updatePasswordHash(int userId, String passwordHash) {
        execute("UPDATE users SET password_hash = ? WHERE id = ?", ps -> {
            ps.setString(1, passwordHash);
            ps.setInt(2, userId);
        });
    }
}
