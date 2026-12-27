package com.onlinebank.dao;

import com.onlinebank.model.TransactionRecord;
import com.onlinebank.util.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {
    public List<TransactionRecord> findByAccountId(long accountId) throws SQLException {
        String sql = "SELECT id, transaction_type, amount, description, created_at "
                + "FROM transactions WHERE account_id = ? ORDER BY created_at DESC";
        List<TransactionRecord> records = new ArrayList<>();
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, accountId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    Timestamp timestamp = result.getTimestamp("created_at");
                    records.add(new TransactionRecord(
                            result.getString("id"),
                            result.getString("transaction_type"),
                            result.getBigDecimal("amount"),
                            result.getString("description"),
                            timestamp == null ? null : timestamp.toLocalDateTime()));
                }
            }
        }
        return records;
    }
}
