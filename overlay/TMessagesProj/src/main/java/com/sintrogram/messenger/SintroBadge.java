package com.sintrogram.messenger;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.Shader;

/** The SintroGram verification mark: a violet shield with an "S" and a gold spark. */
public final class SintroBadge {
    public static final long ID = -7777000001L;

    private static final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint spark = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Path shield = new Path();
    private static final Path letter = new Path();

    static {
        shield.moveTo(12, 1);
        shield.lineTo(22, 5);
        shield.lineTo(22, 12);
        shield.cubicTo(22, 18, 17.5f, 21.5f, 12, 23.5f);
        shield.cubicTo(6.5f, 21.5f, 2, 18, 2, 12);
        shield.lineTo(2, 5);
        shield.close();
        fill.setShader(new LinearGradient(2, 1, 22, 23, 0xff9b7bff, 0xff4a35d9, Shader.TileMode.CLAMP));
        letter.moveTo(15.2f, 8.2f);
        letter.cubicTo(14, 6.4f, 8.8f, 6.4f, 8.8f, 9.4f);
        letter.cubicTo(8.8f, 12.2f, 15.4f, 11.6f, 15.4f, 14.8f);
        letter.cubicTo(15.4f, 17.9f, 9.8f, 17.9f, 8.6f, 15.8f);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(2.4f);
        stroke.setStrokeCap(Paint.Cap.ROUND);
        stroke.setColor(0xffffffff);
        spark.setColor(0xffffd45e);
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
        spark.setAlpha(a);
        canvas.drawPath(shield, fill);
        canvas.drawPath(letter, stroke);
        canvas.drawCircle(18, 6.5f, 1.5f, spark);
        canvas.restore();
    }
}
