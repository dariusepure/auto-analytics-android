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
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class ReleasePanel extends JPanel {
    private JTextField versionCodeField;
    private JTextField versionNameField;
    private JComboBox<String> flavorCombo;
    private JLabel versionFileLabel;
    private File projectRoot;
    private String currentRelativeVersionPath = "app/build.gradle.kts";
    private final Consumer<String> logCallback;
    private final StatusCallback statusCallback;
    private Runnable onBuildSuccessCallback;

    public ReleasePanel(Consumer<String> logCallback, StatusCallback statusCallback) {
        this.logCallback = logCallback;
        this.statusCallback = statusCallback;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(ThemeManager.DARK_BG);
        setBorder(new EmptyBorder(8, 8, 8, 8));

        // 1. Version & SemVer Configuration Card
        JPanel versionCard = new JPanel(new GridBagLayout());
        versionCard.setBackground(ThemeManager.CARD_BG);
        versionCard.setBorder(ThemeManager.createCustomTitledBorder("Version & Variant Configuration"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 0: Version Code & Version Name
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        JLabel codeLabel = new JLabel("Version Code:");
        codeLabel.setForeground(ThemeManager.TEXT_PRIMARY);
        versionCard.add(codeLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 0.25;
        versionCodeField = ThemeManager.createStyledTextField();
        versionCodeField.setPreferredSize(new Dimension(75, 28));
        versionCard.add(versionCodeField, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        JButton decCodeBtn = ThemeManager.createSecondaryButton("-");
        decCodeBtn.setToolTipText("Decrement Version Code (-1)");
        decCodeBtn.addActionListener(e -> decrementVersionCode());
        versionCard.add(decCodeBtn, gbc);

        gbc.gridx = 3; gbc.weightx = 0;
        JButton incCodeBtn = ThemeManager.createSecondaryButton("+");
        incCodeBtn.setToolTipText("Increment Version Code (+1)");
        incCodeBtn.addActionListener(e -> incrementVersionCode());
        versionCard.add(incCodeBtn, gbc);

        gbc.gridx = 4; gbc.weightx = 0;
        JLabel nameLabel = new JLabel("  Version Name:");
        nameLabel.setForeground(ThemeManager.TEXT_PRIMARY);
        versionCard.add(nameLabel, gbc);

        gbc.gridx = 5; gbc.weightx = 0.35;
        versionNameField = ThemeManager.createStyledTextField();
        versionNameField.setPreferredSize(new Dimension(100, 28));
        versionCard.add(versionNameField, gbc);

        // SemVer Quick Bump Buttons
        gbc.gridx = 6; gbc.weightx = 0;
        JPanel semVerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        semVerPanel.setOpaque(false);
        JButton patchBtn = ThemeManager.createColorfulButton("+Patch", ThemeManager.ACCENT_SKY);
        patchBtn.addActionListener(e -> bumpSemVer(GradleVersionManager.BumpType.PATCH));
        JButton minorBtn = ThemeManager.createColorfulButton("+Minor", ThemeManager.ACCENT_BLUE);
        minorBtn.addActionListener(e -> bumpSemVer(GradleVersionManager.BumpType.MINOR));
        JButton majorBtn = ThemeManager.createColorfulButton("+Major", ThemeManager.ACCENT_INDIGO);
        majorBtn.addActionListener(e -> bumpSemVer(GradleVersionManager.BumpType.MAJOR));
        semVerPanel.add(patchBtn);
        semVerPanel.add(minorBtn);
        semVerPanel.add(majorBtn);
        versionCard.add(semVerPanel, gbc);

        // Row 1: Flavor selector & detected file
        gbc.gridy = 1; gbc.gridx = 0; gbc.gridwidth = 7;
        JPanel variantRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        variantRow.setOpaque(false);

        JLabel flavorLbl = new JLabel("Build Flavor:");
        flavorLbl.setForeground(ThemeManager.TEXT_PRIMARY);
        variantRow.add(flavorLbl);

        flavorCombo = new JComboBox<>(new String[]{"Default (No Flavor)"});
        flavorCombo.setPreferredSize(new Dimension(170, 28));
        variantRow.add(flavorCombo);

        versionFileLabel = new JLabel("File: app/build.gradle.kts");
        versionFileLabel.setForeground(ThemeManager.TEXT_MUTED);
        variantRow.add(versionFileLabel);

        versionCard.add(variantRow, gbc);

        // Row 2: Reload, Save, Git Commit & Tag, Full Release
        gbc.gridy = 2; gbc.gridx = 0; gbc.gridwidth = 7;
        JPanel versionActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        versionActions.setOpaque(false);

        JButton loadBtn = ThemeManager.createColorfulButton("🔄 Reload", ThemeManager.ACCENT_CYAN);
        loadBtn.addActionListener(e -> loadVersionFromGradle());
        versionActions.add(loadBtn);

        JButton saveBtn = ThemeManager.createPrimaryButton("💾 Save Version");
        saveBtn.addActionListener(e -> saveVersionToGradle());
        versionActions.add(saveBtn);

        JButton commitBtn = ThemeManager.createColorfulButton("🏷️ Git Commit & Tag", ThemeManager.ACCENT_AMBER);
        commitBtn.addActionListener(e -> gitCommitAndTag());
        versionActions.add(commitBtn);

        JButton fullReleaseBtn = ThemeManager.createColorfulButton("🚀 One-Click Full Release", ThemeManager.ACCENT_GREEN);
        fullReleaseBtn.addActionListener(e -> runOneClickReleaseDialog());
        versionActions.add(fullReleaseBtn);

        versionCard.add(versionActions, gbc);

        add(versionCard);
        add(Box.createVerticalStrut(8));

        // 2. APK Builds Card (.apk)
        JPanel apkCard = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        apkCard.setBackground(ThemeManager.CARD_BG);
        apkCard.setBorder(ThemeManager.createCustomTitledBorder("APK Builds (.apk)"));

        JButton buildDebugApkBtn = ThemeManager.createColorfulButton("⚡ Build Debug APK", ThemeManager.ACCENT_SKY);
        buildDebugApkBtn.addActionListener(e -> runGradleTaskAsync(buildVariantTask("assemble", "Debug"), "Debug APK", false));
        apkCard.add(buildDebugApkBtn);

        JButton buildReleaseApkBtn = ThemeManager.createColorfulButton("🚀 Build Release APK", ThemeManager.ACCENT_GREEN);
        buildReleaseApkBtn.addActionListener(e -> runGradleTaskAsync(buildVariantTask("assemble", "Release"), "Release APK", true));
        apkCard.add(buildReleaseApkBtn);

        JButton openApkFolderBtn = ThemeManager.createSecondaryButton("📂 Open APK Folder");
        openApkFolderBtn.addActionListener(e -> openFolder("app/build/outputs/apk/release", "app/build/outputs/apk", "APK"));
        apkCard.add(openApkFolderBtn);

        add(apkCard);
        add(Box.createVerticalStrut(8));

        // 3. AAB Builds Card (.aab)
        JPanel aabCard = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        aabCard.setBackground(ThemeManager.CARD_BG);
        aabCard.setBorder(ThemeManager.createCustomTitledBorder("Android App Bundle Builds (.aab)"));

        JButton buildDebugAabBtn = ThemeManager.createColorfulButton("⚡ Build Debug AAB", ThemeManager.ACCENT_INDIGO);
        buildDebugAabBtn.addActionListener(e -> runGradleTaskAsync(buildVariantTask("bundle", "Debug"), "Debug AAB", false));
        aabCard.add(buildDebugAabBtn);

        JButton buildReleaseAabBtn = ThemeManager.createPrimaryButton("📦 Build Release AAB");
        buildReleaseAabBtn.addActionListener(e -> runGradleTaskAsync(buildVariantTask("bundle", "Release"), "Release AAB", true));
        aabCard.add(buildReleaseAabBtn);

        JButton openAabFolderBtn = ThemeManager.createSecondaryButton("📂 Open AAB Folder");
        openAabFolderBtn.addActionListener(e -> openFolder("app/build/outputs/bundle/release", "app/build/outputs/bundle", "AAB"));
        aabCard.add(openAabFolderBtn);

        add(aabCard);
        add(Box.createVerticalStrut(8));

        // 4. Gradle Utilities & Advanced Operations Card
        JPanel utilsCard = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        utilsCard.setBackground(ThemeManager.CARD_BG);
        utilsCard.setBorder(ThemeManager.createCustomTitledBorder("Gradle Utilities & Quality Checks"));

        JButton cleanBtn = ThemeManager.createColorfulButton("🧹 Clean", ThemeManager.ACCENT_AMBER);
        cleanBtn.addActionListener(e -> runGradleTaskAsync("clean", "Clean Project", false));
        utilsCard.add(cleanBtn);

        JButton buildAllBtn = ThemeManager.createColorfulButton("🌟 Build All (APK + AAB)", ThemeManager.ACCENT_GREEN);
        buildAllBtn.addActionListener(e -> runGradleTaskAsync(
            buildVariantTask("assemble", "Release") + " " + buildVariantTask("bundle", "Release"),
            "All Release Packages", true));
        utilsCard.add(buildAllBtn);

        JButton testBtn = ThemeManager.createColorfulButton("🧪 Unit Tests", ThemeManager.ACCENT_INDIGO);
        testBtn.addActionListener(e -> runGradleTaskAsync(buildVariantTask("test", "DebugUnitTest"), "Unit Tests", false));
        utilsCard.add(testBtn);

        JButton openRootBtn = ThemeManager.createSecondaryButton("📂 Open Root");
        openRootBtn.addActionListener(e -> openFolder("", "", "Project Root"));
        utilsCard.add(openRootBtn);

        add(utilsCard);
        add(Box.createVerticalStrut(8));

        // 5. Info Banner Card
        JPanel statusCard = new JPanel(new BorderLayout());
        statusCard.setBackground(ThemeManager.CARD_BG);
        statusCard.setBorder(ThemeManager.createCustomTitledBorder("Release Status & Quick Tips"));

        JLabel infoLabel = new JLabel("<html><body style='padding: 4px; color: #94A3B8; font-size: 11px;'>"
            + "💡 <b style='color:#E2E8F0;'>Tip:</b> Use <b style='color:#38BDF8;'>One-Click Full Release</b> to bump version, run tests, build APK/AAB, commit, tag, and push.<br/>"
            + "Check <b style='color:#38BDF8;'>🔍 Inspector & Checks</b> for APK size deltas & ADB install, and <b style='color:#38BDF8;'>📝 Changelog & GitHub</b> for release notes."
            + "</body></html>");
        statusCard.add(infoLabel, BorderLayout.CENTER);

        add(statusCard);
    }

    public void setOnBuildSuccessCallback(Runnable callback) {
        this.onBuildSuccessCallback = callback;
    }

    public void setProjectRoot(File dir) {
        this.projectRoot = dir;
        loadVersionFromGradle();
        refreshFlavors();
    }

    private void refreshFlavors() {
        flavorCombo.removeAllItems();
        flavorCombo.addItem("Default (No Flavor)");
        for (String f : GradleVersionManager.detectBuildFlavors(projectRoot)) {
            flavorCombo.addItem(f);
        }
    }

    private String buildVariantTask(String prefix, String suffix) {
        String selected = (String) flavorCombo.getSelectedItem();
        if (selected == null || selected.startsWith("Default")) {
            return prefix + suffix;
        }
        return prefix + GradleVersionManager.capitalize(selected) + suffix;
    }

    public void loadVersionFromGradle() {
        GradleVersionManager.VersionInfo info = GradleVersionManager.loadVersion(projectRoot);
        if (info.success) {
            versionCodeField.setText(info.versionCode);
            versionNameField.setText(info.versionName);
            currentRelativeVersionPath = info.relativePath;
            versionFileLabel.setText("File: " + info.relativePath);
        } else {
            versionFileLabel.setText("File: not found");
        }
        log(info.message);
    }

    private void saveVersionToGradle() {
        String msg = GradleVersionManager.saveVersion(projectRoot, versionCodeField.getText(), versionNameField.getText());
        log(msg);
    }

    private void bumpSemVer(GradleVersionManager.BumpType type) {
        String next = GradleVersionManager.bumpVersionName(versionNameField.getText(), type);
        versionNameField.setText(next);
        incrementVersionCode();
        log("✨ SemVer bumped (" + type + ") -> " + next);
    }

    private void incrementVersionCode() {
        try {
            int code = Integer.parseInt(versionCodeField.getText().trim());
            versionCodeField.setText(String.valueOf(code + 1));
            log("⚡ Version code -> " + (code + 1));
        } catch (NumberFormatException e) {
            log("❌ Invalid version code number.");
        }
    }

    private void decrementVersionCode() {
        try {
            int code = Integer.parseInt(versionCodeField.getText().trim());
            if (code > 1) {
                versionCodeField.setText(String.valueOf(code - 1));
                log("⚡ Version code -> " + (code - 1));
            }
        } catch (NumberFormatException e) {
            log("❌ Invalid version code number.");
        }
    }

    private void runGradleTaskAsync(String taskName, String displayName, boolean isReleaseArtifactBuild) {
        if (projectRoot == null) return;
        if (statusCallback != null) {
            statusCallback.onStatus(true, displayName, true);
        }
        new Thread(() -> {
            int exitCode = 1;
            try {
                boolean isWindows = System.getProperty("os.name").toLowerCase().contains("win");
                String gradlew = isWindows ? "gradlew.bat" : "./gradlew";
                log("🚀 Starting Gradle (" + taskName + ") for " + displayName + "...");
                String[] tasks = taskName.split("\\s+");
                String[] cmd = new String[tasks.length + 1];
                cmd[0] = projectRoot.getAbsolutePath() + "/" + gradlew;
                System.arraycopy(tasks, 0, cmd, 1, tasks.length);
                exitCode = ProcessRunner.runCommandSync(cmd, projectRoot, logCallback);

                if (exitCode == 0 && isReleaseArtifactBuild) {
                    if (onBuildSuccessCallback != null) {
                        SwingUtilities.invokeLater(onBuildSuccessCallback);
                    }
                    ReleaseToolsService.recordCurrentArtifactSizes(projectRoot);
                }
            } finally {
                if (statusCallback != null) {
                    statusCallback.onStatus(false, displayName, exitCode == 0);
                }
            }
        }).start();
    }

    private void runOneClickReleaseDialog() {
        if (projectRoot == null) return;
        JCheckBox bumpPatchCheck = new JCheckBox("Bump Patch Version & Code (+1)", true);
        JCheckBox runTestsCheck = new JCheckBox("Run Unit Tests", true);
        JCheckBox buildApkCheck = new JCheckBox("Build Release APK", true);
        JCheckBox buildAabCheck = new JCheckBox("Build Release AAB", true);
        JCheckBox commitTagCheck = new JCheckBox("Git Commit & Tag", true);
        JCheckBox pushTagsCheck = new JCheckBox("Git Push (--follow-tags)", false);

        JPanel panel = new JPanel(new GridLayout(0, 1, 4, 4));
        panel.add(new JLabel("Select pipeline steps to execute:"));
        panel.add(bumpPatchCheck);
        panel.add(runTestsCheck);
        panel.add(buildApkCheck);
        panel.add(buildAabCheck);
        panel.add(commitTagCheck);
        panel.add(pushTagsCheck);

        int res = JOptionPane.showConfirmDialog(this, panel, "One-Click Full Release Pipeline",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        if (bumpPatchCheck.isSelected()) {
            bumpSemVer(GradleVersionManager.BumpType.PATCH);
        }
        saveVersionToGradle();

        String versionName = versionNameField.getText().trim();
        String versionCode = versionCodeField.getText().trim();

        if (statusCallback != null) statusCallback.onStatus(true, "Full Release Pipeline", true);
        new Thread(() -> {
            boolean ok = true;
            try {
                boolean isWindows = System.getProperty("os.name").toLowerCase().contains("win");
                String gradlew = projectRoot.getAbsolutePath() + "/" + (isWindows ? "gradlew.bat" : "./gradlew");

                List<String> gradleTasks = new ArrayList<>();
                if (runTestsCheck.isSelected()) gradleTasks.add(buildVariantTask("test", "DebugUnitTest"));
                if (buildApkCheck.isSelected()) gradleTasks.add(buildVariantTask("assemble", "Release"));
                if (buildAabCheck.isSelected()) gradleTasks.add(buildVariantTask("bundle", "Release"));

                if (!gradleTasks.isEmpty()) {
                    List<String> cmd = new ArrayList<>();
                    cmd.add(gradlew);
                    cmd.addAll(gradleTasks);
                    int code = ProcessRunner.runCommandSync(cmd.toArray(new String[0]), projectRoot, logCallback);
                    if (code != 0) ok = false;
                }

                if (ok && commitTagCheck.isSelected()) {
                    int c1 = ProcessRunner.runCommandSync(new String[]{"git", "add", currentRelativeVersionPath}, projectRoot, logCallback);
                    int c2 = ProcessRunner.runCommandSync(new String[]{"git", "commit", "-m", "Release v" + versionName + " (code " + versionCode + ")"}, projectRoot, logCallback);
                    int c3 = ProcessRunner.runCommandSync(new String[]{"git", "tag", "v" + versionName}, projectRoot, logCallback);
                    if (c1 != 0 || c2 != 0 || c3 != 0) ok = false;
                }

                if (ok && pushTagsCheck.isSelected()) {
                    int p = ProcessRunner.runCommandSync(new String[]{"git", "push", "--follow-tags"}, projectRoot, logCallback);
                    if (p != 0) ok = false;
                }

                if (ok && (buildApkCheck.isSelected() || buildAabCheck.isSelected())) {
                    if (onBuildSuccessCallback != null) SwingUtilities.invokeLater(onBuildSuccessCallback);
                    ReleaseToolsService.recordCurrentArtifactSizes(projectRoot);
                }
            } finally {
                if (statusCallback != null) statusCallback.onStatus(false, "Full Release Pipeline", ok);
            }
        }).start();
    }

    private void gitCommitAndTag() {
        if (projectRoot == null) return;
        String versionName = versionNameField.getText().trim();
        String versionCode = versionCodeField.getText().trim();

        int confirm = JOptionPane.showConfirmDialog(this,
            "Create git commit and tag for v" + versionName + " (code " + versionCode + ")?",
            "Confirm Git Commit", JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) return;

        if (statusCallback != null) statusCallback.onStatus(true, "Git Commit & Tag", true);
        new Thread(() -> {
            boolean ok = true;
            try {
                int c1 = ProcessRunner.runCommandSync(new String[]{"git", "add", currentRelativeVersionPath}, projectRoot, logCallback);
                int c2 = ProcessRunner.runCommandSync(new String[]{"git", "commit", "-m", "Release v" + versionName + " (code " + versionCode + ")"}, projectRoot, logCallback);
                int c3 = ProcessRunner.runCommandSync(new String[]{"git", "tag", "v" + versionName}, projectRoot, logCallback);
                ok = (c1 == 0 && c2 == 0 && c3 == 0);
            } finally {
                if (statusCallback != null) statusCallback.onStatus(false, "Git Commit & Tag", ok);
            }
        }).start();
    }

    private void openFolder(String preferredPath, String fallbackPath, String displayName) {
        if (projectRoot == null) return;
        File dir = preferredPath.isEmpty() ? projectRoot : new File(projectRoot, preferredPath);
        if (!dir.exists() && !preferredPath.isEmpty()) {
            dir = new File(projectRoot, fallbackPath);
        }
        try {
            if (dir.exists()) {
                Desktop.getDesktop().open(dir);
                log("📂 Opened " + displayName + " folder: " + dir.getAbsolutePath());
            } else {
                log("⚠️ " + displayName + " folder does not exist yet. Run build first.");
            }
        } catch (Exception e) {
            log("❌ Could not open folder: " + e.getMessage());
        }
    }

    private void log(String message) {
        if (logCallback != null) {
            logCallback.accept(message);
        }
    }
}
