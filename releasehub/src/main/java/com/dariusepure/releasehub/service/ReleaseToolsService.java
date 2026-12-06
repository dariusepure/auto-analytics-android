package com.dariusepure.releasehub.service;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class ReleaseToolsService {

    public static class ArtifactInfo {
        public final File file;
        public final String type;
        public final long sizeBytes;
        public final long deltaBytes;

        public ArtifactInfo(File file, String type, long sizeBytes, long deltaBytes) {
            this.file = file;
            this.type = type;
            this.sizeBytes = sizeBytes;
            this.deltaBytes = deltaBytes;
        }
    }

    public static List<ArtifactInfo> inspectArtifacts(File projectRoot) {
        List<ArtifactInfo> results = new ArrayList<>();
        if (projectRoot == null) return results;

        File apkDir = new File(projectRoot, "app/build/outputs/apk");
        File aabDir = new File(projectRoot, "app/build/outputs/bundle");

        List<File> found = new ArrayList<>();
        collectFiles(apkDir, ".apk", found);
        collectFiles(aabDir, ".aab", found);

        found.sort(Comparator.comparingLong(File::lastModified).reversed());
        String rootPath = projectRoot.getAbsolutePath();

        for (File f : found) {
            String name = f.getName().toLowerCase(Locale.ROOT);
            String type = name.endsWith(".aab") ? "AAB" : "APK";
            long size = f.length();
            String key = type + "_" + f.getName();
            long prev = PreferencesManager.getLastArtifactSize(rootPath, key);
            long delta = (prev > 0) ? (size - prev) : 0;
            results.add(new ArtifactInfo(f, type, size, delta));
        }
        return results;
    }

    public static void recordCurrentArtifactSizes(File projectRoot) {
        if (projectRoot == null) return;
        String rootPath = projectRoot.getAbsolutePath();
        for (ArtifactInfo info : inspectArtifacts(projectRoot)) {
            String key = info.type + "_" + info.file.getName();
            PreferencesManager.saveArtifactSize(rootPath, key, info.sizeBytes);
        }
    }

    private static void collectFiles(File dir, String ext, List<File> out) {
        if (dir == null || !dir.exists() || !dir.isDirectory()) return;
        File[] children = dir.listFiles();
        if (children == null) return;
        for (File c : children) {
            if (c.isDirectory()) {
                collectFiles(c, ext, out);
            } else if (c.getName().toLowerCase(Locale.ROOT).endsWith(ext)) {
                out.add(c);
            }
        }
    }

    public static String formatSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        double kb = bytes / 1024.0;
        if (kb < 1024) return String.format(Locale.US, "%.1f KB", kb);
        double mb = kb / 1024.0;
        return String.format(Locale.US, "%.2f MB", mb);
    }

    public static String formatDelta(long deltaBytes) {
        if (deltaBytes == 0) return "no change";
        String sign = deltaBytes > 0 ? "+" : "-";
        return sign + formatSize(Math.abs(deltaBytes));
    }

    public static List<String> getConnectedAdbDevices(File projectRoot) {
        List<String> devices = new ArrayList<>();
        ProcessRunner.CommandResult res = ProcessRunner.runCommandCapture(new String[]{"adb", "devices"}, projectRoot);
        if (res.exitCode != 0) return devices;
        for (String line : res.output.split("\\R")) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty() && !trimmed.startsWith("List of devices") && trimmed.contains("\tdevice")) {
                devices.add(trimmed.split("\\s+")[0]);
            }
        }
        return devices;
    }

    public static List<String> runPreReleaseChecks(File projectRoot) {
        List<String> report = new ArrayList<>();
        if (projectRoot == null) {
            report.add("❌ No project root selected.");
            return report;
        }

        // 1. Git clean check
        ProcessRunner.CommandResult gitRes = ProcessRunner.runCommandCapture(
            new String[]{"git", "status", "--porcelain"}, projectRoot);
        if (gitRes.exitCode == 0) {
            if (gitRes.output.isEmpty()) {
                report.add("✅ Git working tree is clean.");
            } else {
                long count = Arrays.stream(gitRes.output.split("\\R")).filter(s -> !s.trim().isEmpty()).count();
                report.add("⚠️ Git has " + count + " uncommitted change(s).");
            }
        } else {
            report.add("⚠️ Could not check Git status.");
        }

        // 2. Gradle signing & debuggable check
        File gradle = GradleVersionManager.getBuildGradleFile(projectRoot);
        File appGradle = new File(projectRoot, "app/build.gradle.kts");
        if (!appGradle.exists()) appGradle = new File(projectRoot, "app/build.gradle");

        if (appGradle.exists()) {
            try {
                String content = Files.readString(appGradle.toPath(), StandardCharsets.UTF_8);
                if (content.contains("signingConfigs") || content.contains("signingConfig")) {
                    report.add("✅ Signing configuration detected in " + appGradle.getName() + ".");
                } else {
                    report.add("⚠️ No signingConfigs found in " + appGradle.getName() + " (check release signing).");
                }

                if (content.contains("isDebuggable = true") || content.contains("debuggable true")) {
                    report.add("❌ Warning: debuggable=true detected in " + appGradle.getName() + "!");
                } else {
                    report.add("✅ No hardcoded debuggable=true flag found.");
                }
            } catch (Exception e) {
                report.add("⚠️ Could not inspect " + appGradle.getName() + ": " + e.getMessage());
            }
        } else if (gradle != null) {
            report.add("ℹ️ Version file: " + gradle.getName());
        }

        // 3. Keystore properties check
        File keystoreProps = new File(projectRoot, "keystore.properties");
        File keyProps = new File(projectRoot, "key.properties");
        if (keystoreProps.exists() || keyProps.exists()) {
            report.add("✅ Keystore properties file present.");
        } else {
            report.add("ℹ️ No keystore.properties / key.properties in root (may use env vars or local.properties).");
        }

        return report;
    }

    public static String generateChangelog(File projectRoot, String versionName) {
        if (projectRoot == null) return "";

        ProcessRunner.CommandResult tagRes = ProcessRunner.runCommandCapture(
            new String[]{"git", "describe", "--tags", "--abbrev=0"}, projectRoot);
        String range = (tagRes.exitCode == 0 && !tagRes.output.isEmpty())
            ? tagRes.output.trim() + "..HEAD"
            : "-n 20";

        String[] cmd = range.startsWith("-n")
            ? new String[]{"git", "log", "-n", "20", "--pretty=format:%s (%h)"}
            : new String[]{"git", "log", range, "--pretty=format:%s (%h)"};

        ProcessRunner.CommandResult logRes = ProcessRunner.runCommandCapture(cmd, projectRoot);
        List<String> feats = new ArrayList<>();
        List<String> fixes = new ArrayList<>();
        List<String> others = new ArrayList<>();

        if (logRes.exitCode == 0 && !logRes.output.isEmpty()) {
            for (String line : logRes.output.split("\\R")) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) continue;
                String lower = trimmed.toLowerCase(Locale.ROOT);
                if (lower.startsWith("feat:") || lower.startsWith("feat(")) {
                    feats.add("- " + trimmed);
                } else if (lower.startsWith("fix:") || lower.startsWith("fix(")) {
                    fixes.add("- " + trimmed);
                } else {
                    others.add("- " + trimmed);
                }
            }
        }

        StringBuilder md = new StringBuilder();
        md.append("## Release v").append(versionName == null || versionName.isEmpty() ? "1.0.0" : versionName).append("\n\n");
        if (!range.startsWith("-n")) {
            md.append("_Changes since `").append(tagRes.output.trim()).append("`_\n\n");
        }
        if (!feats.isEmpty()) {
            md.append("### ✨ Features\n");
            feats.forEach(s -> md.append(s).append("\n"));
            md.append("\n");
        }
        if (!fixes.isEmpty()) {
            md.append("### 🐛 Bug Fixes\n");
            fixes.forEach(s -> md.append(s).append("\n"));
            md.append("\n");
        }
        if (!others.isEmpty()) {
            md.append("### 🔧 Other Changes\n");
            others.forEach(s -> md.append(s).append("\n"));
            md.append("\n");
        }
        if (feats.isEmpty() && fixes.isEmpty() && others.isEmpty()) {
            md.append("- Maintenance & stability improvements.\n");
        }
        return md.toString().trim();
    }
}
