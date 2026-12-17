package com.sintrogram.messenger;

import android.util.SparseIntArray;

import org.telegram.ui.ActionBar.Theme;

/** SintroGram design: violet palette with gradient bubbles, for both light and dark themes. */
public final class SintroColors {
    // getColor is called on every frame, so the switch is read once per start and on change
    private static Boolean enabled;
    private static boolean checking;
    private static SparseIntArray light;
    private static SparseIntArray dark;

    public static void reset() {
        enabled = null;
        light = null;
        dark = null;
    }

    private SintroColors() {
    }

    public static Integer color(int key) {
        if (enabled == null) {
            if (SintroConfig.prefs() == null) {
                return null;
            }
            enabled = SintroConfig.get(SintroConfig.DESIGN) && !SintroConfig.get(SintroConfig.IOS);
        }
        if (!enabled || checking) {
            return null;
        }
        Theme.ThemeInfo theme = Theme.getActiveTheme();
        if (theme == null) {
            return null;
        }
        checking = true;
        boolean night = theme.isDark();
        checking = false;
        SparseIntArray palette;
        if (night) {
            if (dark == null) dark = build(true);
            palette = dark;
        } else {
            if (light == null) light = build(false);
            palette = light;
        }
        int index = palette.indexOfKey(key);
        return index < 0 ? null : palette.valueAt(index);
    }

    /** Strength of the selected-tab pill: bolder than stock when our design is on. */
    public static float tabAlpha(float stock) {
        return color(Theme.key_chats_actionBackground) != null ? 0.26f : stock;
    }

    /** Rounder bubbles and avatars, once. */
    public static void shape() {
        if (SintroConfig.prefs() == null || SintroConfig.get("shapeApplied")) {
            return;
        }
        SintroConfig.set("shapeApplied", true);
        org.telegram.messenger.SharedConfig.bubbleRadius = 22;
        org.telegram.messenger.MessagesController.getGlobalMainSettings().edit().putInt("bubbleRadius", 22).apply();
        com.exteragram.messenger.ExteraConfig.setAvatarCorners(22f);
    }

    private static void put(SparseIntArray m, int color, int... keys) {
        for (int key : keys) {
            m.put(key, color);
        }
    }

    private static SparseIntArray build(boolean night) {
        SparseIntArray m = new SparseIntArray();
        int violet = night ? 0xff8b6dff : 0xff6c4cf5;
        int cell = night ? 0xff15162b : 0xffffffff;
        int ground = night ? 0xff0c0d1c : 0xfff1effc;
        int text = night ? 0xffeef0ff : 0xff17142e;
        int gray = night ? 0xff8d90b8 : 0xff7a76a0;
        put(m, cell, Theme.key_windowBackgroundWhite, Theme.key_dialogBackground, Theme.key_actionBarDefaultSubmenuBackground,
                Theme.key_chats_menuBackground, Theme.key_chat_messagePanelBackground);
        put(m, ground, Theme.key_windowBackgroundGray, Theme.key_graySection, Theme.key_dialogBackgroundGray);
        put(m, night ? 0xff101226 : 0xffffffff, Theme.key_actionBarDefault);
        put(m, text, Theme.key_windowBackgroundWhiteBlackText, Theme.key_chats_name, Theme.key_actionBarDefaultTitle,
                Theme.key_chats_menuItemText, Theme.key_dialogTextBlack, Theme.key_chat_messagePanelText);
        put(m, gray, Theme.key_windowBackgroundWhiteGrayText, Theme.key_windowBackgroundWhiteGrayText2, Theme.key_windowBackgroundWhiteGrayText3,
                Theme.key_chats_message, Theme.key_chats_date, Theme.key_graySectionText, Theme.key_chat_messagePanelHint,
                Theme.key_actionBarDefaultSubtitle);
        put(m, violet, Theme.key_actionBarDefaultIcon, Theme.key_chats_actionBackground, Theme.key_chats_unreadCounter,
                Theme.key_switchTrackChecked, Theme.key_checkbox, Theme.key_radioBackgroundChecked, Theme.key_featuredStickers_addButton,
                Theme.key_chat_messagePanelSend, Theme.key_chat_messagePanelIcons, Theme.key_windowBackgroundWhiteBlueText,
                Theme.key_windowBackgroundWhiteBlueText4, Theme.key_windowBackgroundWhiteBlueHeader, Theme.key_windowBackgroundWhiteValueText,
                Theme.key_windowBackgroundWhiteLinkText, Theme.key_dialogTextBlue2, Theme.key_actionBarTabLine,
                Theme.key_actionBarTabActiveText, Theme.key_glass_tabSelected, Theme.key_glass_tabSelectedText,
                Theme.key_chat_inReplyLine, Theme.key_chat_inReplyNameText, Theme.key_chats_actionMessage);
        put(m, violet, Theme.key_glass_defaultIcon, Theme.key_glass_targetMainTabs);
        put(m, 0xff5a3de0, Theme.key_chats_actionPressedBackground);
        put(m, 0xffffffff, Theme.key_chats_unreadCounterText, Theme.key_chats_actionIcon);
        put(m, night ? 0xff23254a : 0xffe7e3fa, Theme.key_divider);
        // bubbles: violet-to-blue for mine, soft surface for theirs
        put(m, 0xff7a55f7, Theme.key_chat_outBubble);
        put(m, 0xff4f8cff, Theme.key_chat_outBubbleGradient1);
        put(m, 0xff6a47e8, Theme.key_chat_outBubbleSelected);
        put(m, night ? 0xff1d1f3d : 0xffffffff, Theme.key_chat_inBubble);
        put(m, 0xffffffff, Theme.key_chat_messageTextOut, Theme.key_chat_outSentCheck, Theme.key_chat_outSentCheckRead,
                Theme.key_chat_outReplyNameText, Theme.key_chat_outReplyLine);
        put(m, 0xffe2dcff, Theme.key_chat_outTimeText, Theme.key_chat_outReplyMessageText);
        put(m, text, Theme.key_chat_messageTextIn);
        return m;
    }
}
