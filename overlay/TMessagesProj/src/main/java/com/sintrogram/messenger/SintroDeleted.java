package com.sintrogram.messenger;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.SQLite.SQLiteCursor;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.DialogObject;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.MessagesStorage;
import org.telegram.messenger.UserObject;
import org.telegram.tgnet.NativeByteBuffer;
import org.telegram.tgnet.TLRPC;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

/** Local journal of messages that others deleted. Stays on this phone only. */
public class SintroDeleted {
    private static final int LIMIT = 500;

    private static SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences("sintrogram_deleted", Context.MODE_PRIVATE);
    }

    /** Called on the storage queue right before the messages leave the database. */
    public static void capture(int account, long dialogId, ArrayList<Integer> ids) {
        if (!SintroConfig.get(SintroConfig.DELETED) || ids == null || ids.isEmpty()) {
            return;
        }
        SQLiteCursor cursor = null;
        try {
            StringBuilder list = new StringBuilder();
            for (Integer id : ids) {
                if (list.length() > 0) list.append(',');
                list.append((int) id);
            }
            String where = dialogId != 0 ? "uid = " + dialogId : "is_channel = 0";
            cursor = MessagesStorage.getInstance(account).getDatabase()
                    .queryFinalized("SELECT uid, data, ttl FROM messages_v2 WHERE out = 0 AND mid IN(" + list + ") AND " + where);
            JSONArray added = new JSONArray();
            while (cursor.next()) {
                long did = cursor.longValue(0);
                // secret chats and self-destructing messages are never kept
                if (DialogObject.isEncryptedDialog(did) || cursor.intValue(2) != 0) {
                    continue;
                }
                NativeByteBuffer data = cursor.byteBufferValue(1);
                if (data == null) {
                    continue;
                }
                TLRPC.Message message = TLRPC.Message.TLdeserialize(data, data.readInt32(false), false);
                data.reuse();
                if (message == null || message.ttl_period != 0 || (message.media != null && message.media.ttl_seconds != 0)) {
                    continue;
                }
                String text = message.message;
                if (message.media != null && !(message.media instanceof TLRPC.TL_messageMediaEmpty) && !(message.media instanceof TLRPC.TL_messageMediaWebPage)) {
                    text = text == null || text.isEmpty() ? "[вложение]" : "[вложение] " + text;
                }
                if (text == null || text.isEmpty()) {
                    continue;
                }
                long sender = message.from_id != null ? MessagesController.getPeerId(message.from_id) : did;
                JSONObject entry = new JSONObject();
                entry.put("chat", name(account, did));
                entry.put("from", sender == did ? "" : name(account, sender));
                entry.put("date", message.date);
                entry.put("text", text);
                added.put(entry);
            }
            if (added.length() > 0) {
                save(added);
            }
        } catch (Exception e) {
            FileLog.e(e);
        } finally {
            if (cursor != null) {
                cursor.dispose();
            }
        }
    }

    private static String name(int account, long id) {
        MessagesStorage storage = MessagesStorage.getInstance(account);
        MessagesController controller = MessagesController.getInstance(account);
        if (id > 0) {
            TLRPC.User user = controller.getUser(id);
            if (user == null) user = storage.getUser(id);
            return user != null ? UserObject.getUserName(user) : String.valueOf(id);
        }
        TLRPC.Chat chat = controller.getChat(-id);
        if (chat == null) chat = storage.getChat(-id);
        return chat != null ? chat.title : String.valueOf(id);
    }

    private static synchronized void save(JSONArray added) throws Exception {
        JSONArray old = new JSONArray(prefs().getString("log", "[]"));
        JSONArray result = new JSONArray();
        for (int i = Math.max(0, old.length() + added.length() - LIMIT); i < old.length(); i++) {
            result.put(old.get(i));
        }
        for (int i = 0; i < added.length(); i++) {
            result.put(added.get(i));
        }
        prefs().edit().putString("log", result.toString()).apply();
    }

    /** Newest first. */
    public static synchronized String text() {
        try {
            JSONArray log = new JSONArray(prefs().getString("log", "[]"));
            SimpleDateFormat format = new SimpleDateFormat("dd.MM HH:mm", Locale.getDefault());
            StringBuilder out = new StringBuilder();
            for (int i = log.length() - 1; i >= 0; i--) {
                JSONObject entry = log.getJSONObject(i);
                out.append(format.format(new Date(entry.getLong("date") * 1000L))).append(" · ").append(entry.getString("chat"));
                if (!entry.getString("from").isEmpty()) {
                    out.append(" · ").append(entry.getString("from"));
                }
                out.append('\n').append(entry.getString("text")).append("\n\n");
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
