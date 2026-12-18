package com.sintrogram.messenger;

import android.app.Activity;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;

/**
 * "Stretch the screen": the app is laid out as on a narrower (or shorter) screen and the picture is then
 * stretched over the whole display, like a stretched photo. Only inside Lumigram.
 */
public final class SintroStretch {
    public static final String[] NAMES = {
            "Обычный", "Как на макете (131%)", "Шире (115%)", "Очень широкий (160%)",
            "Выше (115%)", "Огромный (125% и в ширину, и в высоту)", "Сплюснутый (по ширине 85%)"};
    private static final float[][] SCALE = {
            {1f, 1f}, {1.312f, 1f}, {1.15f, 1f}, {1.6f, 1f}, {1f, 1.15f}, {1.25f, 1.25f}, {0.85f, 1f}};
    private static final String KEY = "stretch";

    private SintroStretch() {
    }

    public static int current() {
        try {
            int i = Integer.parseInt(SintroConfig.getString(KEY));
            return i >= 0 && i < SCALE.length ? i : 0;
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public static void set(int index) {
        SintroConfig.setString(KEY, String.valueOf(index));
    }

    public static void apply(Activity activity) {
        if (activity == null) {
            return;
        }
        View content = activity.findViewById(android.R.id.content);
        if (content == null) {
            return;
        }
        float[] s = SCALE[current()];
        DisplayMetrics m = activity.getResources().getDisplayMetrics();
        int w = content.getRootView().getWidth() > 0 ? content.getRootView().getWidth() : m.widthPixels;
        int h = content.getRootView().getHeight() > 0 ? content.getRootView().getHeight() : m.heightPixels;
        ViewGroup.LayoutParams lp = content.getLayoutParams();
        if (lp == null) {
            return;
        }
        if (s[0] == 1f && s[1] == 1f) {
            lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
            lp.height = ViewGroup.LayoutParams.MATCH_PARENT;
            content.setScaleX(1f);
            content.setScaleY(1f);
        } else {
            lp.width = Math.round(w / s[0]);
            lp.height = Math.round(h / s[1]);
            content.setPivotX(0f);
            content.setPivotY(0f);
            content.setScaleX(s[0]);
            content.setScaleY(s[1]);
        }
        content.setLayoutParams(lp);
    }
}
