package com.dariusepure.releasehub.ui;

import com.dariusepure.releasehub.service.GradleVersionManager;
import com.dariusepure.releasehub.service.ProcessRunner;
import com.dariusepure.releasehub.theme.ThemeManager;
import com.dariusepure.releasehub.util.StatusCallback;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.util.function.Consumer;

public class GitPanel extends JPanel {
    private final JTextArea gitOutputArea;
    private final Consumer<String> logCallback;
    private final StatusCallback statusCallback;
    private final JComboBox<String> branchCombo = new JComboBox<>();
    private File projectRoot;

    public GitPanel(Consumer<String> logCallback, StatusCallback statusCallback) {
        this.logCallback = logCallback;
        this.statusCallback = statusCallback;
        setLayout(new BorderLayout(8, 8));
        setBackground(ThemeManager.DARK_BG);
        setBorder(new EmptyBorder(8, 8, 8, 8));

        gitOutputArea = ThemeManager.createStyledTextArea();

        JPanel topWrapper = new JPanel();
        topWrapper.setLayout(new BoxLayout(topWrapper, BoxLayout.Y_AXIS));
        topWrapper.setOpaque(false);

        // Git Operations Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        toolbar.setBackground(ThemeManager.CARD_BG);
        toolbar.setBorder(ThemeManager.createCustomTitledBorder("Git Operations & Studio"));

        JButton statusBtn = ThemeManager.createPrimaryButton("📊 Status");
        statusBtn.addActionListener(e -> runGitCommand(new String[]{"git", "status"}, "Git Status"));
        toolbar.add(statusBtn);

        JButton diffBtn = ThemeManager.createColorfulButton("📝 Diff (Version File)", ThemeManager.ACCENT_BLUE);
        diffBtn.addActionListener(e -> {
            GradleVersionManager.VersionInfo info = GradleVersionManager.loadVersion(projectRoot);
            runGitCommand(new String[]{"git", "diff", info.relativePath}, "Version File Diff");
        });
        toolbar.add(diffBtn);

        JButton diffAllBtn = ThemeManager.createColorfulButton("🔍 All Diffs", ThemeManager.ACCENT_INDIGO);
        diffAllBtn.addActionListener(e -> runGitCommand(new String[]{"git", "diff"}, "All Uncommitted Diffs"));
        toolbar.add(diffAllBtn);

        JButton logBtn = ThemeManager.createColorfulButton("📜 Log (15)", ThemeManager.ACCENT_SKY);
        logBtn.addActionListener(e -> runGitCommand(
            new String[]{"git", "log", "-n", "15", "--pretty=format:%h | %ad | %s", "--date=short"}, "Recent Commits"));
        toolbar.add(logBtn);

        JButton tagsBtn = ThemeManager.createColorfulButton("🏷️ Tags", ThemeManager.ACCENT_CYAN);
        tagsBtn.addActionListener(e -> runGitCommand(
            new String[]{"git", "tag", "--sort=-creatordate", "-n1"}, "Git Tags"));
        toolbar.add(tagsBtn);

        JButton pullBtn = ThemeManager.createColorfulButton("⬇️ Pull", ThemeManager.ACCENT_BLUE);
        pullBtn.addActionListener(e -> runGitCommand(new String[]{"git", "pull"}, "Git Pull"));
        toolbar.add(pullBtn);

        JButton pushBtn = ThemeManager.createColorfulButton("⬆️ Push", ThemeManager.ACCENT_GREEN);
        pushBtn.addActionListener(e -> runGitCommand(new String[]{"git", "push"}, "Git Push"));
        toolbar.add(pushBtn);

        JButton pushTagsBtn = ThemeManager.createColorfulButton("🚀 Push + Tags", ThemeManager.ACCENT_GREEN);
        pushTagsBtn.addActionListener(e -> runGitCommand(new String[]{"git", "push", "--follow-tags"}, "Git Push + Tags"));
        toolbar.add(pushTagsBtn);

        JButton clearGitBtn = ThemeManager.createSecondaryButton("🧹 Clear");
        clearGitBtn.addActionListener(e -> gitOutputArea.setText(""));
        toolbar.add(clearGitBtn);

        topWrapper.add(toolbar);
        topWrapper.add(Box.createVerticalStrut(6));

        // Branch Switcher Bar
        JPanel branchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        branchBar.setBackground(ThemeManager.CARD_BG);
        branchBar.setBorder(ThemeManager.createCustomTitledBorder("Branch Manager"));

        JLabel branchLbl = new JLabel("Branch:");
        branchLbl.setForeground(ThemeManager.TEXT_PRIMARY);
        branchBar.add(branchLbl);

        branchCombo.setPreferredSize(new Dimension(220, 28));
        branchBar.add(branchCombo);

        JButton refreshBranchBtn = ThemeManager.createSecondaryButton("🔄 Refresh");
        refreshBranchBtn.addActionListener(e -> refreshBranches());
        branchBar.add(refreshBranchBtn);

        JButton checkoutBtn = ThemeManager.createPrimaryButton("🌿 Checkout");
        checkoutBtn.addActionListener(e -> checkoutSelectedBranch());
        branchBar.add(checkoutBtn);

        topWrapper.add(branchBar);
        add(topWrapper, BorderLayout.NORTH);

        JScrollPane scrollPane = ThemeManager.createStyledScrollPane(gitOutputArea, "Git Output & Diffs");
        add(scrollPane, BorderLayout.CENTER);
    }

    public void setProjectRoot(File dir) {
        this.projectRoot = dir;
        refreshBranches();
    }

    public void refreshBranches() {
        if (projectRoot == null) return;
        new Thread(() -> {
            ProcessRunner.CommandResult res = ProcessRunner.runCommandCapture(
                new String[]{"git", "branch", "--format=%(refname:short)"}, projectRoot);
            ProcessRunner.CommandResult cur = ProcessRunner.runCommandCapture(
                new String[]{"git", "branch", "--show-current"}, projectRoot);
            String currentBranch = cur.exitCode == 0 ? cur.output.trim() : "";

            SwingUtilities.invokeLater(() -> {
                branchCombo.removeAllItems();
                if (res.exitCode == 0 && !res.output.isEmpty()) {
                    for (String b : res.output.split("\\R")) {
                        String trimmed = b.trim();
                        if (!trimmed.isEmpty()) {
                            branchCombo.addItem(trimmed);
                        }
                    }
                    if (!currentBranch.isEmpty()) {
                        branchCombo.setSelectedItem(currentBranch);
                    }
                }
            });
        }).start();
    }

    private void checkoutSelectedBranch() {
        String selected = (String) branchCombo.getSelectedItem();
        if (selected == null || selected.isEmpty()) return;
        runGitCommand(new String[]{"git", "checkout", selected}, "Checkout " + selected);
    }

    private void runGitCommand(String[] command, String title) {
        if (projectRoot == null) return;
        if (statusCallback != null) {
            statusCallback.onStatus(true, title, true);
        }
        new Thread(() -> {
            int code = 1;
            try {
                SwingUtilities.invokeLater(() -> gitOutputArea.append("=== " + title + " ===\n"));
                code = ProcessRunner.runCommandSync(command, projectRoot, line -> {
                    SwingUtilities.invokeLater(() -> gitOutputArea.append(line + "\n"));
                    if (logCallback != null) {
                        logCallback.accept("[" + title + "] " + line);
                    }
                });
                SwingUtilities.invokeLater(() -> gitOutputArea.append("\n"));
            } finally {
                if (statusCallback != null) {
                    statusCallback.onStatus(false, title, code == 0);
                }
            }
        }).start();
    }
}
