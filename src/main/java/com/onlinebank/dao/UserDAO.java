package com.onlinebank.dao;

import com.onlinebank.model.User;
import com.onlinebank.util.DatabaseManager;
import com.onlinebank.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class UserDAO {
    public User authenticate(String username, String password) throws SQLException {
        String sql = "SELECT id, full_name, username, email, password_hash, password_salt "
                + "FROM users WHERE username = ?";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username.trim());
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) return null;

                String expectedHash = result.getString("password_hash");
                String salt = result.getString("password_salt");
                if (!PasswordUtil.hash(password, salt).equals(expectedHash)) return null;

                return new User(result.getLong("id"), result.getString("full_name"),
                        result.getString("username"), result.getString("email"));
            }
        }
    }

    public User register(String fullName, String username, String email, String password) throws SQLException {
        String salt = PasswordUtil.generateSalt();
        String hash = PasswordUtil.hash(password, salt);

        try (Connection connection = DatabaseManager.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement userStatement = connection.prepareStatement(
                    "INSERT INTO users(full_name, username, email, password_hash, password_salt) VALUES (?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement accountStatement = connection.prepareStatement(
                         "INSERT INTO accounts(account_number, user_id, balance) VALUES (?, ?, 10000.00)",
                         Statement.RETURN_GENERATED_KEYS)) {

                userStatement.setString(1, fullName.trim());
                userStatement.setString(2, username.trim());
                userStatement.setString(3, email.trim().toLowerCase());
                userStatement.setString(4, hash);
                userStatement.setString(5, salt);
                userStatement.executeUpdate();

                long userId;
                try (ResultSet keys = userStatement.getGeneratedKeys()) {
                    if (!keys.next()) throw new SQLException("Unable to create user");
                    userId = keys.getLong(1);
                }

                String accountNumber = new AccountDAO().generateUniqueAccountNumber(connection);
                accountStatement.setString(1, accountNumber);
                accountStatement.setLong(2, userId);
                accountStatement.executeUpdate();
                connection.commit();

                return new User(userId, fullName.trim(), username.trim(), email.trim().toLowerCase());
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }
}
