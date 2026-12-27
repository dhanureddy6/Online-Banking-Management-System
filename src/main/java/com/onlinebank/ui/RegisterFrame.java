package com.onlinebank.ui;

import com.onlinebank.dao.UserDAO;
import com.onlinebank.model.User;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;

public class RegisterFrame extends JFrame {
    private final JTextField fullName = new JTextField();
    private final JTextField username = new JTextField();
    private final JTextField email = new JTextField();
    private final JPasswordField password = new JPasswordField();
    private final JPasswordField confirmPassword = new JPasswordField();
    private final UserDAO userDAO = new UserDAO();

    public RegisterFrame() {
        super("BlueBank - Create Account");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(560, 650);
        setLocationRelativeTo(null);
        setResizable(false);
        setContentPane(createPanel());
    }

    private JPanel createPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UITheme.BACKGROUND);
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 50, 6, 50);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.gridx = 0;
        gc.weightx = 1;

        JLabel title = UITheme.title("Create an account");
        gc.gridy = 0;
        panel.add(title, gc);
        addField(panel, gc, 1, "Full name", fullName);
        addField(panel, gc, 3, "Username", username);
        addField(panel, gc, 5, "Email", email);
        addField(panel, gc, 7, "Password (8+ characters)", password);
        addField(panel, gc, 9, "Confirm password", confirmPassword);

        JButton register = UITheme.button("Register");
        register.addActionListener(e -> register());
        gc.gridy = 11;
        gc.insets = new Insets(14, 50, 6, 50);
        panel.add(register, gc);

        JButton back = UITheme.button("Back to Login");
        back.setBackground(UITheme.MUTED);
        back.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        gc.gridy = 12;
        gc.insets = new Insets(6, 50, 6, 50);
        panel.add(back, gc);
        return panel;
    }

    private void addField(JPanel panel, GridBagConstraints gc, int row, String labelText, JTextField field) {
        JLabel label = new JLabel(labelText);
        label.setForeground(UITheme.TEXT);
        gc.gridy = row;
        panel.add(label, gc);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(190, 205, 218)),
                BorderFactory.createEmptyBorder(9, 12, 9, 12)));
        gc.gridy = row + 1;
        panel.add(field, gc);
    }

    private void register() {
        String name = fullName.getText().trim();
        String user = username.getText().trim();
        String mail = email.getText().trim();
        String pass = new String(password.getPassword());
        String confirm = new String(confirmPassword.getPassword());

        if (name.length() < 2 || user.length() < 3 || !mail.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            JOptionPane.showMessageDialog(this, "Enter a valid name, username, and email.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!user.matches("^[A-Za-z0-9_.-]+$")) {
            JOptionPane.showMessageDialog(this, "Username may contain only letters, numbers, dots, underscores, or hyphens.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (pass.length() < 8) {
            JOptionPane.showMessageDialog(this, "Password must contain at least 8 characters.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!pass.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            User created = userDAO.register(name, user, mail, pass);
            dispose();
            JOptionPane.showMessageDialog(null,
                    "Registration successful. You can now sign in.",
                    "Welcome to BlueBank", JOptionPane.INFORMATION_MESSAGE);
            new LoginFrame().setVisible(true);
        } catch (SQLException e) {
            String message = e.getMessage() == null ? "Registration failed." : e.getMessage();
            if (message.toLowerCase().contains("duplicate entry")) {
                message = "Username or email already exists.";
            }
            JOptionPane.showMessageDialog(this, message,
                    "Registration Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
