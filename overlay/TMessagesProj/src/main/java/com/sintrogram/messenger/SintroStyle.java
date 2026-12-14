package com.sintrogram.messenger;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.util.SparseIntArray;
import android.view.View;

import com.exteragram.messenger.ExteraConfig;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.NotificationCenter;
import org.telegram.ui.ActionBar.Theme;

/** The "Neon" interface: its own palette, chat cards and chat background. */
public final class SintroStyle {
    private static final int BG = 0xff090b15;
    private static final int SURFACE = 0xff12162a;
    private static final int SURFACE2 = 0xff1a1f39;
    private static final int TEXT = 0xffeef1ff;
    private static final int SUB = 0xff8b93b8;
    private static final int CYAN = 0xff22d3ee;
    private static final int VIOLET = 0xff7c5cff;

    private static Boolean enabled;
    private static boolean checking;
    private static SparseIntArray palette;
    private static Drawable wallpaper;
    private static final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final RectF rect = new RectF();
    private static LinearGradient edge;
    private static int edgeWidth;

    private SintroStyle() {
    }

    /** On only together with a dark theme, so a light theme is never half repainted. */
    public static boolean active() {
        if (enabled == null) {
            if (SintroConfig.prefs() == null) {
                return false;
            }
            enabled = SintroConfig.get(SintroConfig.NEON);
        }
        if (!enabled) {
            return false;
        }
        Theme.ThemeInfo theme = Theme.getActiveTheme();
        if (theme == null || checking) {
            return false;
        }
        // isDark() may read colors itself
        checking = true;
        boolean dark = theme.isDark();
        checking = false;
        return dark;
    }

    public static Integer color(int key) {
        if (!active()) {
            return null;
        }
        if (palette == null) {
            palette = build();
        }
        int index = palette.indexOfKey(key);
        return index < 0 ? null : palette.valueAt(index);
    }

    /** Applies or removes the look; also used once on the first start. */
    public static void apply(boolean on) {
        SintroConfig.set(SintroConfig.NEON, on);
        SintroConfig.set(SintroConfig.NEON_APPLIED, true);
        enabled = on;
        try {
            ExteraConfig.setAvatarCorners(on ? 16f : 28f);
            Theme.ThemeInfo theme = Theme.getTheme(on ? "Dark Blue" : "Blue");
            if (theme != null) {
                NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.needSetDayNightTheme, theme, false, null, -1);
            }
        } catch (Exception e) {
            FileLog.e(e);
        }
    }

    public static void firstStart() {
        AndroidUtilities.runOnUIThread(() -> {
            if (SintroConfig.prefs() != null && !SintroConfig.get(SintroConfig.NEON_APPLIED)) {
                apply(true);
            }
        }, 600);
    }

    public static void drawCard(Canvas canvas, View view, boolean unread) {
        if (!active()) {
            return;
        }
        int width = view.getMeasuredWidth();
        rect.set(AndroidUtilities.dp(7), AndroidUtilities.dp(3), width - AndroidUtilities.dp(7), view.getMeasuredHeight() - AndroidUtilities.dp(3));
        float radius = AndroidUtilities.dp(18);
        fill.setColor(unread ? SURFACE2 : SURFACE);
        canvas.drawRoundRect(rect, radius, radius, fill);
        if (edge == null || edgeWidth != width) {
            edgeWidth = width;
            edge = new LinearGradient(0, 0, width, 0, new int[]{CYAN, VIOLET, 0x007c5cff}, new float[]{0f, 0.35f, 1f}, Shader.TileMode.CLAMP);
        }
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(AndroidUtilities.dp(unread ? 1.5f : 1));
        stroke.setShader(edge);
        stroke.setAlpha(unread ? 255 : 70);
        canvas.drawRoundRect(rect, radius, radius, stroke);
    }

    public static Drawable wallpaper() {
        if (!active()) {
            return null;
        }
        if (wallpaper == null) {
            int w = 540, h = 1170;
            Bitmap bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            paint.setShader(new LinearGradient(0, 0, 0, h, 0xff060812, 0xff0e1128, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h, paint);
            paint.setShader(new RadialGradient(w, h * 0.12f, w, 0x407c5cff, 0x007c5cff, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h, paint);
            paint.setShader(new RadialGradient(0, h * 0.85f, w, 0x3022d3ee, 0x0022d3ee, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h, paint);
            paint.setShader(null);
            paint.setColor(0x0e9fb4ff);
            for (int x = 0; x < w; x += 45) {
                canvas.drawRect(x, 0, x + 1, h, paint);
            }
            for (int y = 0; y < h; y += 45) {
                canvas.drawRect(0, y, w, y + 1, paint);
            }
            paint.setColor(0x6622d3ee);
            for (int i = 0; i < 40; i++) {
                canvas.drawCircle((i * 7 % 12) * 45, (i * 11 % 26) * 45, 2, paint);
            }
            wallpaper = new BitmapDrawable(ApplicationLoader.applicationContext.getResources(), bitmap);
        }
        return wallpaper;
    }

    private static void put(SparseIntArray map, int color, int... keys) {
        for (int key : keys) {
            map.put(key, color);
        }
    }

    private static SparseIntArray build() {
        SparseIntArray m = new SparseIntArray();
        put(m, BG, Theme.key_windowBackgroundWhite, Theme.key_actionBarDefault, Theme.key_actionBarDefaultArchived);
        put(m, 0xff05070e, Theme.key_windowBackgroundGray, Theme.key_graySection);
        put(m, SURFACE, Theme.key_dialogBackground, Theme.key_actionBarDefaultSubmenuBackground, Theme.key_chats_menuBackground, Theme.key_chat_messagePanelBackground);
        put(m, SURFACE2, Theme.key_dialogBackgroundGray, Theme.key_chat_inBubble);
        put(m, 0xff252b4d, Theme.key_chat_inBubbleSelected);
        put(m, TEXT, Theme.key_windowBackgroundWhiteBlackText, Theme.key_actionBarDefaultTitle, Theme.key_actionBarDefaultIcon,
                Theme.key_chats_name, Theme.key_chats_menuItemText, Theme.key_actionBarDefaultSubmenuItem, Theme.key_dialogTextBlack,
                Theme.key_chat_messageTextIn, Theme.key_chat_messagePanelText);
        put(m, SUB, Theme.key_windowBackgroundWhiteGrayText, Theme.key_windowBackgroundWhiteGrayText2, Theme.key_windowBackgroundWhiteGrayText3,
                Theme.key_actionBarDefaultSubtitle, Theme.key_chats_message, Theme.key_chats_date, Theme.key_chat_inTimeText,
                Theme.key_chat_messagePanelHint, Theme.key_chat_messagePanelIcons, Theme.key_graySectionText, Theme.key_glass_tabUnselected);
        put(m, CYAN, Theme.key_windowBackgroundWhiteBlueText, Theme.key_windowBackgroundWhiteBlueText4, Theme.key_windowBackgroundWhiteBlueHeader,
                Theme.key_windowBackgroundWhiteValueText, Theme.key_windowBackgroundWhiteLinkText, Theme.key_chat_messagePanelSend,
                Theme.key_chats_onlineCircle, Theme.key_chats_actionMessage, Theme.key_chats_nameMessage, Theme.key_chat_inReplyLine,
                Theme.key_chat_inReplyNameText, Theme.key_actionBarTabLine, Theme.key_actionBarTabActiveText,
                Theme.key_glass_tabSelected, Theme.key_glass_tabSelectedText);
        put(m, VIOLET, Theme.key_chats_actionBackground, Theme.key_chats_unreadCounter, Theme.key_switchTrackChecked, Theme.key_checkbox,
                Theme.key_radioBackgroundChecked, Theme.key_featuredStickers_addButton);
        put(m, 0xff6444f0, Theme.key_chats_actionPressedBackground, Theme.key_chat_outBubble);
        put(m, 0xff2563c9, Theme.key_chat_outBubbleGradient1);
        put(m, 0xff5548e0, Theme.key_chat_outBubbleSelected);
        put(m, 0xffffffff, Theme.key_chat_messageTextOut, Theme.key_chat_outSentCheck, Theme.key_chat_outSentCheckRead,
                Theme.key_chat_outReplyNameText, Theme.key_chat_outReplyLine, Theme.key_chats_unreadCounterText, Theme.key_chats_actionIcon);
        put(m, 0xffd7dcff, Theme.key_chat_outTimeText, Theme.key_chat_outReplyMessageText);
        put(m, 0x00000000, Theme.key_divider);
        put(m, 0x10ffffff, Theme.key_chats_pinnedOverlay);
        put(m, 0x9912162a, Theme.key_chat_serviceBackground);
        return m;
    }
}
