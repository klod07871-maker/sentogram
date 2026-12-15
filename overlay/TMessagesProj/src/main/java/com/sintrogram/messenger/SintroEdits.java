package com.sintrogram.messenger;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.collection.LongSparseArray;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.SQLite.SQLiteCursor;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesStorage;
import org.telegram.tgnet.NativeByteBuffer;
import org.telegram.tgnet.TLRPC;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

/** Local history of edited messages: what the text was before. */
public class SintroEdits {
    private static final int LIMIT = 300;

    private static SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences("sintrogram_edits", Context.MODE_PRIVATE);
    }

    public static void capture(int account, LongSparseArray<ArrayList<MessageObject>> edited) {
        if (edited == null || !SintroConfig.get(SintroConfig.DELETED)) {
            return;
        }
        final ArrayList<long[]> keys = new ArrayList<>();
        final ArrayList<String> texts = new ArrayList<>();
        for (int b = 0; b < edited.size(); b++) {
            long dialogId = edited.keyAt(b);
            ArrayList<MessageObject> list = edited.valueAt(b);
            for (int a = 0; a < list.size(); a++) {
                TLRPC.Message m = list.get(a).messageOwner;
                if (m != null && m.message != null) {
                    keys.add(new long[]{dialogId, m.id, m.edit_date});
                    texts.add(m.message);
                }
            }
        }
        if (keys.isEmpty()) {
            return;
        }
        MessagesStorage storage = MessagesStorage.getInstance(account);
        // runs before the storage queue writes the new text
        storage.getStorageQueue().postRunnable(() -> {
            JSONArray added = new JSONArray();
            for (int i = 0; i < keys.size(); i++) {
                SQLiteCursor cursor = null;
                try {
                    long[] key = keys.get(i);
                    cursor = storage.getDatabase().queryFinalized("SELECT data, ttl FROM messages_v2 WHERE mid = " + (int) key[1] + " AND uid = " + key[0]);
                    if (!cursor.next() || cursor.intValue(1) != 0) {
                        continue;
                    }
                    NativeByteBuffer data = cursor.byteBufferValue(0);
                    if (data == null) {
                        continue;
                    }
                    TLRPC.Message old = TLRPC.Message.TLdeserialize(data, data.readInt32(false), false);
                    data.reuse();
                    if (old == null || old.message == null || old.message.isEmpty() || old.message.equals(texts.get(i))) {
                        continue;
                    }
                    JSONObject entry = new JSONObject();
                    entry.put("chat", SintroDeleted.name(account, key[0]));
                    entry.put("date", key[2] != 0 ? key[2] : System.currentTimeMillis() / 1000);
                    entry.put("old", old.message);
                    entry.put("new", texts.get(i));
                    added.put(entry);
                } catch (Exception e) {
                    FileLog.e(e);
                } finally {
                    if (cursor != null) {
                        cursor.dispose();
                    }
                }
            }
            if (added.length() > 0) {
                save(added);
            }
        });
    }

    private static synchronized void save(JSONArray added) {
        try {
            JSONArray old = new JSONArray(prefs().getString("log", "[]"));
            JSONArray result = new JSONArray();
            for (int i = Math.max(0, old.length() + added.length() - LIMIT); i < old.length(); i++) {
                result.put(old.get(i));
            }
            for (int i = 0; i < added.length(); i++) {
                result.put(added.get(i));
            }
            prefs().edit().putString("log", result.toString()).apply();
        } catch (Exception e) {
            FileLog.e(e);
        }
    }

    public static synchronized String text() {
        try {
            JSONArray log = new JSONArray(prefs().getString("log", "[]"));
            SimpleDateFormat format = new SimpleDateFormat("dd.MM HH:mm", Locale.getDefault());
            StringBuilder out = new StringBuilder();
            for (int i = log.length() - 1; i >= 0; i--) {
                JSONObject entry = log.getJSONObject(i);
                out.append(format.format(new Date(entry.getLong("date") * 1000L))).append(" · ").append(entry.getString("chat"))
                        .append("\nБыло: ").append(entry.getString("old"))
                        .append("\nСтало: ").append(entry.getString("new")).append("\n\n");
            }
            return out.length() == 0 ? "Пока пусто." : out.toString().trim();
        } catch (Exception e) {
            FileLog.e(e);
            return "Не удалось прочитать журнал.";
        }
    }

    public static synchronized void clear() {
        prefs().edit().clear().apply();
    }
}
