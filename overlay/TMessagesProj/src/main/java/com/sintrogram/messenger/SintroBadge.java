package com.sintrogram.messenger;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.UserObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.BottomSheet;
import org.telegram.ui.ActionBar.Theme;

/** The Lumigram verification mark: a violet scalloped seal with a white check. */
public final class SintroBadge {
    public static final long ID = -7777000001L;

    private static final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Path seal = new Path();
    private static final Path check = new Path();

    static {
        // ten rounded scallops around the center of a 24x24 box
        int lobes = 10;
        double step = Math.PI * 2 / lobes;
        for (int i = 0; i <= lobes; i++) {
            double angle = i * step - Math.PI / 2;
            float x = (float) (12 + 10 * Math.cos(angle));
            float y = (float) (12 + 10 * Math.sin(angle));
            if (i == 0) {
                seal.moveTo(x, y);
            } else {
                double middle = angle - step / 2;
                seal.quadTo((float) (12 + 12.6 * Math.cos(middle)), (float) (12 + 12.6 * Math.sin(middle)), x, y);
            }
        }
        seal.close();
        fill.setShader(new LinearGradient(2, 2, 22, 22, 0xff9b6bff, 0xff5b3df0, Shader.TileMode.CLAMP));
        check.moveTo(7.2f, 12.3f);
        check.lineTo(10.6f, 15.6f);
        check.lineTo(17f, 8.9f);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(2.4f);
        stroke.setStrokeCap(Paint.Cap.ROUND);
        stroke.setStrokeJoin(Paint.Join.ROUND);
        stroke.setColor(0xffffffff);
    }

    private SintroBadge() {
    }

    public static void draw(Canvas canvas, Rect bounds, float alpha) {
        float size = Math.min(bounds.width(), bounds.height());
        if (size <= 0) {
            return;
        }
        canvas.save();
        canvas.translate(bounds.exactCenterX() - size / 2f, bounds.exactCenterY() - size / 2f);
        canvas.scale(size / 24f, size / 24f);
        int a = (int) (255 * alpha);
        fill.setAlpha(a);
        stroke.setAlpha(a);
        canvas.drawPath(seal, fill);
        canvas.drawPath(check, stroke);
        canvas.restore();
    }


    /** Opens the card for a user (dialogId > 0) or a chat (dialogId < 0). */
    public static void showFor(BaseFragment fragment, int account, long dialogId) {
        if (fragment == null) {
            return;
        }
        String name = "Аккаунт";
        try {
            MessagesController controller = MessagesController.getInstance(account);
            if (dialogId > 0) {
                TLRPC.User user = controller.getUser(dialogId);
                if (user != null) {
                    name = UserObject.getUserName(user);
                }
            } else {
                TLRPC.Chat chat = controller.getChat(-dialogId);
                if (chat != null) {
                    name = chat.title;
                }
            }
        } catch (Throwable ignored) {
        }
        showSheet(fragment, name, null);
    }

    /** The card shown when the badge is tapped. */
    public static void showSheet(BaseFragment fragment, String name, Theme.ResourcesProvider resourcesProvider) {
        Context context = fragment.getParentActivity();
        if (context == null) {
            return;
        }
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER_HORIZONTAL);
        layout.setPadding(AndroidUtilities.dp(24), AndroidUtilities.dp(24), AndroidUtilities.dp(24), AndroidUtilities.dp(16));

        View icon = new View(context) {
            @Override
            protected void onDraw(Canvas canvas) {
                SintroBadge.draw(canvas, new Rect(0, 0, getWidth(), getHeight()), 1f);
            }
        };
        layout.addView(icon, new LinearLayout.LayoutParams(AndroidUtilities.dp(88), AndroidUtilities.dp(88)));

        TextView title = text(context, name + " поддерживает Lumigram", 20, Theme.getColor(Theme.key_dialogTextBlack, resourcesProvider));
        title.setTypeface(AndroidUtilities.bold());
        layout.addView(title, row(16));

        layout.addView(text(context, "Галочка Lumigram: этот аккаунт отмечен автором клиента @dexuvu за поддержку проекта.\n\n"
                + "Видна только в Lumigram. Это не верификация Telegram.", 15,
                Theme.getColor(Theme.key_windowBackgroundWhiteGrayText, resourcesProvider)), row(10));

        TextView button = text(context, "Понятно", 15, 0xffffffff);
        button.setTypeface(AndroidUtilities.bold());
        button.setGravity(Gravity.CENTER);
        GradientDrawable background = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{0xff9b6bff, 0xff5b3df0});
        background.setCornerRadius(AndroidUtilities.dp(14));
        button.setBackground(background);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(48));
        params.topMargin = AndroidUtilities.dp(22);
        layout.addView(button, params);

        BottomSheet.Builder builder = new BottomSheet.Builder(context, false, resourcesProvider);
        builder.setCustomView(layout);
        BottomSheet sheet = builder.create();
        button.setOnClickListener(v -> sheet.dismiss());
        fragment.showDialog(sheet);
    }

    private static TextView text(Context context, String value, int size, int color) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_DIP, size);
        view.setTextColor(color);
        view.setGravity(Gravity.CENTER_HORIZONTAL);
        return view;
    }

    private static LinearLayout.LayoutParams row(int top) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = AndroidUtilities.dp(top);
        return params;
    }
}
