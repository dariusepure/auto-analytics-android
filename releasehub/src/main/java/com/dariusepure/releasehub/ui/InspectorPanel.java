package com.dariusepure.releasehub.ui;

import com.dariusepure.releasehub.service.ProcessRunner;
import com.dariusepure.releasehub.service.ReleaseToolsService;
import com.dariusepure.releasehub.theme.ThemeManager;
import com.dariusepure.releasehub.util.StatusCallback;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.util.List;
import java.util.function.Consumer;

public class InspectorPanel extends JPanel {
    private File projectRoot;
    private final Consumer<String> logCallback;
    private final StatusCallback statusCallback;

    private final DefaultListModel<String> artifactListModel = new DefaultListModel<>();
    private final JList<String> artifactList = new JList<>(artifactListModel);
    private List<ReleaseToolsService.ArtifactInfo> currentArtifacts = List.of();

    private final JComboBox<String> adbDeviceCombo = new JComboBox<>();
    private final JTextArea checkReportArea;

    public InspectorPanel(Consumer<String> logCallback, StatusCallback statusCallback) {
        this.logCallback = logCallback;
        this.statusCallback = statusCallback;
        this.checkReportArea = ThemeManager.createStyledTextArea();

        setLayout(new BorderLayout(10, 10));
        setBackground(ThemeManager.DARK_BG);
        setBorder(new EmptyBorder(8, 8, 8, 8));

        // Top: Artifact Inspector & ADB Install
        JPanel artifactCard = new JPanel(new BorderLayout(8, 8));
        artifactCard.setBackground(ThemeManager.CARD_BG);
        artifactCard.setBorder(ThemeManager.createCustomTitledBorder("APK / AAB Artifact Inspector & ADB Install"));

        JPanel artifactToolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        artifactToolbar.setOpaque(false);

        JButton refreshBtn = ThemeManager.createPrimaryButton("🔄 Scan Artifacts");
        refreshBtn.addActionListener(e -> refreshArtifacts());
        artifactToolbar.add(refreshBtn);

        JButton baselineBtn = ThemeManager.createColorfulButton("📌 Save Size Baseline", ThemeManager.ACCENT_INDIGO);
        baselineBtn.addActionListener(e -> {
            ReleaseToolsService.recordCurrentArtifactSizes(projectRoot);
            refreshArtifacts();
            log("📌 Saved current APK/AAB sizes as baseline.");
        });
        artifactToolbar.add(baselineBtn);

        JButton refreshAdbBtn = ThemeManager.createSecondaryButton("📱 Scan ADB");
        refreshAdbBtn.addActionListener(e -> refreshAdbDevices());
        artifactToolbar.add(refreshAdbBtn);

        adbDeviceCombo.setPreferredSize(new Dimension(170, 30));
        artifactToolbar.add(adbDeviceCombo);

        JButton installBtn = ThemeManager.createColorfulButton("📲 Install APK", ThemeManager.ACCENT_GREEN);
        installBtn.addActionListener(e -> installSelectedApk());
        artifactToolbar.add(installBtn);

        artifactCard.add(artifactToolbar, BorderLayout.NORTH);

        artifactList.setBackground(ThemeManager.LOG_BG);
        artifactList.setForeground(ThemeManager.TEXT_PRIMARY);
        artifactList.setFont(new Font("Consolas", Font.PLAIN, 12));
        artifactList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane listScroll = new JScrollPane(artifactList);
        listScroll.setPreferredSize(new Dimension(0, 180));
        listScroll.setBorder(BorderFactory.createLineBorder(ThemeManager.BORDER_COLOR, 1));
        artifactCard.add(listScroll, BorderLayout.CENTER);

        // Bottom: Pre-Release Checklist & Lint
        JPanel checksCard = new JPanel(new BorderLayout(8, 8));
        checksCard.setBackground(ThemeManager.CARD_BG);
        checksCard.setBorder(ThemeManager.createCustomTitledBorder("Pre-Release Checklist & Signing Verification"));

        JPanel checksToolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        checksToolbar.setOpaque(false);

        JButton runChecksBtn = ThemeManager.createColorfulButton("🛡️ Run Pre-Release Checks", ThemeManager.ACCENT_SKY);
        runChecksBtn.addActionListener(e -> runChecks());
        checksToolbar.add(runChecksBtn);

        JButton lintBtn = ThemeManager.createColorfulButton("🔎 Run Lint Release", ThemeManager.ACCENT_AMBER);
        lintBtn.addActionListener(e -> runLintRelease());
        checksToolbar.add(lintBtn);

        checksCard.add(checksToolbar, BorderLayout.NORTH);

        JScrollPane reportScroll = new JScrollPane(checkReportArea);
        reportScroll.setBorder(BorderFactory.createLineBorder(ThemeManager.BORDER_COLOR, 1));
        checksCard.add(reportScroll, BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, artifactCard, checksCard);
        split.setDividerLocation(255);
        split.setDividerSize(6);
        split.setBackground(ThemeManager.DARK_BG);
        split.setBorder(null);

        add(split, BorderLayout.CENTER);
    }

    public void setProjectRoot(File dir) {
        this.projectRoot = dir;
        refreshArtifacts();
        refreshAdbDevices();
    }

    public void refreshArtifacts() {
        artifactListModel.clear();
        currentArtifacts = ReleaseToolsService.inspectArtifacts(projectRoot);
        if (currentArtifacts.isEmpty()) {
            artifactListModel.addElement("No .apk or .aab files found in app/build/outputs/. Run a build first.");
            return;
        }
        for (ReleaseToolsService.ArtifactInfo info : currentArtifacts) {
            String sizeStr = ReleaseToolsService.formatSize(info.sizeBytes);
            String deltaStr = info.deltaBytes != 0 ? " (" + ReleaseToolsService.formatDelta(info.deltaBytes) + ")" : "";
            artifactListModel.addElement(String.format("[%s] %s  —  %s%s",
                info.type, info.file.getName(), sizeStr, deltaStr));
        }
        if (!currentArtifacts.isEmpty()) {
            artifactList.setSelectedIndex(0);
        }
    }

    private void refreshAdbDevices() {
        new Thread(() -> {
            List<String> devices = ReleaseToolsService.getConnectedAdbDevices(projectRoot);
            SwingUtilities.invokeLater(() -> {
                adbDeviceCombo.removeAllItems();
                if (devices.isEmpty()) {
                    adbDeviceCombo.addItem("No ADB devices");
                } else {
                    devices.forEach(adbDeviceCombo::addItem);
                }
            });
        }).start();
    }

    private void installSelectedApk() {
        int idx = artifactList.getSelectedIndex();
        if (idx < 0 || idx >= currentArtifacts.size()) {
            log("⚠️ Select an APK artifact from the list first.");
            return;
        }
        ReleaseToolsService.ArtifactInfo info = currentArtifacts.get(idx);
        if (!"APK".equals(info.type)) {
            log("⚠️ Only .apk files can be installed directly via ADB (selected: " + info.file.getName() + ").");
            return;
        }

        String selectedDevice = (String) adbDeviceCombo.getSelectedItem();
        if (selectedDevice == null || selectedDevice.startsWith("No ADB")) {
            log("⚠️ No connected ADB device found. Connect a device with USB debugging enabled.");
            return;
        }

        if (statusCallback != null) statusCallback.onStatus(true, "ADB Install", true);
        new Thread(() -> {
            int code = 1;
            try {
                code = ProcessRunner.runCommandSync(
                    new String[]{"adb", "-s", selectedDevice, "install", "-r", info.file.getAbsolutePath()},
                    projectRoot, logCallback);
            } finally {
                if (statusCallback != null) statusCallback.onStatus(false, "ADB Install", code == 0);
            }
        }).start();
    }

    private void runChecks() {
        checkReportArea.setText("Running pre-release checks...\n");
        new Thread(() -> {
            List<String> report = ReleaseToolsService.runPreReleaseChecks(projectRoot);
            SwingUtilities.invokeLater(() -> {
                checkReportArea.setText(String.join("\n", report) + "\n");
            });
            log("🛡️ Pre-release checks completed.");
        }).start();
    }

    private void runLintRelease() {
        if (projectRoot == null) return;
        if (statusCallback != null) statusCallback.onStatus(true, "Lint Release", true);
        new Thread(() -> {
            int code = 1;
            try {
                boolean isWindows = System.getProperty("os.name").toLowerCase().contains("win");
                String gradlew = isWindows ? "gradlew.bat" : "./gradlew";
                code = ProcessRunner.runCommandSync(
                    new String[]{projectRoot.getAbsolutePath() + "/" + gradlew, "lintRelease"},
                    projectRoot, logCallback);
                int finalCode = code;
                SwingUtilities.invokeLater(() -> checkReportArea.append(
                    finalCode == 0 ? "\n✅ lintRelease passed!\n" : "\n❌ lintRelease failed (exit code " + finalCode + "). Check Execution Logs.\n"
                ));
            } finally {
                if (statusCallback != null) statusCallback.onStatus(false, "Lint Release", code == 0);
            }
        }).start();
    }

    private void log(String msg) {
        if (logCallback != null) logCallback.accept(msg);
    }
}
