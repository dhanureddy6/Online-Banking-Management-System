package com.onlinebank.ui;

import com.onlinebank.model.Account;
import com.onlinebank.model.TransactionRecord;
import com.onlinebank.model.User;
import com.onlinebank.service.BankingService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DashboardFrame extends JFrame {
    private final User user;
    private final BankingService bankingService = new BankingService();
    private Account account;

    private final JLabel accountNumberLabel = new JLabel("-");
    private final JLabel holderLabel = new JLabel("-");
    private final JLabel balanceLabel = new JLabel("₹0.00");
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Date", "Transaction ID", "Type", "Amount", "Description"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public DashboardFrame(User user) {
        super("BlueBank - Banking Dashboard");
        this.user = user;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setResizable(true);
        setContentPane(createLayout());
        refresh();
    }

    private JPanel createLayout() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BACKGROUND);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        JLabel bankName = new JLabel("BlueBank");
        bankName.setFont(new Font("Segoe UI", Font.BOLD, 22));
        bankName.setForeground(Color.WHITE);
        header.add(bankName, BorderLayout.WEST);

        JButton logout = UITheme.button("Logout");
        logout.setBackground(UITheme.PRIMARY_DARK);
        logout.addActionListener(e -> logout());
        header.add(logout, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new GridLayout(5, 1, 8, 8));
        sidebar.setBackground(Color.WHITE);
        sidebar.setBorder(BorderFactory.createEmptyBorder(18, 12, 18, 12));
        sidebar.setPreferredSize(new Dimension(180, 0));

        sidebar.add(sidebarButton("Dashboard", true));
        JButton deposit = sidebarButton("Deposit", false);
        deposit.addActionListener(e -> depositMoney());
        sidebar.add(deposit);
        JButton withdraw = sidebarButton("Withdraw", false);
        withdraw.addActionListener(e -> withdrawMoney());
        sidebar.add(withdraw);
        JButton transfer = sidebarButton("Transfer", false);
        transfer.addActionListener(e -> transferMoney());
        sidebar.add(transfer);
        JButton refresh = sidebarButton("Refresh", false);
        refresh.addActionListener(e -> refresh());
        sidebar.add(refresh);
        root.add(sidebar, BorderLayout.WEST);

        JPanel content = new JPanel(new BorderLayout(16, 16));
        content.setBackground(UITheme.BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel summary = new JPanel(new GridLayout(1, 3, 14, 0));
        summary.setOpaque(false);
        summary.add(infoCard("Account holder", holderLabel));
        summary.add(infoCard("Account number", accountNumberLabel));
        summary.add(balanceCard());
        content.add(summary, BorderLayout.NORTH);

        JPanel historyCard = UITheme.card();
        historyCard.setLayout(new BorderLayout(8, 8));
        JLabel historyTitle = new JLabel("Recent transactions");
        historyTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        historyTitle.setForeground(UITheme.TEXT);
        historyCard.add(historyTitle, BorderLayout.NORTH);

        JTable table = new JTable(tableModel);
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getColumnModel().getColumn(0).setPreferredWidth(150);
        table.getColumnModel().getColumn(1).setPreferredWidth(220);
        table.getColumnModel().getColumn(2).setPreferredWidth(110);
        JScrollPane scrollPane = new JScrollPane(table);
        historyCard.add(scrollPane, BorderLayout.CENTER);
        content.add(historyCard, BorderLayout.CENTER);

        root.add(content, BorderLayout.CENTER);
        return root;
    }

    private JButton sidebarButton(String text, boolean active) {
        JButton button = UITheme.button(text);
        button.setBackground(active ? UITheme.PRIMARY : new Color(232, 239, 246));
        button.setForeground(active ? Color.WHITE : UITheme.TEXT);
        button.setHorizontalAlignment(JButton.LEFT);
        return button;
    }

    private JPanel infoCard(String title, JLabel value) {
        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout(5, 8));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(UITheme.MUTED);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        value.setForeground(UITheme.TEXT);
        value.setFont(new Font("Segoe UI", Font.BOLD, 17));
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    private JPanel balanceCard() {
        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout(5, 8));
        JLabel title = new JLabel("Available balance");
        title.setForeground(UITheme.MUTED);
        title.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        balanceLabel.setForeground(UITheme.PRIMARY);
        balanceLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        card.add(title, BorderLayout.NORTH);
        card.add(balanceLabel, BorderLayout.CENTER);
        return card;
    }

    private void refresh() {
        try {
            account = bankingService.getAccount(user.getId());
            if (account == null) {
                throw new SQLException("Account not found");
            }
            holderLabel.setText(user.getFullName());
            accountNumberLabel.setText(account.getAccountNumber());
            balanceLabel.setText("Rs " + account.getBalance().setScale(2).toPlainString());

            tableModel.setRowCount(0);
            List<TransactionRecord> records = bankingService.getHistory(account.getId());
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");
            for (TransactionRecord record : records) {
                String date = record.getCreatedAt() == null ? "-" : record.getCreatedAt().format(formatter);
                String sign = record.getType().equals("DEPOSIT") || record.getType().equals("TRANSFER_IN")
                        ? "+" : "-";
                tableModel.addRow(new Object[]{
                        date,
                        record.getId(),
                        record.getType().replace("_", " "),
                        sign + "Rs " + record.getAmount().setScale(2).toPlainString(),
                        record.getDescription()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Unable to refresh account: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void depositMoney() {
        BigDecimal amount = askAmount("Deposit Money", "Enter deposit amount:");
        if (amount == null) return;
        try {
            bankingService.deposit(account.getId(), amount);
            refresh();
            JOptionPane.showMessageDialog(this, "Deposit successful.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            showOperationError(e);
        }
    }

    private void withdrawMoney() {
        BigDecimal amount = askAmount("Withdraw Money", "Enter withdrawal amount:");
        if (amount == null) return;
        try {
            bankingService.withdraw(account.getId(), amount);
            refresh();
            JOptionPane.showMessageDialog(this, "Withdrawal successful.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            showOperationError(e);
        }
    }

    private void transferMoney() {
        JTextField destinationField = new JTextField();
        JTextField amountField = new JTextField();
        JPanel panel = new JPanel(new GridLayout(4, 1, 8, 8));
        panel.add(new JLabel("Destination 10-digit account number"));
        panel.add(destinationField);
        panel.add(new JLabel("Amount"));
        panel.add(amountField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Fund Transfer",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        try {
            BigDecimal amount = parseAmount(amountField.getText());
            bankingService.transfer(account.getId(), destinationField.getText().trim(), amount);
            refresh();
            JOptionPane.showMessageDialog(this, "Fund transfer successful.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            showOperationError(e);
        }
    }

    private BigDecimal askAmount(String title, String prompt) {
        String input = JOptionPane.showInputDialog(this, prompt, title,
                JOptionPane.QUESTION_MESSAGE);
        if (input == null) return null;
        try {
            return parseAmount(input);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Invalid Amount", JOptionPane.WARNING_MESSAGE);
            return null;
        }
    }

    private BigDecimal parseAmount(String input) {
        if (input == null || input.trim().isEmpty()) {
            throw new IllegalArgumentException("Amount is required");
        }
        try {
            BigDecimal amount = new BigDecimal(input.trim());
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Amount must be greater than zero");
            }
            if (amount.scale() > 2) {
                throw new IllegalArgumentException("Amount may have at most 2 decimal places");
            }
            return amount;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Enter a valid numeric amount");
        }
    }

    private void showOperationError(Exception e) {
        String message = e.getMessage() == null ? "The operation could not be completed." : e.getMessage();
        JOptionPane.showMessageDialog(this, message,
                "Transaction Error", JOptionPane.ERROR_MESSAGE);
    }

    private void logout() {
        int result = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?", "Logout",
                JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION) {
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
}
