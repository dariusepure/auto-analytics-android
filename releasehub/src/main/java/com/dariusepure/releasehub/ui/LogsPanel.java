package com.dariusepure.releasehub.ui;

import com.dariusepure.releasehub.theme.ThemeManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class LogsPanel extends JPanel {
    private final JTextArea consoleArea;
    private final JTextField searchField;
    private final JToggleButton errorsOnlyToggle;
    private final List<String> allLines = new ArrayList<>();
    private int lastSearchPos = 0;

    public LogsPanel() {
        setLayout(new BorderLayout(8, 8));
        setBackground(ThemeManager.DARK_BG);
        setBorder(new EmptyBorder(8, 8, 8, 8));

        consoleArea = ThemeManager.createStyledTextArea();

        // Toolbar for Log Actions, Search & Filter
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        toolbar.setBackground(ThemeManager.CARD_BG);
        toolbar.setBorder(ThemeManager.createCustomTitledBorder("Log Controls, Search & Export"));

        JButton clearBtn = ThemeManager.createSecondaryButton("🧹 Clear");
        clearBtn.addActionListener(e -> clear());
        toolbar.add(clearBtn);

        JButton copyBtn = ThemeManager.createColorfulButton("📋 Copy", ThemeManager.ACCENT_BLUE);
        copyBtn.addActionListener(e -> {
            consoleArea.selectAll();
            consoleArea.copy();
            consoleArea.setCaretPosition(consoleArea.getDocument().getLength());
            JOptionPane.showMessageDialog(this, "Logs copied to clipboard!", "Information", JOptionPane.INFORMATION_MESSAGE);
        });
        toolbar.add(copyBtn);

        JButton exportBtn = ThemeManager.createColorfulButton("💾 Export .txt", ThemeManager.ACCENT_INDIGO);
        exportBtn.addActionListener(e -> exportLogs());
        toolbar.add(exportBtn);

        errorsOnlyToggle = new JToggleButton("⚠️ Errors/Warnings Only");
        errorsOnlyToggle.setFocusPainted(false);
        errorsOnlyToggle.setBackground(ThemeManager.CARD_ELEVATED);
        errorsOnlyToggle.setForeground(ThemeManager.TEXT_PRIMARY);
        errorsOnlyToggle.addActionListener(e -> rebuildView());
        toolbar.add(errorsOnlyToggle);

        searchField = ThemeManager.createStyledTextField();
        searchField.setPreferredSize(new Dimension(160, 28));
        searchField.setToolTipText("Search logs (Ctrl+F)");
        searchField.addActionListener(e -> findNext());
        toolbar.add(searchField);

        JButton findBtn = ThemeManager.createPrimaryButton("🔍 Find");
        findBtn.addActionListener(e -> findNext());
        toolbar.add(findBtn);

        add(toolbar, BorderLayout.NORTH);

        JScrollPane scrollPane = ThemeManager.createStyledScrollPane(consoleArea, "System & Pipeline Execution Logs");
        add(scrollPane, BorderLayout.CENTER);

        // Ctrl+F shortcut to focus search
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(
            KeyStroke.getKeyStroke(KeyEvent.VK_F, Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()),
            "focusSearch");
        getActionMap().put("focusSearch", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                searchField.requestFocusInWindow();
                searchField.selectAll();
            }
        });
    }

    public void log(String message) {
        SwingUtilities.invokeLater(() -> {
            allLines.add(message);
            if (!errorsOnlyToggle.isSelected() || isErrorOrWarning(message)) {
                consoleArea.append(message + "\n");
                consoleArea.setCaretPosition(consoleArea.getDocument().getLength());
            }
        });
    }

    public void clear() {
        SwingUtilities.invokeLater(() -> {
            allLines.clear();
            consoleArea.setText("");
            lastSearchPos = 0;
        });
    }

    private void rebuildView() {
        boolean filter = errorsOnlyToggle.isSelected();
        StringBuilder sb = new StringBuilder();
        for (String line : allLines) {
            if (!filter || isErrorOrWarning(line)) {
                sb.append(line).append("\n");
            }
        }
        consoleArea.setText(sb.toString());
        consoleArea.setCaretPosition(consoleArea.getDocument().getLength());
    }

    private boolean isErrorOrWarning(String line) {
        String lower = line.toLowerCase(Locale.ROOT);
        return lower.contains("error") || lower.contains("failed") || lower.contains("exception")
            || lower.contains("warning") || line.contains("❌") || line.contains("⚠️")
            || lower.startsWith("e:");
    }

    private void findNext() {
        String query = searchField.getText();
        if (query == null || query.isEmpty()) return;
        String text = consoleArea.getText().toLowerCase(Locale.ROOT);
        String q = query.toLowerCase(Locale.ROOT);

        int idx = text.indexOf(q, lastSearchPos);
        if (idx < 0 && lastSearchPos > 0) {
            idx = text.indexOf(q, 0);
        }
        if (idx >= 0) {
            consoleArea.requestFocusInWindow();
            consoleArea.select(idx, idx + q.length());
            lastSearchPos = idx + q.length();
        } else {
            lastSearchPos = 0;
            Toolkit.getDefaultToolkit().beep();
        }
    }

    private void exportLogs() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("releasehub-logs.txt"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                Files.writeString(chooser.getSelectedFile().toPath(), String.join("\n", allLines), StandardCharsets.UTF_8);
                JOptionPane.showMessageDialog(this, "Logs exported successfully!", "Export", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
