package com.onlinebank.dao;

import com.onlinebank.model.Account;
import com.onlinebank.util.DatabaseManager;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AccountDAO {
    private static final SecureRandom RANDOM = new SecureRandom();

    public Account findByUserId(long userId) throws SQLException {
        String sql = "SELECT id, account_number, user_id, balance FROM accounts WHERE user_id = ?";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) return null;
                return map(result);
            }
        }
    }

    public Account findByAccountNumber(String accountNumber) throws SQLException {
        String sql = "SELECT id, account_number, user_id, balance FROM accounts WHERE account_number = ?";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, accountNumber.trim());
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) return null;
                return map(result);
            }
        }
    }

    public Account findById(long accountId) throws SQLException {
        String sql = "SELECT id, account_number, user_id, balance FROM accounts WHERE id = ?";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, accountId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) return null;
                return map(result);
            }
        }
    }

    public String generateUniqueAccountNumber(Connection connection) throws SQLException {
        while (true) {
            long number = 1000000000L + RANDOM.nextLong(9000000000L);
            String candidate = Long.toString(number);
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT 1 FROM accounts WHERE account_number = ?")) {
                statement.setString(1, candidate);
                try (ResultSet result = statement.executeQuery()) {
                    if (!result.next()) return candidate;
                }
            }
        }
    }

    private Account map(ResultSet result) throws SQLException {
        return new Account(result.getLong("id"), result.getString("account_number"),
                result.getLong("user_id"), result.getBigDecimal("balance"));
    }
}
