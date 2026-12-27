package com.onlinebank.service;

import com.onlinebank.model.Account;
import com.onlinebank.model.TransactionRecord;
import com.onlinebank.util.DatabaseManager;
import com.onlinebank.dao.AccountDAO;
import com.onlinebank.dao.TransactionDAO;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

public class BankingService {
    private final AccountDAO accountDAO = new AccountDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();

    public Account getAccount(long userId) throws SQLException {
        return accountDAO.findByUserId(userId);
    }

    public List<TransactionRecord> getHistory(long accountId) throws SQLException {
        return transactionDAO.findByAccountId(accountId);
    }

    public void deposit(long accountId, BigDecimal amount) throws SQLException {
        validateAmount(amount);
        executeBalanceChange(accountId, amount, "DEPOSIT", "Cash deposit");
    }

    public void withdraw(long accountId, BigDecimal amount) throws SQLException {
        validateAmount(amount);
        try (Connection connection = DatabaseManager.getConnection()) {
            connection.setAutoCommit(false);
            try {
                BigDecimal balance = lockBalance(connection, accountId);
                if (balance.compareTo(amount) < 0) {
                    throw new IllegalArgumentException("Insufficient balance");
                }
                updateBalance(connection, accountId, balance.subtract(amount));
                insertTransaction(connection, accountId, null, "WITHDRAWAL", amount,
                        "Cash withdrawal");
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public void transfer(long fromAccountId, String destinationNumber, BigDecimal amount) throws SQLException {
        validateAmount(amount);
        if (destinationNumber == null || !destinationNumber.matches("\\d{10}")) {
            throw new IllegalArgumentException("Destination account number must be 10 digits");
        }

        try (Connection connection = DatabaseManager.getConnection()) {
            connection.setAutoCommit(false);
            try {
                Account destination = findDestination(connection, destinationNumber);
                if (destination == null) {
                    throw new IllegalArgumentException("Destination account not found");
                }
                if (destination.getId() == fromAccountId) {
                    throw new IllegalArgumentException("Cannot transfer to the same account");
                }

                BigDecimal sourceBalance = lockBalance(connection, fromAccountId);
                if (sourceBalance.compareTo(amount) < 0) {
                    throw new IllegalArgumentException("Insufficient balance");
                }
                BigDecimal destinationBalance = lockBalance(connection, destination.getId());

                updateBalance(connection, fromAccountId, sourceBalance.subtract(amount));
                updateBalance(connection, destination.getId(), destinationBalance.add(amount));

                insertTransaction(connection, fromAccountId, destination.getId(),
                        "TRANSFER_OUT", amount, "Transfer to " + destinationNumber);
                insertTransaction(connection, destination.getId(), fromAccountId,
                        "TRANSFER_IN", amount, "Transfer received");
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    private void executeBalanceChange(long accountId, BigDecimal amount, String type, String description)
            throws SQLException {
        try (Connection connection = DatabaseManager.getConnection()) {
            connection.setAutoCommit(false);
            try {
                BigDecimal balance = lockBalance(connection, accountId);
                updateBalance(connection, accountId, balance.add(amount));
                insertTransaction(connection, accountId, null, type, amount, description);
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        if (amount.scale() > 2) {
            throw new IllegalArgumentException("Amount may have at most 2 decimal places");
        }
    }

    private BigDecimal lockBalance(Connection connection, long accountId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT balance FROM accounts WHERE id = ? FOR UPDATE")) {
            statement.setLong(1, accountId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) throw new SQLException("Account not found");
                return result.getBigDecimal("balance");
            }
        }
    }

    private void updateBalance(Connection connection, long accountId, BigDecimal balance)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE accounts SET balance = ? WHERE id = ?")) {
            statement.setBigDecimal(1, balance);
            statement.setLong(2, accountId);
            statement.executeUpdate();
        }
    }

    private Account findDestination(Connection connection, String accountNumber) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT id, account_number, user_id, balance FROM accounts WHERE account_number = ?")) {
            statement.setString(1, accountNumber);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) return null;
                return new Account(result.getLong("id"), result.getString("account_number"),
                        result.getLong("user_id"), result.getBigDecimal("balance"));
            }
        }
    }

    private void insertTransaction(Connection connection, long accountId, Long relatedAccountId,
                                   String type, BigDecimal amount, String description) throws SQLException {
        String id = "TXN-" + UUID.randomUUID().toString().replace("-", "").substring(0, 20).toUpperCase();
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO transactions(id, account_id, related_account_id, transaction_type, amount, description) "
                        + "VALUES (?, ?, ?, ?, ?, ?)")) {
            statement.setString(1, id);
            statement.setLong(2, accountId);
            if (relatedAccountId == null) statement.setNull(3, java.sql.Types.BIGINT);
            else statement.setLong(3, relatedAccountId);
            statement.setString(4, type);
            statement.setBigDecimal(5, amount);
            statement.setString(6, description);
            statement.executeUpdate();
        }
    }
}
