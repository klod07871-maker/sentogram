package com.sintrogram.messenger;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.SendMessagesHelper;
import org.telegram.tgnet.TLRPC;

import java.util.ArrayList;

/** Auto-reply: one answer per private chat per six hours, never to bots, never to old messages. */
public final class SintroAuto {
    public static final String TEXT = "autoText";
    private static final long COOLDOWN = 6 * 60 * 60L;

    private SintroAuto() {
    }

    public static void onIncoming(int account, long dialogId, ArrayList<MessageObject> messages) {
        try {
            if (dialogId <= 0 || messages == null || !SintroConfig.get(SintroConfig.AUTO)) {
                return;
            }
            String text = SintroConfig.getString(TEXT).trim();
            if (text.isEmpty()) {
                return;
            }
            long now = System.currentTimeMillis() / 1000L;
            boolean fresh = false;
            for (MessageObject m : messages) {
                if (m == null || m.messageOwner == null || m.isOut() || m.messageOwner instanceof TLRPC.TL_messageService) {
                    continue;
                }
                if (now - m.messageOwner.date <= 120) {
                    fresh = true;
                    break;
                }
            }
            if (!fresh) {
                return;
            }
            TLRPC.User user = MessagesController.getInstance(account).getUser(dialogId);
            if (user == null || user.bot || user.self || user.deleted) {
                return;
            }
            String key = "autoLast_" + account + "_" + dialogId;
            long last = 0;
            try {
                last = Long.parseLong(SintroConfig.getString(key));
            } catch (NumberFormatException ignored) {
            }
            if (now - last < COOLDOWN) {
                return;
            }
            SintroConfig.setString(key, String.valueOf(now));
            AndroidUtilities.runOnUIThread(() ->
                    SendMessagesHelper.getInstance(account).sendMessage(SendMessagesHelper.SendMessageParams.of(text, dialogId)));
        } catch (Throwable ignored) {
        }
    }
}
