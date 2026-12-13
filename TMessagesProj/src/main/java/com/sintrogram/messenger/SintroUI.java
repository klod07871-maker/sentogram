package com.sintrogram.messenger;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;

import com.exteragram.messenger.ExteraConfig;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.ui.ActionBar.Theme;

/** Interface modes: classic Telegram, the upstream look and SintroGram's own design. */
public final class SintroUI {
    public static final int CLASSIC = 0;
    public static final int TELEGRAM = 1;
    public static final int SINTRO = 2;

    public static final CharSequence[] NAMES = {"Старый интерфейс", "Интерфейс Telegram", "Интерфейс SintroGram"};

    private static final Paint cardPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final RectF cardRect = new RectF();
    private static int mode = -1;

    private SintroUI() {
    }

    private static SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences("sintrogram", Context.MODE_PRIVATE);
    }

    public static int getMode() {
        if (mode < 0) {
            if (ApplicationLoader.applicationContext == null) {
                return SINTRO;
            }
            mode = prefs().getInt("uiMode", SINTRO);
        }
        return mode;
    }

    /** Applies the default design once, on the very first launch. */
    public static void ensureDefaults() {
        if (!prefs().contains("uiMode")) {
            apply(SINTRO);
        }
    }

    private static void apply(int newMode) {
        mode = newMode;
        prefs().edit().putInt("uiMode", newMode).commit();

        boolean classic = newMode == CLASSIC;
        boolean sintro = newMode == SINTRO;
        ExteraConfig.editor
                .putFloat("avatarCorners", ExteraConfig.avatarCorners = sintro ? 16.0f : 30.0f)
                .putBoolean("centerTitle", ExteraConfig.centerTitle = sintro)
                .putInt("tabStyle", ExteraConfig.tabStyle = sintro ? 4 : 0)
                .putBoolean("squareFab", ExteraConfig.squareFab = sintro)
                .putBoolean("useSolarIcons", ExteraConfig.useSolarIcons = sintro)
                .putBoolean("newSwitchStyle", ExteraConfig.newSwitchStyle = !classic)
                .putBoolean("useSystemFonts", ExteraConfig.useSystemFonts = sintro)
                .putBoolean("disableDividers", ExteraConfig.disableDividers = sintro)
                .commit();
    }

    /** Saves the mode and restarts the app so every screen is rebuilt. */
    public static void switchTo(int newMode) {
        apply(newMode);
        Context context = ApplicationLoader.applicationContext;
        Intent intent = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
        if (intent != null) {
            context.startActivity(Intent.makeRestartActivityTask(intent.getComponent()));
        }
        Runtime.getRuntime().exit(0);
    }

    /** Palette of the SintroGram design; null means "keep the theme color". */
    public static Integer color(int key) {
        if (getMode() != SINTRO) {
            return null;
        }
        if (key == Theme.key_actionBarDefault) {
            return isDark() ? 0xff1f1a45 : 0xff4a35d9;
        }
        if (key == Theme.key_actionBarDefaultSelector) {
            return 0x30ffffff;
        }
        if (key == Theme.key_actionBarDefaultTitle || key == Theme.key_actionBarDefaultIcon
                || key == Theme.key_actionBarDefaultSearch || key == Theme.key_actionBarTabActiveText
                || key == Theme.key_actionBarTabLine) {
            return 0xffffffff;
        }
        if (key == Theme.key_actionBarDefaultSubtitle || key == Theme.key_actionBarDefaultSearchPlaceholder
                || key == Theme.key_actionBarTabUnactiveText) {
            return 0xb3ffffff;
        }
        if (key == Theme.key_chats_actionBackground || key == Theme.key_chats_unreadCounter) {
            return 0xff6c4dff;
        }
        if (key == Theme.key_chats_actionPressedBackground) {
            return 0xff5a3ee6;
        }
        return null;
    }

    private static boolean isDark() {
        return Theme.getActiveTheme() != null && Theme.getActiveTheme().isDark();
    }

    /** Rounded card behind a row of the chat list. */
    public static void drawChatCard(Canvas canvas, int width, int height) {
        if (getMode() != SINTRO) {
            return;
        }
        cardPaint.setColor(isDark() ? 0x14a99bff : 0x0f4a35d9);
        cardRect.set(AndroidUtilities.dp(6), AndroidUtilities.dp(3), width - AndroidUtilities.dp(6), height - AndroidUtilities.dp(3));
        canvas.drawRoundRect(cardRect, AndroidUtilities.dp(18), AndroidUtilities.dp(18), cardPaint);
    }
}
