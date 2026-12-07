package com.hostel.service;

import com.hostel.model.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.ResultSet;
import java.sql.SQLException;

@Service
public class UserService {

    private final JdbcTemplate jdbcTemplate;
    private final boolean databaseEnabled;

    public UserService(
            JdbcTemplate jdbcTemplate,
            @Value("${app.database.enabled:false}") boolean databaseEnabled) {

        this.jdbcTemplate = jdbcTemplate;
        this.databaseEnabled = databaseEnabled;
    }

    public boolean registerUser(User user) {

        if (user == null) {
            return false;
        }

        String username = user.getUsername();
        String email = user.getEmail();
        String password = user.getPassword();

        if (username == null || username.isBlank()
                || email == null || email.isBlank()
                || password == null || password.isBlank()) {
            return false;
        }

        if (!databaseEnabled) {
            return false;
        }

        if (emailExists(email)) {
            return false;
        }

        if (usernameExists(username)) {
            return false;
        }

        try {
            int inserted = jdbcTemplate.update(
                    """
                    INSERT INTO student
                    (full_name, email, phone, username, password)
                    VALUES (?, ?, ?, ?, ?)
                    """,
                    user.getName(),
                    email.trim(),
                    user.getPhone(),
                    username.trim(),
                    password
            );

            if (inserted == 1) {

                Long studentId = jdbcTemplate.queryForObject(
                        "SELECT student_id FROM student WHERE username = ?",
                        Long.class,
                        username.trim()
                );

                user.setUserId(studentId);
                user.setRole("Student");

                return true;
            }

        } catch (Exception e) {
            System.out.println("Registration error: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    public User loginUser(String login, String password) {

        if (login == null || password == null
                || login.isBlank() || password.isBlank()) {
            return null;
        }

        if (!databaseEnabled) {
            System.out.println("Database is disabled.");
            return null;
        }

        try {
            String loginValue = login.trim();

            return jdbcTemplate.query(
                    """
                    SELECT student_id,
                           full_name,
                           email,
                           phone,
                           username,
                           password
                    FROM student
                    WHERE (username = ?
                           OR email = ?
                           OR phone = ?)
                      AND password = ?
                    """,
                    this::mapUser,
                    loginValue,
                    loginValue,
                    loginValue,
                    password
            ).stream().findFirst().orElse(null);

        } catch (Exception e) {
            System.out.println("Login error: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    public boolean emailExists(String email) {

        if (!databaseEnabled || email == null || email.isBlank()) {
            return false;
        }

        try {
            Long count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM student WHERE email = ?",
                    Long.class,
                    email.trim()
            );

            return count != null && count > 0;

        } catch (Exception e) {
            System.out.println("Email check error: " + e.getMessage());
            return false;
        }
    }

    public boolean usernameExists(String username) {

        if (!databaseEnabled || username == null || username.isBlank()) {
            return false;
        }

        try {
            Long count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM student WHERE username = ?",
                    Long.class,
                    username.trim()
            );

            return count != null && count > 0;

        } catch (Exception e) {
            System.out.println("Username check error: " + e.getMessage());
            return false;
        }
    }

    private User mapUser(ResultSet resultSet, int rowNumber)
            throws SQLException {

        User user = new User();

        user.setUserId(resultSet.getLong("student_id"));
        user.setName(resultSet.getString("full_name"));
        user.setEmail(resultSet.getString("email"));
        user.setPhone(resultSet.getString("phone"));
        user.setUsername(resultSet.getString("username"));
        user.setPassword(resultSet.getString("password"));
        user.setRole("Student");

        return user;
    }
}