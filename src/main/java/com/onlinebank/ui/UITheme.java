package com.onlinebank.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Font;

public final class UITheme {
    public static final Color PRIMARY = new Color(24, 95, 165);
    public static final Color PRIMARY_DARK = new Color(16, 71, 125);
    public static final Color ACCENT = new Color(42, 142, 211);
    public static final Color BACKGROUND = new Color(238, 244, 249);
    public static final Color CARD = Color.WHITE;
    public static final Color TEXT = new Color(33, 48, 66);
    public static final Color MUTED = new Color(105, 122, 140);
    public static final Color SUCCESS = new Color(40, 150, 100);
    public static final Color DANGER = new Color(205, 75, 75);

    private UITheme() {}

    public static JButton button(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(PRIMARY);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(10, 18, 10, 18));
        return button;
    }

    public static JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 26));
        label.setForeground(TEXT);
        return label;
    }

    public static JPanel card() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 228, 236)),
                new EmptyBorder(16, 16, 16, 16)));
        return panel;
    }

    public static void pad(JComponent component, int top, int left, int bottom, int right) {
        component.setBorder(new EmptyBorder(top, left, bottom, right));
    }
}
