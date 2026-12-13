package com.sintrogram.messenger;

import org.telegram.ui.ActionBar.Theme;

/** SintroGram accent palette laid over the current theme. */
public final class SintroColors {
    private static final int VIOLET = 0xff7c5cff;
    private static final int VIOLET_DARK = 0xff6444f0;

    // getColor is called on every frame, so the switch is read once per start and on change
    private static Boolean enabled;

    public static void reset() {
        enabled = null;
    }

    private SintroColors() {
    }

    public static Integer color(int key) {
        if (enabled == null) {
            if (SintroConfig.prefs() == null) {
                return null;
            }
            enabled = SintroConfig.get(SintroConfig.DESIGN);
        }
        if (!enabled) {
            return null;
        }
        if (key == Theme.key_chats_actionBackground || key == Theme.key_chats_unreadCounter
                || key == Theme.key_switchTrackChecked || key == Theme.key_checkbox
                || key == Theme.key_radioBackgroundChecked || key == Theme.key_featuredStickers_addButton
                || key == Theme.key_chat_messagePanelSend) {
            return VIOLET;
        }
        if (key == Theme.key_chats_actionPressedBackground) {
            return VIOLET_DARK;
        }
        if (key == Theme.key_windowBackgroundWhiteBlueText || key == Theme.key_windowBackgroundWhiteBlueText4
                || key == Theme.key_windowBackgroundWhiteBlueHeader || key == Theme.key_windowBackgroundWhiteLinkText
                || key == Theme.key_windowBackgroundWhiteValueText || key == Theme.key_dialogTextBlue2) {
            return 0xff8f74ff;
        }
        return null;
    }
}
