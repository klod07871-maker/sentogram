package com.sintrogram.messenger;

import android.content.Context;
import android.content.SharedPreferences;

import org.telegram.messenger.ApplicationLoader;

/** SintroGram's own settings. */
public final class SintroConfig {
    public static final String GHOST_TYPING = "ghostTyping";
    public static final String GHOST_READ = "ghostRead";
    public static final String GHOST_OFFLINE = "ghostOffline";
    public static final String GHOST_STORIES = "ghostStories";
    public static final String DESIGN = "sintroDesign";
    public static final String COMMANDS = "textCommands";
    public static final String NEON = "neonUi";
    public static final String NEON_APPLIED = "neonApplied";
    public static final String DELETED = "keepDeleted";

    private static SharedPreferences prefs;

    private SintroConfig() {
    }

    static SharedPreferences prefs() {
        if (prefs == null && ApplicationLoader.applicationContext != null) {
            prefs = ApplicationLoader.applicationContext.getSharedPreferences("sintrogram", Context.MODE_PRIVATE);
        }
        return prefs;
    }

    public static boolean get(String key) {
        boolean def = DESIGN.equals(key) || COMMANDS.equals(key) || DELETED.equals(key) || NEON.equals(key);
        SharedPreferences p = prefs();
        return p == null ? def : p.getBoolean(key, def);
    }

    public static void set(String key, boolean value) {
        SharedPreferences p = prefs();
        if (p != null) {
            p.edit().putBoolean(key, value).apply();
        }
    }

    public static String getString(String key) {
        SharedPreferences p = prefs();
        return p == null ? "" : p.getString(key, "");
    }

    public static void setString(String key, String value) {
        SharedPreferences p = prefs();
        if (p != null) {
            p.edit().putString(key, value).apply();
        }
    }
}
