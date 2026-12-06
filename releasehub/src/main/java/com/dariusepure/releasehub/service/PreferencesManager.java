package com.dariusepure.releasehub.service;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.prefs.Preferences;

public class PreferencesManager {
    private static final Preferences PREFS = Preferences.userNodeForPackage(PreferencesManager.class);
    private static final String KEY_RECENT_PROJECTS = "recent_projects";
    private static final String KEY_SIZE_PREFIX = "artifact_size_";
    private static final int MAX_RECENT = 8;

    public static List<String> getRecentProjects() {
        String raw = PREFS.get(KEY_RECENT_PROJECTS, "");
        List<String> list = new ArrayList<>();
        if (raw == null || raw.trim().isEmpty()) {
            return list;
        }
        for (String path : raw.split("\\|")) {
            String trimmed = path.trim();
            if (!trimmed.isEmpty() && new File(trimmed).exists() && !list.contains(trimmed)) {
                list.add(trimmed);
            }
        }
        return list;
    }

    public static void addRecentProject(String path) {
        if (path == null || path.trim().isEmpty()) return;
        List<String> list = getRecentProjects();
        list.remove(path);
        list.add(0, path);
        while (list.size() > MAX_RECENT) {
            list.remove(list.size() - 1);
        }
        PREFS.put(KEY_RECENT_PROJECTS, String.join("|", list));
    }

    public static long getLastArtifactSize(String projectPath, String artifactKey) {
        if (projectPath == null || artifactKey == null) return -1L;
        String key = KEY_SIZE_PREFIX + Integer.toHexString((projectPath + "::" + artifactKey).hashCode());
        return PREFS.getLong(key, -1L);
    }

    public static void saveArtifactSize(String projectPath, String artifactKey, long sizeBytes) {
        if (projectPath == null || artifactKey == null || sizeBytes <= 0) return;
        String key = KEY_SIZE_PREFIX + Integer.toHexString((projectPath + "::" + artifactKey).hashCode());
        PREFS.putLong(key, sizeBytes);
    }
}
