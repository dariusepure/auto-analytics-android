package com.dariusepure.releasehub.theme;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;

public class ThemeManager {
    // Deep Midnight Blue Dark Mode Palette
    public static final Color DARK_BG = new Color(11, 17, 32);         // #0B1120
    public static final Color SIDEBAR_BG = new Color(15, 23, 42);      // #0F172A
    public static final Color CARD_BG = new Color(22, 32, 50);         // #162032
    public static final Color CARD_ELEVATED = new Color(30, 41, 59);   // #1E293B
    public static final Color INPUT_BG = new Color(10, 15, 28);        // #0A0F1C
    public static final Color LOG_BG = new Color(7, 11, 20);           // #070B14
    public static final Color BORDER_COLOR = new Color(38, 53, 77);    // #26354D
    public static final Color BORDER_ACCENT = new Color(59, 130, 246); // #3B82F6
    public static final Color TEXT_PRIMARY = new Color(226, 232, 240); // #E2E8F0
    public static final Color TEXT_MUTED = new Color(148, 163, 184);   // #94A3B8

    // Predominantly Blue Accents + Semantic Status Colors
    public static final Color PRIMARY_BLUE = new Color(37, 99, 235);   // #2563EB (Cobalt)
    public static final Color ACCENT_BLUE = new Color(59, 130, 246);   // #3B82F6 (Azure)
    public static final Color ACCENT_SKY = new Color(14, 165, 233);    // #0EA5E9 (Sky)
    public static final Color ACCENT_INDIGO = new Color(99, 102, 241); // #6366F1 (Indigo)
    public static final Color ACCENT_CYAN = new Color(6, 182, 212);    // #06B6D4 (Cyan)
    public static final Color ACCENT_SLATE = new Color(51, 65, 85);    // #334155 (Neutral Blue-Gray)

    public static final Color ACCENT_GREEN = new Color(16, 185, 129);  // #10B981 (Success)
    public static final Color ACCENT_AMBER = new Color(245, 158, 11);  // #F59E0B (Warning)
    public static final Color ACCENT_RED = new Color(239, 68, 68);     // #EF4444 (Error/Stop)
    public static final Color ACCENT_PURPLE = ACCENT_INDIGO;
    public static final Color ACCENT_PINK = ACCENT_SKY;

    public static void setupFlatLaf() {
        try {
            UIManager.setLookAndFeel("com.formdev.flatlaf.FlatDarkLaf");

            // Global Blue Dark Mode FlatLaf Overrides
            UIManager.put("Panel.background", DARK_BG);
            UIManager.put("RootPane.background", DARK_BG);
            UIManager.put("OptionPane.background", CARD_BG);
            UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);

            UIManager.put("Component.arc", 8);
            UIManager.put("Button.arc", 10);
            UIManager.put("TextComponent.arc", 8);
            UIManager.put("ProgressBar.arc", 999);
            UIManager.put("ScrollBar.thumbArc", 999);
            UIManager.put("ScrollBar.width", 10);

            UIManager.put("Component.focusColor", ACCENT_BLUE);
            UIManager.put("Component.focusedBorderColor", ACCENT_BLUE);
            UIManager.put("Component.borderColor", BORDER_COLOR);

            UIManager.put("Button.background", CARD_ELEVATED);
            UIManager.put("Button.foreground", TEXT_PRIMARY);
            UIManager.put("Button.hoverBackground", PRIMARY_BLUE);

            UIManager.put("ComboBox.background", INPUT_BG);
            UIManager.put("ComboBox.foreground", TEXT_PRIMARY);
            UIManager.put("ComboBox.selectionBackground", PRIMARY_BLUE);
            UIManager.put("ComboBox.selectionForeground", Color.WHITE);

            UIManager.put("List.background", SIDEBAR_BG);
            UIManager.put("List.foreground", TEXT_PRIMARY);
            UIManager.put("List.selectionBackground", PRIMARY_BLUE);
            UIManager.put("List.selectionForeground", Color.WHITE);

            UIManager.put("CheckBox.background", CARD_BG);
            UIManager.put("CheckBox.foreground", TEXT_PRIMARY);

            UIManager.put("ProgressBar.foreground", ACCENT_BLUE);
            UIManager.put("ProgressBar.background", INPUT_BG);
            UIManager.put("ProgressBar.selectionForeground", Color.WHITE);
            UIManager.put("ProgressBar.selectionBackground", TEXT_PRIMARY);

            UIManager.put("ScrollBar.track", DARK_BG);
            UIManager.put("ScrollBar.thumb", BORDER_COLOR);
            UIManager.put("ScrollBar.hoverThumbColor", ACCENT_BLUE);

            UIManager.put("SplitPane.background", DARK_BG);
            UIManager.put("SplitPaneDivider.draggingColor", ACCENT_BLUE);
        } catch (Exception e) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
        }
    }

    public static Border createCustomTitledBorder(String title) {
        Border outerLine = BorderFactory.createLineBorder(BORDER_COLOR, 1, true);
        Border innerPadding = new EmptyBorder(8, 10, 10, 10);
        Border compound = BorderFactory.createCompoundBorder(outerLine, innerPadding);
        return BorderFactory.createTitledBorder(
            compound,
            " " + title + " ",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("SansSerif", Font.BOLD, 12),
            ACCENT_SKY
        );
    }

    public static JPanel createCardPanel(String title) {
        JPanel card = new JPanel();
        card.setBackground(CARD_BG);
        card.setBorder(createCustomTitledBorder(title));
        return card;
    }

    public static JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setBackground(INPUT_BG);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(ACCENT_SKY);
        field.setSelectionColor(PRIMARY_BLUE);
        field.setSelectedTextColor(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
            new EmptyBorder(5, 8, 5, 8)
        ));
        return field;
    }

    public static JTextArea createStyledTextArea() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font("Consolas", Font.PLAIN, 12));
        area.setBackground(LOG_BG);
        area.setForeground(TEXT_PRIMARY);
        area.setCaretColor(ACCENT_SKY);
        area.setSelectionColor(PRIMARY_BLUE);
        area.setSelectedTextColor(Color.WHITE);
        area.setMargin(new Insets(8, 10, 8, 10));
        return area;
    }

    public static JScrollPane createStyledScrollPane(JComponent content, String title) {
        JScrollPane scrollPane = new JScrollPane(content);
        scrollPane.setBackground(CARD_BG);
        scrollPane.getViewport().setBackground(LOG_BG);
        scrollPane.setBorder(createCustomTitledBorder(title));
        return scrollPane;
    }

    public static JButton createColorfulButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(7, 13, 7, 13));
        btn.putClientProperty("JButton.buttonType", "roundRect");
        return btn;
    }

    public static JButton createPrimaryButton(String text) {
        return createColorfulButton(text, PRIMARY_BLUE);
    }

    public static JButton createSecondaryButton(String text) {
        JButton btn = createColorfulButton(text, ACCENT_SLATE);
        btn.setForeground(TEXT_PRIMARY);
        return btn;
    }

    public static JButton createDangerButton(String text) {
        return createColorfulButton(text, ACCENT_RED);
    }
}
