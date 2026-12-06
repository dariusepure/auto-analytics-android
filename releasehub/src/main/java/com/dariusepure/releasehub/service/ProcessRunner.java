package com.dariusepure.releasehub.service;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

public class ProcessRunner {

    public static class CommandResult {
        public final int exitCode;
        public final String output;

        public CommandResult(int exitCode, String output) {
            this.exitCode = exitCode;
            this.output = output;
        }
    }

    private static final AtomicReference<Process> activeProcess = new AtomicReference<>();
    private static final AtomicBoolean cancelRequested = new AtomicBoolean(false);

    public static void runCommandAsync(String[] command, File dir, Consumer<String> logCallback) {
        new Thread(() -> runCommandSync(command, dir, logCallback)).start();
    }

    public static int runCommandSync(String[] command, File dir, Consumer<String> logCallback) {
        cancelRequested.set(false);
        try {
            if (logCallback != null) {
                logCallback.accept("⚙️ Running: " + String.join(" ", command));
            }
            ProcessBuilder pb = new ProcessBuilder(command);
            if (dir != null) {
                pb.directory(dir);
            }
            pb.redirectErrorStream(true);
            Process process = pb.start();
            activeProcess.set(process);

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (logCallback != null) {
                        logCallback.accept(line);
                    }
                }
            }

            int exitCode = process.waitFor();
            if (logCallback != null) {
                if (cancelRequested.get()) {
                    logCallback.accept("🛑 Command cancelled by user.");
                } else if (exitCode == 0) {
                    logCallback.accept("✅ Command finished successfully!");
                } else {
                    logCallback.accept("❌ Command failed with exit code: " + exitCode);
                }
            }
            return exitCode;
        } catch (Exception e) {
            if (logCallback != null) {
                if (cancelRequested.get()) {
                    logCallback.accept("🛑 Process stopped.");
                } else {
                    logCallback.accept("❌ Command error: " + e.getMessage());
                }
            }
            return -1;
        } finally {
            activeProcess.set(null);
        }
    }

    public static boolean cancelCurrentProcess(Consumer<String> logCallback) {
        Process process = activeProcess.get();
        if (process != null && process.isAlive()) {
            cancelRequested.set(true);
            try {
                process.descendants().forEach(ProcessHandle::destroyForcibly);
                process.destroyForcibly();
                if (logCallback != null) {
                    logCallback.accept("🛑 Stopping active process...");
                }
                return true;
            } catch (Exception e) {
                if (logCallback != null) {
                    logCallback.accept("⚠️ Failed to stop process: " + e.getMessage());
                }
            }
        }
        return false;
    }

    public static boolean isProcessRunning() {
        Process p = activeProcess.get();
        return p != null && p.isAlive();
    }

    public static CommandResult runCommandCapture(String[] command, File dir) {
        StringBuilder sb = new StringBuilder();
        try {
            ProcessBuilder pb = new ProcessBuilder(command);
            if (dir != null) {
                pb.directory(dir);
            }
            pb.redirectErrorStream(true);
            Process process = pb.start();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line).append("\n");
                }
            }
            int code = process.waitFor();
            return new CommandResult(code, sb.toString().trim());
        } catch (Exception e) {
            return new CommandResult(-1, e.getMessage() != null ? e.getMessage() : "Error");
        }
    }
}
