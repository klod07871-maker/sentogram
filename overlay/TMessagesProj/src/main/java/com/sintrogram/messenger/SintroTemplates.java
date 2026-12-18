package com.sintrogram.messenger;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.Locale;

/** Saved message templates: type ".t name" and it turns into the saved text. */
public final class SintroTemplates {
    private static final String KEY = "templates";

    private SintroTemplates() {
    }

    private static JSONObject read() {
        try {
            String raw = SintroConfig.getString(KEY);
            return new JSONObject(raw.isEmpty() ? "{}" : raw);
        } catch (Exception e) {
            return new JSONObject();
        }
    }

    public static String get(String name) {
        JSONObject json = read();
        String v = json.optString(name.toLowerCase(Locale.ROOT), "");
        return v.isEmpty() ? null : v;
    }

    public static void put(String name, String text) {
        try {
            JSONObject json = read();
            json.put(name.toLowerCase(Locale.ROOT), text);
            SintroConfig.setString(KEY, json.toString());
        } catch (Exception ignored) {
        }
    }

    public static void remove(String name) {
        JSONObject json = read();
        json.remove(name.toLowerCase(Locale.ROOT));
        SintroConfig.setString(KEY, json.toString());
    }

    public static ArrayList<String> names() {
        ArrayList<String> list = new ArrayList<>();
        Iterator<String> it = read().keys();
        while (it.hasNext()) {
            list.add(it.next());
        }
        java.util.Collections.sort(list);
        return list;
    }
}
