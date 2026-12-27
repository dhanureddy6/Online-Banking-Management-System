import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.geom.RoundRectangle2D;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class OnlineBankingSystem extends JFrame {
    private static final Color PRIMARY = new Color(78, 69, 190);
    private static final Color PRIMARY_DARK = new Color(55, 45, 145);
    private static final Color BLUE = new Color(44, 123, 229);
    private static final Color PURPLE = new Color(139, 92, 246);
    private static final Color SIDEBAR = new Color(35, 42, 92);
    private static final Color BACKGROUND = new Color(244, 247, 252);
    private static final Color CARD = Color.WHITE;
    private static final Color TEXT = new Color(38, 47, 73);
    private static final Color MUTED = new Color(119, 130, 155);
    private static final Color SUCCESS = new Color(34, 166, 112);
    private static final Color DANGER = new Color(226, 78, 92);
    private static final Color WARNING = new Color(241, 166, 52);

    private final NumberFormat currencyFormat =
            NumberFormat.getCurrencyInstance(Locale.US);
    private final DateTimeFormatter dateFormat =
            DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");

    private BigDecimal balance = new BigDecimal("12500.75");
    private BigDecimal totalDeposits = new BigDecimal("15000.00");
    private BigDecimal totalWithdrawals = new BigDecimal("2499.25");
    private final String accountNumber = "7421 8890 4512";
    private final String accountHolder = "Alex Morgan";

    private CardLayout contentLayout;
    private JPanel contentPanel;
    private JLabel balanceLabel;
    private JLabel depositsLabel;
    private JLabel withdrawalsLabel;
    private JLabel welcomeLabel;
    private DefaultTableModel transactionTableModel;
    private JTable transactionTable;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // The application will use Swing's default look and feel.
            }
            new OnlineBankingSystem().showLogin();
        });
    }

    private OnlineBankingSystem() {
        setTitle("Online Banking Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(960, 600));
        setLocationRelativeTo(null);
    }

    private void showLogin() {
        getContentPane().removeAll();
        setSize(940, 600);
        setResizable(false);

        JPanel root = new GradientPanel(
                new Color(238, 246, 255),
                new Color(224, 216, 255));
        root.setLayout(new GridBagLayout());

        JPanel loginCard = new RoundedPanel(28, Color.WHITE);
        loginCard.setPreferredSize(new Dimension(820, 500));
        loginCard.setLayout(new GridLayout(1, 2));

        JPanel branding = new GradientPanel(PRIMARY_DARK, PURPLE);
        branding.setLayout(new GridBagLayout());
        branding.setBorder(new EmptyBorder(40, 40, 40, 40));

        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));

        JLabel bankIcon = new JLabel("B");
        bankIcon.setFont(new Font("Segoe UI", Font.BOLD, 34));
        bankIcon.setForeground(Color.WHITE);
        bankIcon.setOpaque(true);
        bankIcon.setBackground(new Color(255, 255, 255, 55));
        bankIcon.setPreferredSize(new Dimension(64, 64));
        bankIcon.setMinimumSize(new Dimension(64, 64));
        bankIcon.setMaximumSize(new Dimension(64, 64));
        bankIcon.setHorizontalAlignment(SwingConstants.CENTER);
        bankIcon.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel bankName = new JLabel("BlueVault");
        bankName.setFont(new Font("Segoe UI", Font.BOLD, 31));
        bankName.setForeground(Color.WHITE);
        bankName.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel tagline = new JLabel("<html><body>Banking that moves<br>at the speed of you.</body></html>");
        tagline.setFont(new Font("Segoe UI", Font.PLAIN, 17));
        tagline.setForeground(new Color(230, 234, 255));
        tagline.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel security = new JLabel("SECURE  |  FAST  |  RELIABLE");
        security.setFont(new Font("Segoe UI", Font.BOLD, 11));
        security.setForeground(new Color(205, 211, 255));
        security.setAlignmentX(Component.LEFT_ALIGNMENT);

        brandText.add(bankIcon);
        brandText.add(Box.createVerticalStrut(18));
        brandText.add(bankName);
        brandText.add(Box.createVerticalStrut(12));
        brandText.add(tagline);
        brandText.add(Box.createVerticalStrut(35));
        brandText.add(security);
        branding.add(brandText);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new GridBagLayout());
        form.setBorder(new EmptyBorder(35, 45, 35, 45));

        JPanel formInner = new JPanel();
        formInner.setOpaque(false);
        formInner.setLayout(new BoxLayout(formInner, BoxLayout.Y_AXIS));

        JLabel welcome = new JLabel("Welcome back");
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 28));
        welcome.setForeground(TEXT);
        welcome.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel signIn = new JLabel("Sign in to your banking account");
        signIn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        signIn.setForeground(MUTED);
        signIn.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel userLabel = new JLabel("Username");
        styleFieldLabel(userLabel);
        JTextField username = createTextField();
        username.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));

        JLabel passLabel = new JLabel("Password");
        styleFieldLabel(passLabel);
        JPasswordField password = createPasswordField();
        password.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));

        JButton loginButton = createButton("Sign In", PRIMARY);
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel demo = new JLabel("Demo: admin / 1234");
        demo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        demo.setForeground(MUTED);
        demo.setAlignmentX(Component.LEFT_ALIGNMENT);

        formInner.add(welcome);
        formInner.add(Box.createVerticalStrut(5));
        formInner.add(signIn);
        formInner.add(Box.createVerticalStrut(28));
        formInner.add(userLabel);
        formInner.add(Box.createVerticalStrut(7));
        formInner.add(username);
        formInner.add(Box.createVerticalStrut(16));
        formInner.add(passLabel);
        formInner.add(Box.createVerticalStrut(7));
        formInner.add(password);
        formInner.add(Box.createVerticalStrut(22));
        formInner.add(loginButton);
        formInner.add(Box.createVerticalStrut(12));
        formInner.add(demo);
        form.add(formInner);

        loginCard.add(branding);
        loginCard.add(form);
        root.add(loginCard);

        setContentPane(root);

        loginButton.addActionListener(e ->
                attemptLogin(username.getText().trim(), new String(password.getPassword())));
        password.addActionListener(e ->
                attemptLogin(username.getText().trim(), new String(password.getPassword())));

        revalidate();
        repaint();
        setVisible(true);
        SwingUtilities.invokeLater(username::requestFocusInWindow);
    }

    private void attemptLogin(String username, String password) {
        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter both username and password.");
            return;
        }
        if ("admin".equals(username) && "1234".equals(password)) {
            showDashboard();
        } else {
            showError("Invalid username or password.");
        }
    }

    private void showDashboard() {
        setResizable(true);
        setSize(1180, 720);
        setMinimumSize(new Dimension(960, 600));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BACKGROUND);

        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(220, 720));
        sidebar.setBackground(SIDEBAR);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(28, 18, 20, 18));

        JLabel logo = new JLabel("  BLUEVAULT");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 17));
        logo.setForeground(Color.WHITE);
        logo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(18));

        sidebar.add(createNavButton("Dashboard", "DASHBOARD"));
        sidebar.add(createNavButton("My Account", "ACCOUNT"));
        sidebar.add(createNavButton("Deposit", "DEPOSIT"));
        sidebar.add(createNavButton("Withdraw", "WITHDRAW"));
        sidebar.add(createNavButton("Transfer Money", "TRANSFER"));
        sidebar.add(createNavButton("Transaction History", "HISTORY"));
        sidebar.add(Box.createVerticalGlue());

        JButton logout = createNavButton("Logout", "LOGOUT");
        logout.setForeground(new Color(255, 190, 190));
        sidebar.add(logout);

        contentLayout = new CardLayout();
        contentPanel = new JPanel(contentLayout);
        contentPanel.setOpaque(false);
        contentPanel.setBorder(new EmptyBorder(25, 28, 25, 28));
        contentPanel.add(createDashboardPage(), "DASHBOARD");
        contentPanel.add(createAccountPage(), "ACCOUNT");
        contentPanel.add(createDepositPage(), "DEPOSIT");
        contentPanel.add(createWithdrawPage(), "WITHDRAW");
        contentPanel.add(createTransferPage(), "TRANSFER");
        contentPanel.add(createHistoryPage(), "HISTORY");

        root.add(sidebar, BorderLayout.WEST);
        root.add(contentPanel, BorderLayout.CENTER);
        setContentPane(root);
        revalidate();
        repaint();
    }

    private JButton createNavButton(String text, String cardName) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(new Color(218, 223, 242));
        button.setBackground(SIDEBAR);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(new EmptyBorder(10, 14, 10, 10));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.addActionListener(e -> {
            if ("LOGOUT".equals(cardName)) {
                int choice = JOptionPane.showConfirmDialog(
                        this, "Are you sure you want to logout?",
                        "Logout", JOptionPane.YES_NO_OPTION);
                if (choice == JOptionPane.YES_OPTION) {
                    showLogin();
                }
            } else {
                contentLayout.show(contentPanel, cardName);
            }
        });
        return button;
    }

    private JPanel createDashboardPage() {
        JPanel page = new JPanel(new BorderLayout(0, 20));
        page.setOpaque(false);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        welcomeLabel = new JLabel("Welcome back, " + accountHolder);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 27));
        welcomeLabel.setForeground(TEXT);
        JLabel subtitle = new JLabel("Here is your financial overview");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(MUTED);
        JPanel headerText = new JPanel();
        headerText.setOpaque(false);
        headerText.setLayout(new BoxLayout(headerText, BoxLayout.Y_AXIS));
        headerText.add(welcomeLabel);
        headerText.add(subtitle);
        header.add(headerText, BorderLayout.WEST);
        JLabel status = new JLabel("  Demo Account  ");
        status.setFont(new Font("Segoe UI", Font.BOLD, 12));
        status.setForeground(SUCCESS);
        status.setOpaque(true);
        status.setBackground(new Color(220, 246, 235));
        status.setBorder(new EmptyBorder(8, 10, 8, 10));
        header.add(status, BorderLayout.EAST);

        JPanel cards = new JPanel(new GridLayout(1, 3, 16, 0));
        cards.setOpaque(false);
        balanceLabel = new JLabel(currencyFormat.format(balance));
        depositsLabel = new JLabel(currencyFormat.format(totalDeposits));
        withdrawalsLabel = new JLabel(currencyFormat.format(totalWithdrawals));
        cards.add(createStatCard("Total Balance", balanceLabel, BLUE, "$"));
        cards.add(createStatCard("Total Deposits", depositsLabel, SUCCESS, "+"));
        cards.add(createStatCard("Total Withdrawals", withdrawalsLabel, DANGER, "-"));

        JPanel accountStrip = new RoundedPanel(16, CARD);
        accountStrip.setLayout(new BorderLayout());
        accountStrip.setBorder(new EmptyBorder(14, 18, 14, 18));
        JLabel accountTitle = new JLabel("Account Number");
        accountTitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        accountTitle.setForeground(MUTED);
        JLabel accountValue = new JLabel(accountNumber);
        accountValue.setFont(new Font("Segoe UI", Font.BOLD, 18));
        accountValue.setForeground(TEXT);
        JPanel accountText = new JPanel();
        accountText.setOpaque(false);
        accountText.setLayout(new BoxLayout(accountText, BoxLayout.Y_AXIS));
        accountText.add(accountTitle);
        accountText.add(Box.createVerticalStrut(3));
        accountText.add(accountValue);
        accountStrip.add(accountText, BorderLayout.WEST);
        JLabel accountType = new JLabel("SAVINGS");
        accountType.setFont(new Font("Segoe UI", Font.BOLD, 12));
        accountType.setForeground(PRIMARY);
        accountStrip.add(accountType, BorderLayout.EAST);

        JPanel top = new JPanel(new BorderLayout(0, 16));
        top.setOpaque(false);
        top.add(header, BorderLayout.NORTH);
        top.add(cards, BorderLayout.CENTER);

        JPanel recentPanel = new JPanel(new BorderLayout(0, 8));
        recentPanel.setOpaque(false);
        JLabel recentTitle = new JLabel("Recent Transactions");
        recentTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        recentTitle.setForeground(TEXT);
        recentPanel.add(recentTitle, BorderLayout.NORTH);
        recentPanel.add(createTransactionTable(false), BorderLayout.CENTER);

        JPanel middle = new JPanel(new BorderLayout(0, 14));
        middle.setOpaque(false);
        middle.add(top, BorderLayout.NORTH);
        middle.add(accountStrip, BorderLayout.CENTER);

        page.add(middle, BorderLayout.NORTH);
        page.add(recentPanel, BorderLayout.CENTER);
        return page;
    }

    private JPanel createStatCard(String title, JLabel valueLabel,
                                  Color accent, String symbol) {
        RoundedPanel card = new RoundedPanel(18, CARD);
        card.setLayout(new BorderLayout(12, 8));
        card.setBorder(new EmptyBorder(17, 18, 17, 18));

        JLabel icon = new JLabel(symbol);
        icon.setFont(new Font("Segoe UI", Font.BOLD, 20));
        icon.setForeground(Color.WHITE);
        icon.setHorizontalAlignment(SwingConstants.CENTER);
        icon.setOpaque(true);
        icon.setBackground(accent);
        icon.setPreferredSize(new Dimension(44, 44));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        titleLabel.setForeground(MUTED);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        valueLabel.setForeground(TEXT);
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(titleLabel);
        text.add(Box.createVerticalStrut(4));
        text.add(valueLabel);

        card.add(icon, BorderLayout.WEST);
        card.add(text, BorderLayout.CENTER);
        return card;
    }

    private JPanel createAccountPage() {
        JPanel page = createSimplePage("My Account",
                "View your demo account details");
        RoundedPanel card = new RoundedPanel(20, CARD);
        card.setLayout(new GridBagLayout());
        card.setBorder(new EmptyBorder(30, 40, 30, 40));

        JPanel details = new JPanel(new GridLayout(5, 2, 20, 18));
        details.setOpaque(false);
        details.add(accountDetail("Account Holder", accountHolder));
        details.add(accountDetail("Account Number", accountNumber));
        details.add(accountDetail("Account Type", "Premium Savings"));
        details.add(accountDetail("Currency", "USD"));
        details.add(accountDetail("Available Balance", currencyFormat.format(balance)));
        details.add(accountDetail("Status", "Active"));

        card.add(details);
        page.add(card, BorderLayout.CENTER);
        return page;
    }

    private JPanel accountDetail(String label, String value) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        JLabel labelView = new JLabel(label);
        labelView.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        labelView.setForeground(MUTED);
        JLabel valueView = new JLabel(value);
        valueView.setFont(new Font("Segoe UI", Font.BOLD, 16));
        valueView.setForeground(TEXT);
        panel.add(labelView);
        panel.add(Box.createVerticalStrut(5));
        panel.add(valueView);
        return panel;
    }

    private JPanel createDepositPage() {
        return createTransactionPage(
                "Deposit", "DEPOSIT",
                "Add money to your account",
                "Enter Deposit Amount");
    }

    private JPanel createWithdrawPage() {
        return createTransactionPage(
                "Withdraw", "WITHDRAW",
                "Withdraw money from your account",
                "Enter Withdrawal Amount");
    }

    private JPanel createTransactionPage(String title, String type,
                                         String subtitle, String fieldTitle) {
        JPanel page = createSimplePage(title, subtitle);
        RoundedPanel card = new RoundedPanel(20, CARD);
        card.setPreferredSize(new Dimension(520, 300));
        card.setLayout(new GridBagLayout());
        card.setBorder(new EmptyBorder(28, 40, 28, 40));

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        JLabel label = new JLabel(fieldTitle);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(TEXT);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField amount = createTextField();
        amount.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        amount.setHorizontalAlignment(SwingConstants.LEFT);

        JButton action = createButton(
                "DEPOSIT".equals(type) ? "Confirm Deposit" : "Confirm Withdrawal",
                "DEPOSIT".equals(type) ? SUCCESS : DANGER);
        action.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        action.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel info = new JLabel("Available balance: " + currencyFormat.format(balance));
        info.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        info.setForeground(MUTED);
        info.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(label);
        form.add(Box.createVerticalStrut(8));
        form.add(amount);
        form.add(Box.createVerticalStrut(12));
        form.add(info);
        form.add(Box.createVerticalStrut(22));
        form.add(action);
        card.add(form);

        action.addActionListener(e -> {
            try {
                BigDecimal value = parseAmount(amount.getText());
                if ("DEPOSIT".equals(type)) {
                    balance = balance.add(value);
                    totalDeposits = totalDeposits.add(value);
                    addTransaction("Deposit", value, "Completed",
                            "Self-account deposit");
                    showSuccess("Deposit successful.");
                } else {
                    if (value.compareTo(balance) > 0) {
                        throw new IllegalArgumentException(
                                "Insufficient funds for this withdrawal.");
                    }
                    balance = balance.subtract(value);
                    totalWithdrawals = totalWithdrawals.add(value);
                    addTransaction("Withdrawal", value.negate(), "Completed",
                            "Cash withdrawal");
                    showSuccess("Withdrawal successful.");
                }
                amount.setText("");
                refreshData();
            } catch (NumberFormatException ex) {
                showError("Please enter a valid numeric amount.");
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        });

        page.add(card, BorderLayout.CENTER);
        return page;
    }

    private JPanel createTransferPage() {
        JPanel page = createSimplePage("Transfer Money",
                "Send demo funds to another account");
        RoundedPanel card = new RoundedPanel(20, CARD);
        card.setLayout(new GridBagLayout());
        card.setBorder(new EmptyBorder(24, 40, 24, 40));

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JLabel accountLabel = new JLabel("Recipient Account Number");
        accountLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        accountLabel.setForeground(TEXT);
        accountLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JTextField recipient = createTextField();
        recipient.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        JLabel amountLabel = new JLabel("Transfer Amount");
        amountLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        amountLabel.setForeground(TEXT);
        amountLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JTextField amount = createTextField();
        amount.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        JButton transfer = createButton("Send Transfer", PRIMARY);
        transfer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        transfer.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(accountLabel);
        form.add(Box.createVerticalStrut(7));
        form.add(recipient);
        form.add(Box.createVerticalStrut(14));
        form.add(amountLabel);
        form.add(Box.createVerticalStrut(7));
        form.add(amount);
        form.add(Box.createVerticalStrut(20));
        form.add(transfer);
        card.add(form);

        transfer.addActionListener(e -> {
            String recipientNumber = recipient.getText().trim();
            if (recipientNumber.isEmpty()) {
                showError("Please enter the recipient account number.");
                return;
            }
            try {
                BigDecimal value = parseAmount(amount.getText());
                if (value.compareTo(balance) > 0) {
                    throw new IllegalArgumentException(
                            "Insufficient funds for this transfer.");
                }
                balance = balance.subtract(value);
                totalWithdrawals = totalWithdrawals.add(value);
                addTransaction("Transfer", value.negate(), "Completed",
                        "To " + recipientNumber);
                showSuccess("Transfer of " + currencyFormat.format(value)
                        + " completed.");
                recipient.setText("");
                amount.setText("");
                refreshData();
            } catch (NumberFormatException ex) {
                showError("Please enter a valid numeric transfer amount.");
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        });

        page.add(card, BorderLayout.CENTER);
        return page;
    }

    private JPanel createHistoryPage() {
        JPanel page = createSimplePage("Transaction History",
                "View all account activity");
        JPanel tableCard = new RoundedPanel(18, CARD);
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(new EmptyBorder(12, 12, 12, 12));
        tableCard.add(createTransactionTable(true), BorderLayout.CENTER);
        page.add(tableCard, BorderLayout.CENTER);
        return page;
    }

    private JPanel createSimplePage(String titleText, String subtitleText) {
        JPanel page = new JPanel(new BorderLayout(0, 18));
        page.setOpaque(false);
        JLabel title = new JLabel(titleText);
        title.setFont(new Font("Segoe UI", Font.BOLD, 27));
        title.setForeground(TEXT);
        JLabel subtitle = new JLabel(subtitleText);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(MUTED);
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitle);
        page.add(header, BorderLayout.NORTH);
        return page;
    }

    private JScrollPane createTransactionTable(boolean fullHistory) {
        String[] columns = {"Date", "Description", "Type", "Amount", "Status"};
        if (transactionTableModel == null) {
            transactionTableModel = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            transactionTableModel.addRow(new Object[]{"26 Dec 2026, 10:42", "Salary credit", "Deposit",
                    "+$5,000.00", "Completed"});
            transactionTableModel.addRow(new Object[]{"24 Dec 2026, 18:15", "Grocery Store", "Withdrawal",
                    "-$149.25", "Completed"});
            transactionTableModel.addRow(new Object[]{"22 Dec 2026, 09:30", "Monthly rent", "Transfer",
                    "-$1,850.00", "Completed"});
            transactionTableModel.addRow(new Object[]{"20 Dec 2026, 14:10", "Interest payment", "Deposit",
                    "+$25.75", "Completed"});
        }

        transactionTable = new JTable(transactionTableModel);
        transactionTable.setRowHeight(44);
        transactionTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        transactionTable.setForeground(TEXT);
        transactionTable.setGridColor(new Color(232, 236, 242));
        transactionTable.setShowVerticalLines(false);
        transactionTable.setIntercellSpacing(new Dimension(0, 0));
        transactionTable.setSelectionBackground(new Color(235, 239, 255));

        JTableHeader header = transactionTable.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setForeground(MUTED);
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0,
                new Color(225, 230, 238)));
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 40));

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        transactionTable.getColumnModel().getColumn(2).setCellRenderer(center);
        transactionTable.getColumnModel().getColumn(4).setCellRenderer(center);

        JScrollPane scroll = new JScrollPane(transactionTable);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);
        return scroll;
    }

    private void addTransaction(String type, BigDecimal amount,
                                String status, String description) {
        if (transactionTableModel == null) {
            return;
        }
        String signedAmount = amount.compareTo(BigDecimal.ZERO) >= 0
                ? "+" + currencyFormat.format(amount)
                : "-" + currencyFormat.format(amount.abs());
        transactionTableModel.insertRow(0, new Object[]{
                LocalDateTime.now().format(dateFormat),
                description,
                type,
                signedAmount,
                status
        });
    }

    private void refreshData() {
        balanceLabel.setText(currencyFormat.format(balance));
        depositsLabel.setText(currencyFormat.format(totalDeposits));
        withdrawalsLabel.setText(currencyFormat.format(totalWithdrawals));
    }

    private BigDecimal parseAmount(String text) throws NumberFormatException,
            IllegalArgumentException {
        if (text == null || text.trim().isEmpty()) {
            throw new NumberFormatException("Amount is empty");
        }
        BigDecimal amount = new BigDecimal(text.trim())
                .setScale(2, RoundingMode.DOWN);
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Amount must be greater than zero.");
        }
        return amount;
    }

    private void styleFieldLabel(JLabel label) {
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(TEXT);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private JTextField createTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setForeground(TEXT);
        field.setBackground(new Color(248, 250, 253));
        field.setCaretColor(PRIMARY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 222, 233)),
                new EmptyBorder(8, 12, 8, 12)));
        return field;
    }

    private JPasswordField createPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setForeground(TEXT);
        field.setBackground(new Color(248, 250, 253));
        field.setCaretColor(PRIMARY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 222, 233)),
                new EmptyBorder(8, 12, 8, 12)));
        return field;
    }

    private JButton createButton(String text, Color background) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(background);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(12, 18, 12, 18));
        return button;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message,
                "Input Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, message,
                "Transaction Successful", JOptionPane.INFORMATION_MESSAGE);
    }

    private static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color backgroundColor;

        RoundedPanel(int radius, Color backgroundColor) {
            super();
            this.radius = radius;
            this.backgroundColor = backgroundColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(backgroundColor);
            g2.fill(new RoundRectangle2D.Float(
                    0, 0, getWidth(), getHeight(), radius, radius));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class GradientPanel extends JPanel {
        private final Color start;
        private final Color end;

        GradientPanel(Color start, Color end) {
            this.start = start;
            this.end = end;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_RENDERING,
                    RenderingHints.VALUE_RENDER_QUALITY);
            GradientPaint gradient = new GradientPaint(
                    0, 0, start, getWidth(), getHeight(), end);
            g2.setPaint(gradient);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
