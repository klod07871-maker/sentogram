package com.sintrogram.messenger;

import app.nimarkogram.messenger.AppConfig;

/** Once after the update: make sure the status line under the chat name is shown. */
public final class SintroStatusFix {
    private SintroStatusFix() {
    }

    public static void run() {
        try {
            if (!SintroConfig.get("statusFix1")) {
                SintroConfig.set("statusFix1", true);
                if (AppConfig.hideActionBarStatus) {
                    AppConfig.toggleHideActionBarStatus();
                }
            }
        } catch (Throwable ignored) {
        }
    }
}
