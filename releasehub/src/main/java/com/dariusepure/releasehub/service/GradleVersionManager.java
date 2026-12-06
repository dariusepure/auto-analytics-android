package com.dariusepure.releasehub.service;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class GradleVersionManager {

    public enum BumpType {
        MAJOR, MINOR, PATCH
    }

    public static class VersionInfo {
        public String versionCode = "";
        public String versionName = "";
        public String fileName = "";
        public String relativePath = "app/build.gradle.kts";
        public boolean success = false;
        public String message = "";
    }

    private static final Pattern[] CODE_PATTERNS = {
        Pattern.compile("(versionCode\\s*=\\s*)(\\d+)"),
        Pattern.compile("(versionCode\\s+)(\\d+)"),
        Pattern.compile("(VERSION_CODE\\s*=\\s*)(\\d+)"),
        Pattern.compile("(versionCode\\s*=\\s*\")(\\d+)(\")")
    };

    private static final Pattern[] NAME_PATTERNS = {
        Pattern.compile("(versionName\\s*=\\s*\")([^\"]+)(\")"),
        Pattern.compile("(versionName\\s+['\"])([^'\"]+)(['\"])"),
        Pattern.compile("(VERSION_NAME\\s*=\\s*)([^\\s\\r\\n]+)")
    };

    public static File getBuildGradleFile(File projectRoot) {
        if (projectRoot == null) return null;
        String[] candidates = {
            "app/build.gradle.kts",
            "app/build.gradle",
            "gradle/libs.versions.toml",
            "gradle.properties"
        };
        for (String rel : candidates) {
            File f = new File(projectRoot, rel);
            if (f.exists() && hasVersionFields(f)) {
                return f;
            }
        }
        File kts = new File(projectRoot, "app/build.gradle.kts");
        if (kts.exists()) return kts;
        File groovy = new File(projectRoot, "app/build.gradle");
        if (groovy.exists()) return groovy;
        return null;
    }

    private static boolean hasVersionFields(File file) {
        try {
            String content = Files.readString(file.toPath(), StandardCharsets.UTF_8);
            for (Pattern p : CODE_PATTERNS) {
                if (p.matcher(content).find()) return true;
            }
        } catch (Exception ignored) {}
        return false;
    }

    public static String getRelativePath(File projectRoot, File target) {
        if (projectRoot == null || target == null) return "app/build.gradle.kts";
        return projectRoot.toPath().relativize(target.toPath()).toString().replace("\\", "/");
    }

    public static VersionInfo loadVersion(File projectRoot) {
        VersionInfo info = new VersionInfo();
        File gradleFile = getBuildGradleFile(projectRoot);
        if (gradleFile == null || !gradleFile.exists()) {
            info.message = "❌ Error: No build.gradle(.kts), libs.versions.toml, or gradle.properties with versionCode found.";
            return info;
        }

        try {
            String content = Files.readString(gradleFile.toPath(), StandardCharsets.UTF_8);
            info.fileName = gradleFile.getName();
            info.relativePath = getRelativePath(projectRoot, gradleFile);

            for (Pattern p : CODE_PATTERNS) {
                Matcher m = p.matcher(content);
                if (m.find()) {
                    info.versionCode = m.group(2);
                    break;
                }
            }

            for (Pattern p : NAME_PATTERNS) {
                Matcher m = p.matcher(content);
                if (m.find()) {
                    info.versionName = m.group(2);
                    break;
                }
            }

            info.success = true;
            info.message = "🔄 Loaded version from " + info.relativePath
                + " (Code: " + info.versionCode + ", Name: " + info.versionName + ")";
        } catch (Exception e) {
            info.message = "❌ Failed to load version: " + e.getMessage();
        }
        return info;
    }

    public static String saveVersion(File projectRoot, String newCode, String newName) {
        File gradleFile = getBuildGradleFile(projectRoot);
        if (gradleFile == null || !gradleFile.exists()) {
            return "❌ Error: Version config file not found.";
        }

        if (newCode == null || newCode.trim().isEmpty() || newName == null || newName.trim().isEmpty()) {
            return "❌ Error: Version code and name cannot be empty.";
        }

        String cleanCode = newCode.trim();
        String cleanName = newName.trim();
        try {
            Integer.parseInt(cleanCode);
        } catch (NumberFormatException e) {
            return "❌ Error: Version code must be an integer.";
        }

        try {
            String content = Files.readString(gradleFile.toPath(), StandardCharsets.UTF_8);
            String updated = content;

            for (Pattern p : CODE_PATTERNS) {
                Matcher m = p.matcher(updated);
                if (m.find()) {
                    if (m.groupCount() == 3) {
                        updated = m.replaceFirst(Matcher.quoteReplacement(m.group(1) + cleanCode + m.group(3)));
                    } else {
                        updated = m.replaceFirst(Matcher.quoteReplacement(m.group(1) + cleanCode));
                    }
                    break;
                }
            }

            for (Pattern p : NAME_PATTERNS) {
                Matcher m = p.matcher(updated);
                if (m.find()) {
                    if (m.groupCount() == 3) {
                        updated = m.replaceFirst(Matcher.quoteReplacement(m.group(1) + cleanName + m.group(3)));
                    } else {
                        updated = m.replaceFirst(Matcher.quoteReplacement(m.group(1) + cleanName));
                    }
                    break;
                }
            }

            Files.writeString(gradleFile.toPath(), updated, StandardCharsets.UTF_8);
            return "💾 Updated " + getRelativePath(projectRoot, gradleFile)
                + " -> Code: " + cleanCode + ", Name: " + cleanName;
        } catch (Exception e) {
            return "❌ Failed to save version: " + e.getMessage();
        }
    }

    public static String bumpVersionName(String current, BumpType type) {
        if (current == null || current.trim().isEmpty()) {
            return "1.0.0";
        }
        String trimmed = current.trim();
        String suffix = "";
        int dashIdx = trimmed.indexOf('-');
        if (dashIdx > 0) {
            suffix = trimmed.substring(dashIdx);
            trimmed = trimmed.substring(0, dashIdx);
        }

        String[] parts = trimmed.split("\\.");
        int major = parsePart(parts, 0);
        int minor = parsePart(parts, 1);
        int patch = parsePart(parts, 2);

        switch (type) {
            case MAJOR:
                major += 1;
                minor = 0;
                patch = 0;
                break;
            case MINOR:
                minor += 1;
                patch = 0;
                break;
            case PATCH:
                patch += 1;
                break;
        }
        return major + "." + minor + "." + patch + suffix;
    }

    private static int parsePart(String[] parts, int idx) {
        if (idx >= parts.length) return 0;
        try {
            return Integer.parseInt(parts[idx].replaceAll("[^0-9]", ""));
        } catch (Exception e) {
            return 0;
        }
    }

    public static List<String> detectBuildFlavors(File projectRoot) {
        Set<String> flavors = new LinkedHashSet<>();
        if (projectRoot == null) return new ArrayList<>(flavors);

        File[] candidates = {
            new File(projectRoot, "app/build.gradle.kts"),
            new File(projectRoot, "app/build.gradle")
        };
        for (File f : candidates) {
            if (!f.exists()) continue;
            try {
                String content = Files.readString(f.toPath(), StandardCharsets.UTF_8);
                int idx = content.indexOf("productFlavors");
                if (idx >= 0) {
                    String section = content.substring(idx, Math.min(content.length(), idx + 2500));
                    Matcher kts = Pattern.compile("create\\(\"([a-zA-Z0-9_]+)\"\\)").matcher(section);
                    while (kts.find()) {
                        flavors.add(kts.group(1));
                    }
                    Matcher groovy = Pattern.compile("(?m)^\\s*([a-zA-Z][a-zA-Z0-9_]*)\\s*\\{").matcher(section);
                    while (groovy.find()) {
                        String name = groovy.group(1);
                        if (!name.equals("productFlavors") && !name.equals("dimension")) {
                            flavors.add(name);
                        }
                    }
                }
            } catch (Exception ignored) {}
        }
        return new ArrayList<>(flavors);
    }

    public static String capitalize(String s) {
        if (s == null || s.isEmpty()) return "";
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
