package com.onlinebank.ui;

import com.onlinebank.dao.UserDAO;
import com.onlinebank.model.User;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.sql.SQLException;

public class LoginFrame extends JFrame {
    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final UserDAO userDAO = new UserDAO();

    public LoginFrame() {
        super("BlueBank - Secure Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 560);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new GridLayout(1, 2));
        root.add(createBrandPanel());
        root.add(createLoginPanel());
        setContentPane(root);
    }

    private JPanel createBrandPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.PRIMARY);
        JLabel brand = new JLabel("<html><div style='font-size:34px'>BlueBank</div>"
                + "<div style='font-size:18px'>Simple. Secure. Smart.</div></html>");
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("Segoe UI", Font.BOLD, 20));
        brand.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(brand, BorderLayout.CENTER);

        JLabel demo = new JLabel("Educational Banking Simulation", SwingConstants.CENTER);
        demo.setForeground(new Color(210, 228, 244));
        demo.setBorder(BorderFactory.createEmptyBorder(0, 0, 28, 0));
        panel.add(demo, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UITheme.CARD);
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 40, 8, 40);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.gridx = 0;
        gc.weightx = 1;

        JLabel heading = UITheme.title("Welcome back");
        gc.gridy = 0;
        panel.add(heading, gc);

        JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setForeground(UITheme.TEXT);
        gc.gridy = 1;
        panel.add(usernameLabel, gc);

        styleField(usernameField);
        gc.gridy = 2;
        panel.add(usernameField, gc);

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setForeground(UITheme.TEXT);
        gc.gridy = 3;
        panel.add(passwordLabel, gc);

        styleField(passwordField);
        gc.gridy = 4;
        panel.add(passwordField, gc);

        JButton loginButton = UITheme.button("Sign In");
        loginButton.addActionListener(e -> login());
        gc.gridy = 5;
        gc.insets = new Insets(18, 40, 8, 40);
        panel.add(loginButton, gc);

        JButton registerButton = UITheme.button("Create New Account");
        registerButton.setBackground(UITheme.ACCENT);
        registerButton.addActionListener(e -> {
            dispose();
            new RegisterFrame().setVisible(true);
        });
        gc.gridy = 6;
        gc.insets = new Insets(8, 40, 8, 40);
        panel.add(registerButton, gc);
        return panel;
    }

    private void styleField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(190, 205, 218)),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
    }

    private void login() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password.",
                    "Required Fields", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            User user = userDAO.authenticate(username, password);
            if (user == null) {
                JOptionPane.showMessageDialog(this, "Invalid username or password.",
                        "Login Failed", JOptionPane.ERROR_MESSAGE);
                return;
            }
            dispose();
            new DashboardFrame(user).setVisible(true);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Login error: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
