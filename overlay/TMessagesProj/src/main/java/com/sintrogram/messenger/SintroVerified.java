package com.sintrogram.messenger;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.Utilities;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashSet;
import java.util.Set;

import app.nimarkogram.messenger.api.dto.BadgeDTO;

/** Accounts marked by the author. The list is verified.json in the project repository. */
public final class SintroVerified {
    private static final String RAW = "https://raw.githubusercontent.com/klod07871-maker/sentogram/main/verified.json";
    public static final BadgeDTO BADGE = new BadgeDTO(SintroBadge.ID, "Lumigram");

    private static volatile Set<Long> users = new HashSet<>();
    private static volatile Set<Long> chats = new HashSet<>();
    private static volatile boolean loaded;
    private static volatile long lastRefresh;

    private SintroVerified() {
    }

    public static boolean has(long id, boolean isUser) {
        if (!loaded) {
            load();
        }
        refresh();
        return (isUser ? users : chats).contains(id);
    }

    private static synchronized void load() {
        if (loaded || ApplicationLoader.applicationContext == null) {
            return;
        }
        loaded = true;
        try {
            SharedPreferences p = ApplicationLoader.applicationContext.getSharedPreferences("sintrogram_verified", Context.MODE_PRIVATE);
            parse(new JSONObject(p.getString("json", "{}")));
        } catch (Throwable ignored) {
        }
    }

    private static void refresh() {
        long now = System.currentTimeMillis();
        if (now - lastRefresh < 10 * 60 * 1000L) {
            return;
        }
        lastRefresh = now;
        Utilities.globalQueue.postRunnable(() -> {
            try {
                HttpURLConnection c = (HttpURLConnection) new URL(RAW).openConnection();
                c.setConnectTimeout(15000);
                c.setReadTimeout(15000);
                if (c.getResponseCode() != 200) {
                    return;
                }
                InputStream in = c.getInputStream();
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buffer = new byte[4096];
                int n;
                while ((n = in.read(buffer)) > 0) {
                    out.write(buffer, 0, n);
                }
                in.close();
                String text = out.toString("UTF-8");
                parse(new JSONObject(text));
                ApplicationLoader.applicationContext.getSharedPreferences("sintrogram_verified", Context.MODE_PRIVATE)
                        .edit().putString("json", text).apply();
            } catch (Throwable ignored) {
            }
        });
    }

    /** Called after the author changed the list from the admin panel. */
    public static void update(JSONObject json) {
        parse(json);
        try {
            ApplicationLoader.applicationContext.getSharedPreferences("sintrogram_verified", Context.MODE_PRIVATE)
                    .edit().putString("json", json.toString()).apply();
        } catch (Throwable ignored) {
        }
    }

    private static void parse(JSONObject json) {
        users = read(json.optJSONArray("users"));
        chats = read(json.optJSONArray("chats"));
    }

    private static Set<Long> read(JSONArray array) {
        Set<Long> set = new HashSet<>();
        if (array != null) {
            for (int i = 0; i < array.length(); i++) {
                set.add(array.optLong(i));
            }
        }
        return set;
    }
}
