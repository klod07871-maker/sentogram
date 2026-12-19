package com.sintrogram.messenger;

import android.util.Base64;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.Utilities;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.LaunchActivity;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * verified.json in the project repository. Everyone reads it; only the holder of a GitHub token
 * with write access to the repository (the author) can change it.
 */
public final class SintroCloud {
    private static final String RAW = "https://raw.githubusercontent.com/klod07871-maker/sentogram/main/verified.json";
    private static final String API = "https://api.github.com/repos/klod07871-maker/sentogram/contents/verified.json";
    public static final String TOKEN = "githubToken";

    private static long lastRefresh;
    private static volatile JSONObject data;

    public interface Edit {
        void apply(JSONObject json) throws Exception;
    }

    private SintroCloud() {
    }

    private static JSONObject data() {
        if (data == null) {
            try {
                String cached = SintroConfig.getString("cloud");
                data = new JSONObject(cached.isEmpty() ? "{}" : cached);
            } catch (Exception e) {
                data = new JSONObject();
            }
        }
        return data;
    }

    public static List<Long> list(String key) {
        ArrayList<Long> result = new ArrayList<>();
        JSONArray array = data().optJSONArray(key);
        if (array != null) {
            for (int i = 0; i < array.length(); i++) {
                result.add(array.optLong(i));
            }
        }
        return result;
    }

    /** Entries of the showcase: [{"d": date, "t": text}], newest first. */
    public static JSONArray showcase() {
        refresh(false);
        JSONArray array = data().optJSONArray("showcase");
        return array != null ? array : new JSONArray();
    }

    public static boolean isVerified(long id, boolean isUser) {
        refresh(false);
        JSONArray array = data().optJSONArray(isUser ? "users" : "chats");
        if (array != null) {
            for (int i = 0; i < array.length(); i++) {
                if (array.optLong(i) == id) {
                    return true;
                }
            }
        }
        return false;
    }

    public static synchronized void refresh(boolean force) {
        long now = System.currentTimeMillis();
        if (!force && now - lastRefresh < 10 * 60 * 1000L) {
            return;
        }
        lastRefresh = now;
        Utilities.globalQueue.postRunnable(() -> {
            try {
                HttpURLConnection c = (HttpURLConnection) new URL(RAW).openConnection();
                c.setConnectTimeout(15000);
                c.setReadTimeout(15000);
                if (c.getResponseCode() == 200) {
                    store(new JSONObject(read(c.getInputStream())));
                }
                c.disconnect();
            } catch (Exception e) {
                FileLog.e(e);
            }
        });
    }

    private static void store(JSONObject json) {
        data = json;
        SintroConfig.setString("cloud", json.toString());
        SintroVerified.update(json);
        AndroidUtilities.runOnUIThread(() -> {
            for (int a = 0; a < UserConfig.MAX_ACCOUNT_COUNT; a++) {
                if (UserConfig.getInstance(a).isClientActivated()) {
                    NotificationCenter.getInstance(a).postNotificationName(NotificationCenter.updateInterfaces, MessagesController.UPDATE_MASK_EMOJI_STATUS);
                }
            }
            showAnnouncement();
        }, 1500);
    }

    private static void showAnnouncement() {
        String text = data().optString("announcement", "");
        if (text.isEmpty() || text.equals(SintroConfig.getString("seenAnnouncement"))) {
            return;
        }
        BaseFragment fragment = LaunchActivity.getSafeLastFragment();
        if (fragment == null || fragment.getParentActivity() == null) {
            return;
        }
        SintroConfig.setString("seenAnnouncement", text);
        AlertDialog.Builder builder = new AlertDialog.Builder(fragment.getParentActivity());
        builder.setTitle("kaonGram");
        builder.setMessage(text);
        builder.setPositiveButton("OK", null);
        fragment.showDialog(builder.create());
    }

    /** Reads the file from GitHub, applies the edit and commits it. The callback gets null on success. */
    public static void edit(Edit edit, Utilities.Callback<String> done) {
        String token = SintroConfig.getString(TOKEN);
        if (token.isEmpty()) {
            done.run("Сначала вставь GitHub токен");
            return;
        }
        Utilities.globalQueue.postRunnable(() -> {
            String error = null;
            try {
                HttpURLConnection get = open(token, "GET");
                if (get.getResponseCode() != 200) {
                    throw new Exception("GitHub " + get.getResponseCode() + ": проверь токен");
                }
                JSONObject file = new JSONObject(read(get.getInputStream()));
                JSONObject json = new JSONObject(new String(Base64.decode(file.getString("content"), Base64.DEFAULT), StandardCharsets.UTF_8));
                edit.apply(json);
                JSONObject body = new JSONObject();
                body.put("message", "Update verified list from kaonGram");
                body.put("sha", file.getString("sha"));
                body.put("content", Base64.encodeToString(json.toString(2).getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP));
                HttpURLConnection put = open(token, "PUT");
                put.setDoOutput(true);
                try (OutputStream out = put.getOutputStream()) {
                    out.write(body.toString().getBytes(StandardCharsets.UTF_8));
                }
                if (put.getResponseCode() != 200) {
                    throw new Exception("GitHub " + put.getResponseCode() + ": нужен доступ Contents: Read and write");
                }
                store(json);
            } catch (Exception e) {
                FileLog.e(e);
                error = String.valueOf(e.getMessage());
            }
            final String result = error;
            AndroidUtilities.runOnUIThread(() -> done.run(result));
        });
    }

    private static HttpURLConnection open(String token, String method) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(API).openConnection();
        c.setRequestMethod(method);
        c.setRequestProperty("Authorization", "Bearer " + token);
        c.setRequestProperty("Accept", "application/vnd.github+json");
        c.setUseCaches(false);
        c.setConnectTimeout(15000);
        c.setReadTimeout(15000);
        return c;
    }

    private static String read(InputStream in) throws Exception {
        try (InputStream stream = in) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int n;
            while ((n = stream.read(buffer)) > 0) {
                out.write(buffer, 0, n);
            }
            return out.toString("UTF-8");
        }
    }
}
