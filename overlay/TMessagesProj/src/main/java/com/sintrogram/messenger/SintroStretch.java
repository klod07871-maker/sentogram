package com.sintrogram.messenger;

import android.app.Activity;
import android.view.View;

/** "Stretch the screen": scales the whole app picture. Only inside Lumigram, only for fun. */
public final class SintroStretch {
    public static final String[] NAMES = {
            "Обычный", "Шире (115%)", "Очень широкий (135%)", "Выше (115%)", "Огромный (125%)", "Сплюснутый (85%)"};
    private static final float[][] SCALE = {
            {1f, 1f}, {1.15f, 1f}, {1.35f, 1f}, {1f, 1.15f}, {1.25f, 1.25f}, {1f, 0.85f}};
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
        if (content != null) {
            float[] s = SCALE[current()];
            content.setScaleX(s[0]);
            content.setScaleY(s[1]);
        }
    }
}
