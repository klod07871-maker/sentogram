package com.sintrogram.messenger;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.SparseIntArray;
import android.view.View;

import androidx.core.graphics.ColorUtils;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.ui.ActionBar.Theme;

/** "Интерфейс iOS": iPhone palette, switches and back chevron, following the light or dark theme. */
public final class SintroIos {
    private static Boolean enabled;
    private static boolean checking;
    private static SparseIntArray light;
    private static SparseIntArray dark;
    private static final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private SintroIos() {
    }

    public static boolean active() {
        if (enabled == null) {
            if (SintroConfig.prefs() == null) {
                return false;
            }
            enabled = SintroConfig.get(SintroConfig.IOS);
        }
        return enabled;
    }

    public static void set(boolean on) {
        SintroConfig.set(SintroConfig.IOS, on);
        enabled = on;
    }

    private static boolean isDark() {
        Theme.ThemeInfo theme = Theme.getActiveTheme();
        if (theme == null || checking) {
            return false;
        }
        // isDark() may read colors itself
        checking = true;
        boolean result = theme.isDark();
        checking = false;
        return result;
    }

    public static Integer color(int key) {
        if (!active() || Theme.getActiveTheme() == null || checking) {
            return null;
        }
        SparseIntArray palette;
        if (isDark()) {
            if (dark == null) dark = build(true);
            palette = dark;
        } else {
            if (light == null) light = build(false);
            palette = light;
        }
        int index = palette.indexOfKey(key);
        return index < 0 ? null : palette.valueAt(index);
    }

    /** Draws an iPhone switch; false means the usual one should be drawn. */
    public static boolean drawSwitch(Canvas canvas, View view, float progress) {
        if (!active()) {
            return false;
        }
        boolean night = isDark();
        float width = AndroidUtilities.dp(37);
        float height = AndroidUtilities.dp(22);
        float left = (view.getMeasuredWidth() - width) / 2f;
        float top = (view.getMeasuredHeight() - height) / 2f;
        float p = Math.max(0f, Math.min(1f, progress));
        paint.setColor(ColorUtils.blendARGB(night ? 0xff39393d : 0xffe9e9ea, night ? 0xff30d158 : 0xff34c759, p));
        canvas.drawRoundRect(left, top, left + width, top + height, height / 2f, height / 2f, paint);
        float radius = height / 2f - AndroidUtilities.dp(2);
        float x = left + height / 2f + (width - height) * p;
        paint.setColor(0x26000000);
        canvas.drawCircle(x, top + height / 2f + AndroidUtilities.dp(1), radius, paint);
        paint.setColor(0xffffffff);
        canvas.drawCircle(x, top + height / 2f, radius, paint);
        return true;
    }

    private static void put(SparseIntArray map, int color, int... keys) {
        for (int key : keys) {
            map.put(key, color);
        }
    }

    private static SparseIntArray build(boolean night) {
        SparseIntArray m = new SparseIntArray();
        int cell = night ? 0xff1c1c1e : 0xffffffff;
        int ground = night ? 0xff000000 : 0xfff2f2f7;
        int text = night ? 0xffffffff : 0xff000000;
        int blue = night ? 0xff0a84ff : 0xff007aff;
        int gray = 0xff8e8e93;
        put(m, cell, Theme.key_windowBackgroundWhite, Theme.key_dialogBackground, Theme.key_actionBarDefaultSubmenuBackground,
                Theme.key_chats_menuBackground, Theme.key_chat_messagePanelBackground);
        put(m, ground, Theme.key_windowBackgroundGray, Theme.key_graySection, Theme.key_dialogBackgroundGray);
        put(m, night ? 0xff1c1c1e : 0xfff9f9f9, Theme.key_actionBarDefault, Theme.key_actionBarDefaultArchived);
        put(m, text, Theme.key_windowBackgroundWhiteBlackText, Theme.key_actionBarDefaultTitle, Theme.key_chats_name,
                Theme.key_chats_menuItemText, Theme.key_actionBarDefaultSubmenuItem, Theme.key_dialogTextBlack,
                Theme.key_chat_messagePanelText, Theme.key_chat_messageTextIn);
        put(m, gray, Theme.key_windowBackgroundWhiteGrayText, Theme.key_windowBackgroundWhiteGrayText2,
                Theme.key_windowBackgroundWhiteGrayText3, Theme.key_actionBarDefaultSubtitle, Theme.key_chats_message,
                Theme.key_chats_date, Theme.key_graySectionText, Theme.key_chat_messagePanelHint, Theme.key_chat_inTimeText);
        put(m, blue, Theme.key_actionBarDefaultIcon, Theme.key_windowBackgroundWhiteBlueText,
                Theme.key_windowBackgroundWhiteBlueText4, Theme.key_windowBackgroundWhiteBlueHeader,
                Theme.key_windowBackgroundWhiteValueText, Theme.key_windowBackgroundWhiteLinkText, Theme.key_dialogTextBlue2,
                Theme.key_chat_messagePanelSend, Theme.key_chat_messagePanelIcons, Theme.key_chats_actionBackground,
                Theme.key_chats_unreadCounter, Theme.key_checkbox, Theme.key_radioBackgroundChecked,
                Theme.key_featuredStickers_addButton, Theme.key_actionBarTabActiveText, Theme.key_actionBarTabLine,
                Theme.key_glass_tabSelected, Theme.key_glass_tabSelectedText, Theme.key_chat_inReplyLine,
                Theme.key_chat_inReplyNameText);
        put(m, night ? 0xff0a66d0 : 0xff0062cc, Theme.key_chats_actionPressedBackground);
        put(m, night ? 0xff48484a : 0xffc7c7cc, Theme.key_chats_unreadCounterMuted);
        put(m, 0xffffffff, Theme.key_chats_unreadCounterText, Theme.key_chats_actionIcon);
        put(m, night ? 0xff38383a : 0xffd1d1d6, Theme.key_divider);
        // bubbles: green and white by day, blue and graphite by night
        put(m, night ? 0xff262628 : 0xffffffff, Theme.key_chat_inBubble);
        put(m, night ? 0xff0b6fe0 : 0xffe1ffc7, Theme.key_chat_outBubble);
        put(m, 0, Theme.key_chat_outBubbleGradient1, Theme.key_chat_outBubbleGradient2, Theme.key_chat_outBubbleGradient3);
        put(m, text, Theme.key_chat_messageTextOut);
        put(m, night ? 0xffcfe4ff : 0xff3f9a2c, Theme.key_chat_outTimeText, Theme.key_chat_outSentCheck,
                Theme.key_chat_outSentCheckRead, Theme.key_chat_outReplyNameText, Theme.key_chat_outReplyLine);
        put(m, night ? 0xffffffff : 0xff000000, Theme.key_chat_outReplyMessageText);
        return m;
    }
}
