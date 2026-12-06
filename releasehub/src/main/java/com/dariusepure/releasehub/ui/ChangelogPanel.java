package com.dariusepure.releasehub.ui;

import com.dariusepure.releasehub.service.GradleVersionManager;
import com.dariusepure.releasehub.service.ProcessRunner;
import com.dariusepure.releasehub.service.ReleaseToolsService;
import com.dariusepure.releasehub.theme.ThemeManager;
import com.dariusepure.releasehub.util.StatusCallback;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class ChangelogPanel extends JPanel {
    private File projectRoot;
    private final Consumer<String> logCallback;
    private final StatusCallback statusCallback;

    private final JTextArea changelogArea;
    private final JTextField tagField;
    private final JTextField titleField;
    private final JCheckBox attachArtifactsCheck = new JCheckBox("Attach Release APK/AAB", true);
    private final JCheckBox draftCheck = new JCheckBox("Draft Release", false);

    public ChangelogPanel(Consumer<String> logCallback, StatusCallback statusCallback) {
        this.logCallback = logCallback;
        this.statusCallback = statusCallback;

        this.changelogArea = ThemeManager.createStyledTextArea();
        this.changelogArea.setEditable(true);
        this.tagField = ThemeManager.createStyledTextField();
        this.titleField = ThemeManager.createStyledTextField();

        setLayout(new BorderLayout(10, 10));
        setBackground(ThemeManager.DARK_BG);
        setBorder(new EmptyBorder(8, 8, 8, 8));

        // Top: Changelog Generator Toolbar
        JPanel topCard = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        topCard.setBackground(ThemeManager.CARD_BG);
        topCard.setBorder(ThemeManager.createCustomTitledBorder("Automated Changelog Generator"));

        JButton genBtn = ThemeManager.createPrimaryButton("✨ Generate from Git");
        genBtn.addActionListener(e -> generateChangelog());
        topCard.add(genBtn);

        JButton copyBtn = ThemeManager.createColorfulButton("📋 Copy Markdown", ThemeManager.ACCENT_SKY);
        copyBtn.addActionListener(e -> {
            changelogArea.selectAll();
            changelogArea.copy();
            changelogArea.setCaretPosition(0);
            log("📋 Changelog copied to clipboard.");
        });
        topCard.add(copyBtn);

        JButton saveMdBtn = ThemeManager.createColorfulButton("💾 Save CHANGELOG.md", ThemeManager.ACCENT_INDIGO);
        saveMdBtn.addActionListener(e -> saveChangelogFile());
        topCard.add(saveMdBtn);

        add(topCard, BorderLayout.NORTH);

        // Center: Editable Markdown Area
        JScrollPane scroll = ThemeManager.createStyledScrollPane(changelogArea, "Release Notes (Markdown - Editable)");
        add(scroll, BorderLayout.CENTER);

        // Bottom: GitHub Release Publisher (gh CLI)
        JPanel ghCard = new JPanel(new GridBagLayout());
        ghCard.setBackground(ThemeManager.CARD_BG);
        ghCard.setBorder(ThemeManager.createCustomTitledBorder("GitHub Releases Publisher (requires gh CLI)"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        JLabel tagLbl = new JLabel("Tag:");
        tagLbl.setForeground(ThemeManager.TEXT_PRIMARY);
        ghCard.add(tagLbl, gbc);

        gbc.gridx = 1; gbc.weightx = 0.3;
        ghCard.add(tagField, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        JLabel titleLbl = new JLabel("Title:");
        titleLbl.setForeground(ThemeManager.TEXT_PRIMARY);
        ghCard.add(titleLbl, gbc);

        gbc.gridx = 3; gbc.weightx = 0.7;
        ghCard.add(titleField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 4;
        JPanel ghActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        ghActions.setOpaque(false);
        attachArtifactsCheck.setOpaque(false);
        attachArtifactsCheck.setForeground(ThemeManager.TEXT_PRIMARY);
        draftCheck.setOpaque(false);
        draftCheck.setForeground(ThemeManager.TEXT_PRIMARY);
        ghActions.add(attachArtifactsCheck);
        ghActions.add(draftCheck);

        JButton publishBtn = ThemeManager.createColorfulButton("🚀 Publish GitHub Release", ThemeManager.ACCENT_GREEN);
        publishBtn.addActionListener(e -> publishGitHubRelease());
        ghActions.add(publishBtn);

        ghCard.add(ghActions, gbc);
        add(ghCard, BorderLayout.SOUTH);
    }

    public void setProjectRoot(File dir) {
        this.projectRoot = dir;
        syncVersionDefaults();
    }

    public void syncVersionDefaults() {
        if (projectRoot == null) return;
        GradleVersionManager.VersionInfo info = GradleVersionManager.loadVersion(projectRoot);
        if (info.success && !info.versionName.isEmpty()) {
            tagField.setText("v" + info.versionName);
            titleField.setText("Release v" + info.versionName);
        }
    }

    public void generateChangelog() {
        if (projectRoot == null) return;
        GradleVersionManager.VersionInfo info = GradleVersionManager.loadVersion(projectRoot);
        String ver = info.success ? info.versionName : "1.0.0";
        if (tagField.getText().trim().isEmpty()) {
            tagField.setText("v" + ver);
            titleField.setText("Release v" + ver);
        }

        new Thread(() -> {
            String md = ReleaseToolsService.generateChangelog(projectRoot, ver);
            SwingUtilities.invokeLater(() -> changelogArea.setText(md));
            log("✨ Generated changelog for v" + ver);
        }).start();
    }

    private void saveChangelogFile() {
        if (projectRoot == null) return;
        String text = changelogArea.getText();
        if (text.trim().isEmpty()) {
            log("⚠️ Changelog is empty.");
            return;
        }
        try {
            File out = new File(projectRoot, "CHANGELOG.md");
            Files.writeString(out.toPath(), text + "\n", StandardCharsets.UTF_8);
            log("💾 Saved " + out.getAbsolutePath());
        } catch (Exception e) {
            log("❌ Failed to save CHANGELOG.md: " + e.getMessage());
        }
    }

    private void publishGitHubRelease() {
        if (projectRoot == null) return;
        String tag = tagField.getText().trim();
        String title = titleField.getText().trim();
        String notes = changelogArea.getText().trim();

        if (tag.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tag cannot be empty.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (statusCallback != null) statusCallback.onStatus(true, "GitHub Release", true);
        new Thread(() -> {
            int code = 1;
            try {
                ProcessRunner.CommandResult ghCheck = ProcessRunner.runCommandCapture(new String[]{"gh", "--version"}, projectRoot);
                if (ghCheck.exitCode != 0) {
                    log("❌ GitHub CLI ('gh') not found in PATH. Install from https://cli.github.com/");
                    return;
                }

                List<String> cmd = new ArrayList<>();
                cmd.add("gh");
                cmd.add("release");
                cmd.add("create");
                cmd.add(tag);

                if (attachArtifactsCheck.isSelected()) {
                    for (ReleaseToolsService.ArtifactInfo art : ReleaseToolsService.inspectArtifacts(projectRoot)) {
                        String n = art.file.getName().toLowerCase();
                        if (n.contains("release")) {
                            cmd.add(art.file.getAbsolutePath());
                        }
                    }
                }

                cmd.add("--title");
                cmd.add(title.isEmpty() ? tag : title);
                cmd.add("--notes");
                cmd.add(notes.isEmpty() ? "Release " + tag : notes);
                if (draftCheck.isSelected()) {
                    cmd.add("--draft");
                }

                code = ProcessRunner.runCommandSync(cmd.toArray(new String[0]), projectRoot, logCallback);
            } finally {
                if (statusCallback != null) statusCallback.onStatus(false, "GitHub Release", code == 0);
            }
        }).start();
    }

    private void log(String msg) {
        if (logCallback != null) logCallback.accept(msg);
    }
}
