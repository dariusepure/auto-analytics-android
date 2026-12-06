package com.dariusepure.releasehub.util;

@FunctionalInterface
public interface StatusCallback {
    void onStatus(boolean running, String taskName, boolean success);
}
