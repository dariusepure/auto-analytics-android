package com.dariusepure.releasehub;

import com.dariusepure.releasehub.service.PreferencesManager;
import com.dariusepure.releasehub.service.ProcessRunner;
import com.dariusepure.releasehub.theme.ThemeManager;
import com.dariusepure.releasehub.ui.ChangelogPanel;
import com.dariusepure.releasehub.ui.GitPanel;
import com.dariusepure.releasehub.ui.InspectorPanel;
import com.dariusepure.releasehub.ui.LogsPanel;
import com.dariusepure.releasehub.ui.ReleasePanel;
import com.dariusepure.releasehub.util.AppIconLoader;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.util.List;

public class ReleaseManagerApp extends JFrame {
    private JTextField pathField;
    private JComboBox<String> recentProjectsCombo;
    private boolean updatingCombo = false;
    private JLabel headerIconLabel;
    private File projectRoot;

    private ReleasePanel releasePanel;
    private InspectorPanel inspectorPanel;
    private ChangelogPanel changelogPanel;
    private LogsPanel logsPanel;
    private GitPanel gitPanel;

    private JLabel statusLabel;
    private JProgressBar progressBar;
    private JButton stopTaskButton;

    public ReleaseManagerApp() {
        String appVersion = "2.0.0";
        try {
            String ver = getClass().getPackage().getImplementationVersion();
            if (ver != null && !ver.isEmpty()) {
                appVersion = ver;
            }
        } catch (Exception ignored) {}

        setTitle("ReleaseHub v" + appVersion + " — Android Release Studio");
        setSize(1080, 790);
        setMinimumSize(new Dimension(900, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        ThemeManager.setupFlatLaf();
        setupFrameBackground();
        initComponents();

        // Default project root detection
        List<String> recent = PreferencesManager.getRecentProjects();
        File defaultProj = new File(System.getProperty("user.dir"));
        if (!recent.isEmpty()) {
            setProjectRoot(new File(recent.get(0)));
        } else if (new File(defaultProj, "releasehub").exists()) {
            setProjectRoot(defaultProj);
        } else if (defaultProj.getParentFile() != null && new File(defaultProj.getParentFile(), "app/build.gradle.kts").exists()) {
            setProjectRoot(defaultProj.getParentFile());
        } else {
            setProjectRoot(new File("D:/Android Studio/Auto Analytics"));
        }

        updateAppIcon();
    }

    private void setupFrameBackground() {
        getContentPane().setBackground(ThemeManager.DARK_BG);
        if (getRootPane() != null) {
            getRootPane().setBackground(ThemeManager.DARK_BG);
        }
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Top Header Bar: App Icon, Recent Projects Dropdown, Path Field, Browse
        JPanel topPanel = new JPanel(new BorderLayout(8, 8));
        topPanel.setBackground(ThemeManager.SIDEBAR_BG);
        topPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, ThemeManager.BORDER_COLOR),
            new EmptyBorder(10, 12, 10, 12)
        ));

        JPanel westPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        westPanel.setOpaque(false);

        headerIconLabel = new JLabel();
        westPanel.add(headerIconLabel);

        JLabel rootLabel = new JLabel("Project:");
        rootLabel.setFont(rootLabel.getFont().deriveFont(Font.BOLD, 13f));
        rootLabel.setForeground(ThemeManager.ACCENT_SKY);
        westPanel.add(rootLabel);

        recentProjectsCombo = new JComboBox<>();
        recentProjectsCombo.setPreferredSize(new Dimension(210, 30));
        recentProjectsCombo.setToolTipText("Switch between recent projects");
        recentProjectsCombo.addActionListener(e -> {
            if (!updatingCombo) {
                String selected = (String) recentProjectsCombo.getSelectedItem();
                if (selected != null && !selected.isEmpty()) {
                    File f = new File(selected);
                    if (f.exists() && (projectRoot == null || !f.getAbsolutePath().equals(projectRoot.getAbsolutePath()))) {
                        setProjectRoot(f);
                    }
                }
            }
        });
        westPanel.add(recentProjectsCombo);

        topPanel.add(westPanel, BorderLayout.WEST);

        pathField = ThemeManager.createStyledTextField();
        pathField.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        pathField.addActionListener(e -> {
            File f = new File(pathField.getText().trim());
            if (f.exists() && f.isDirectory()) {
                setProjectRoot(f);
            }
        });
        topPanel.add(pathField, BorderLayout.CENTER);

        JButton browseButton = ThemeManager.createPrimaryButton("📂 Browse...");
        browseButton.addActionListener(e -> chooseProjectFolder());
        topPanel.add(browseButton, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // Panels
        logsPanel = new LogsPanel();
        releasePanel = new ReleasePanel(logsPanel::log, this::setTaskRunning);
        inspectorPanel = new InspectorPanel(logsPanel::log, this::setTaskRunning);
        changelogPanel = new ChangelogPanel(logsPanel::log, this::setTaskRunning);
        gitPanel = new GitPanel(logsPanel::log, this::setTaskRunning);

        releasePanel.setOnBuildSuccessCallback(() -> {
            if (inspectorPanel != null) inspectorPanel.refreshArtifacts();
        });

        // Categories Sidebar (Left) & Content Panel (Right)
        String[] categories = {
            "🚀 Release & Build",
            "🔍 Inspector & Checks",
            "📝 Changelog & GitHub",
            "🌿 Git Studio",
            "📜 Execution Logs"
        };

        JList<String> categoryList = new JList<>(categories);
        categoryList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        categoryList.setSelectedIndex(0);
        categoryList.setBackground(ThemeManager.SIDEBAR_BG);
        categoryList.setForeground(ThemeManager.TEXT_PRIMARY);
        categoryList.setFixedCellHeight(42);
        categoryList.setCellRenderer(new SidebarCellRenderer());

        JPanel cardContainer = new JPanel(new CardLayout());
        cardContainer.setBackground(ThemeManager.DARK_BG);
        cardContainer.add(releasePanel, "RELEASE");
        cardContainer.add(inspectorPanel, "INSPECTOR");
        cardContainer.add(changelogPanel, "CHANGELOG");
        cardContainer.add(gitPanel, "GIT");
        cardContainer.add(logsPanel, "LOGS");

        categoryList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                CardLayout cl = (CardLayout) cardContainer.getLayout();
                int idx = categoryList.getSelectedIndex();
                if (idx == 0) cl.show(cardContainer, "RELEASE");
                else if (idx == 1) cl.show(cardContainer, "INSPECTOR");
                else if (idx == 2) cl.show(cardContainer, "CHANGELOG");
                else if (idx == 3) cl.show(cardContainer, "GIT");
                else if (idx == 4) cl.show(cardContainer, "LOGS");
            }
        });

        JPanel leftSidebar = new JPanel(new BorderLayout());
        leftSidebar.setBackground(ThemeManager.SIDEBAR_BG);
        leftSidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, ThemeManager.BORDER_COLOR));
        JLabel navTitle = new JLabel("  NAVIGATION");
        navTitle.setFont(new Font("SansSerif", Font.BOLD, 11));
        navTitle.setForeground(ThemeManager.TEXT_MUTED);
        navTitle.setBorder(new EmptyBorder(12, 8, 8, 8));
        leftSidebar.add(navTitle, BorderLayout.NORTH);

        JScrollPane navScroll = new JScrollPane(categoryList);
        navScroll.setBorder(null);
        navScroll.setBackground(ThemeManager.SIDEBAR_BG);
        leftSidebar.add(navScroll, BorderLayout.CENTER);
        leftSidebar.setPreferredSize(new Dimension(225, 0));

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftSidebar, cardContainer);
        splitPane.setDividerLocation(225);
        splitPane.setDividerSize(4);
        splitPane.setBackground(ThemeManager.DARK_BG);
        splitPane.setBorder(null);

        add(splitPane, BorderLayout.CENTER);

        // Bottom Status Bar with Stop Button & Progress Bar
        JPanel statusBar = new JPanel(new BorderLayout(10, 0));
        statusBar.setBackground(ThemeManager.SIDEBAR_BG);
        statusBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, ThemeManager.BORDER_COLOR),
            new EmptyBorder(7, 12, 7, 12)
        ));

        statusLabel = new JLabel("✨ Ready — Select a project root to begin");
        statusLabel.setForeground(ThemeManager.TEXT_PRIMARY);
        statusLabel.setFont(statusLabel.getFont().deriveFont(Font.BOLD, 12f));
        statusBar.add(statusLabel, BorderLayout.CENTER);

        JPanel rightStatus = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightStatus.setOpaque(false);

        stopTaskButton = ThemeManager.createDangerButton("🛑 Stop");
        stopTaskButton.setEnabled(false);
        stopTaskButton.setToolTipText("Stop currently running Gradle / CLI process");
        stopTaskButton.addActionListener(e -> ProcessRunner.cancelCurrentProcess(logsPanel::log));
        rightStatus.add(stopTaskButton);

        progressBar = new JProgressBar();
        progressBar.setIndeterminate(false);
        progressBar.setPreferredSize(new Dimension(190, 18));
        progressBar.setStringPainted(true);
        progressBar.setString("Idle");
        rightStatus.add(progressBar);

        statusBar.add(rightStatus, BorderLayout.EAST);
        add(statusBar, BorderLayout.SOUTH);
    }

    public void setTaskRunning(boolean running, String taskName, boolean success) {
        SwingUtilities.invokeLater(() -> {
            progressBar.setIndeterminate(running);
            stopTaskButton.setEnabled(running);
            if (running) {
                progressBar.setString(taskName);
                statusLabel.setText("⏳ " + taskName + " in progress...");
                statusLabel.setForeground(ThemeManager.ACCENT_AMBER);
            } else if (success) {
                progressBar.setString("Done");
                statusLabel.setText("✅ " + taskName + " completed successfully.");
                statusLabel.setForeground(ThemeManager.ACCENT_GREEN);
            } else {
                progressBar.setString("Failed");
                statusLabel.setText("❌ " + taskName + " failed or stopped. Check Execution Logs.");
                statusLabel.setForeground(ThemeManager.ACCENT_RED);
            }
        });
    }

    private void updateAppIcon() {
        Image appIcon = AppIconLoader.loadAppIcon(projectRoot);
        if (appIcon != null) {
            setIconImage(appIcon);
            if (headerIconLabel != null) {
                Image scaled = appIcon.getScaledInstance(28, 28, Image.SCALE_SMOOTH);
                headerIconLabel.setIcon(new ImageIcon(scaled));
            }
        }
    }

    private void chooseProjectFolder() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (projectRoot != null) {
            chooser.setCurrentDirectory(projectRoot);
        }
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            setProjectRoot(chooser.getSelectedFile());
        }
    }

    private void setProjectRoot(File dir) {
        this.projectRoot = dir;
        pathField.setText(dir.getAbsolutePath());
        if (dir.exists()) {
            PreferencesManager.addRecentProject(dir.getAbsolutePath());
            refreshRecentCombo(dir.getAbsolutePath());
        }
        if (logsPanel != null) {
            logsPanel.log("📁 Project root set to: " + dir.getAbsolutePath());
        }
        updateAppIcon();

        if (releasePanel != null) releasePanel.setProjectRoot(dir);
        if (inspectorPanel != null) inspectorPanel.setProjectRoot(dir);
        if (changelogPanel != null) changelogPanel.setProjectRoot(dir);
        if (gitPanel != null) gitPanel.setProjectRoot(dir);
    }

    private void refreshRecentCombo(String currentPath) {
        updatingCombo = true;
        try {
            recentProjectsCombo.removeAllItems();
            for (String p : PreferencesManager.getRecentProjects()) {
                recentProjectsCombo.addItem(p);
            }
            recentProjectsCombo.setSelectedItem(currentPath);
        } finally {
            updatingCombo = false;
        }
    }

    private static class SidebarCellRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            lbl.setFont(new Font("SansSerif", isSelected ? Font.BOLD : Font.PLAIN, 13));
            if (isSelected) {
                lbl.setBackground(ThemeManager.PRIMARY_BLUE);
                lbl.setForeground(Color.WHITE);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 4, 0, 0, ThemeManager.ACCENT_SKY),
                    new EmptyBorder(6, 10, 6, 10)
                ));
            } else {
                lbl.setBackground(ThemeManager.SIDEBAR_BG);
                lbl.setForeground(ThemeManager.TEXT_MUTED);
                lbl.setBorder(new EmptyBorder(6, 14, 6, 10));
            }
            return lbl;
        }
    }

    public static void main(String[] args) {
        ThemeManager.setupFlatLaf();
        SwingUtilities.invokeLater(() -> new ReleaseManagerApp().setVisible(true));
    }
}
