package com.gathin.tvhome;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.view.View;

import java.util.Random;

/**
 * Santa's sleigh and three reindeer crossing the clock screensaver's sky (a theme's {@code santa_flyover}). The
 * shapes are those of themes/christmas/make_wallpaper.py, drawn here so the legs can gallop and the team can bob.
 * It draws only during a {@link #fly()}; between flights the view is gone and costs nothing.
 */
final class SleighView extends View {

    static final long FLIGHT_MS = 16_000;
    /** The team's length in its own units, from the gift sack to the glow of the leading nose. */
    private static final float LENGTH = 620f;
    /** Share of the screen's width the team spans. */
    private static final float SPAN = 0.34f;
    private static final int FUR = 0xFF8A5C50, RED = 0xFFBE2434, GOLD = 0xFFE1BE5A, WHITE = 0xFFF0F0F5;
    private static final float[] DEER_X = {270f, 383f, 496f};
    /** Each leg: where it leaves the body, then where the hoof is at full stretch. */
    private static final float[][] LEGS = {{-22, 8, -46, 26}, {-10, 10, -30, 32}, {14, 10, 40, 22}, {24, 8, 52, 14}};

    private final Random random = new Random();
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path neck = poly(18, -6, 34, -34, 44, -28, 30, 4);
    private final Path muzzle = poly(52, -34, 68, -30, 54, -26);
    private final Path body = poly(-70, -30, 60, -30, 74, -52, 62, -52, 50, -12, -60, -6);
    private final Path back = poly(-70, -30, -80, -50, -72, -50, -58, -30);
    private final Path hat = poly(-6, -82, 6, -104, 24, -92, 22, -80);
    private long start;
    private float height;

    SleighView(Context context) {
        super(context);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        setVisibility(GONE);
        line.setStyle(Paint.Style.STROKE);
        line.setStrokeCap(Paint.Cap.ROUND);
        glow.setShader(new RadialGradient(0, 0, 24, 0xD0FF3C32, 0x00FF3C32, Shader.TileMode.CLAMP));
    }

    /** One crossing, left to right, at a new height each time so it never follows the same line twice. */
    void fly() {
        height = 0.16f + 0.2f * random.nextFloat();
        start = 0;
        setVisibility(VISIBLE);
        invalidate();
    }

    void land() {
        setVisibility(GONE);
    }

    @Override
    protected void onDraw(Canvas c) {
        long now = getDrawingTime();
        if (start == 0) start = now;
        float p = (now - start) / (float) FLIGHT_MS;
        if (p >= 1f) {
            post(this::land);
            return;
        }
        float t = (now - start) / 1000f;
        int w = getWidth();
        float k = w * SPAN / LENGTH;
        c.translate(left(p) * w, getHeight() * (height + 0.03f * (float) Math.sin(p * 9f)));
        c.scale(k, k);
        c.rotate(-3f * (float) Math.cos(p * 9f));
        c.translate(100, 0);   // the gift sack reaches back to -96
        float fromX = 55, fromY = -8;
        line.setColor(0xFFAA9678);
        line.setStrokeWidth(1.5f);
        for (int i = 0; i < DEER_X.length; i++) {
            float y = bob(t, i);
            c.drawLine(fromX, fromY, DEER_X[i] - 30, y, line);
            fromX = DEER_X[i] + 28;
            fromY = y;
        }
        sleigh(c);
        for (int i = 0; i < DEER_X.length; i++) {
            c.save();
            c.translate(DEER_X[i], bob(t, i));
            reindeer(c, (float) Math.sin(t * 7f - i * 1.1f), i == DEER_X.length - 1);
            c.restore();
        }
        postInvalidateOnAnimation();
    }

    /** The team's left end as a share of the screen's width: wholly off the left at 0, wholly off the right at 1. */
    static float left(float progress) {
        return -SPAN * 1.1f + progress * (1f + SPAN * 1.2f);
    }

    private static float bob(float t, int i) {
        return -12 - 10 * i + 4 * (float) Math.sin(t * 3.5f - i * 1.1f);
    }

    private void reindeer(Canvas c, float stride, boolean nose) {
        fill.setColor(FUR);
        line.setColor(FUR);
        line.setStrokeWidth(4);
        for (int i = 0; i < LEGS.length; i++) {
            float[] l = LEGS[i];
            // fore and hind legs reach out and gather in turn, the way a gallop does
            float reach = 0.62f + 0.38f * (i < 2 ? stride : -stride);
            c.drawLine(l[0], l[1], l[0] + (l[2] - l[0]) * reach, l[3] + 8 * (1 - reach), line);
        }
        c.drawLine(-30, -4, -40, -12, line);
        c.drawOval(-30, -12, 30, 14, fill);
        c.drawPath(neck, fill);
        c.drawOval(32, -42, 56, -26, fill);
        c.drawPath(muzzle, fill);
        line.setStrokeWidth(3);
        for (int b = 0; b <= 10; b += 10) {
            c.drawLine(40 + b * 0.3f, -40, 36 + b, -62, line);
            c.drawLine(36 + b, -62, 28 + b, -74, line);
            c.drawLine(36 + b, -62, 46 + b, -72, line);
        }
        if (!nose) return;
        c.translate(67, -30);
        c.drawCircle(0, 0, 24, glow);
        fill.setColor(0xFFFF5A50);
        c.drawCircle(0, 0, 4, fill);
    }

    private void sleigh(Canvas c) {
        fill.setColor(0xFF8C5E30);
        c.drawOval(-96, -66, -44, -22, fill);   // gift sack
        fill.setColor(RED);
        c.drawOval(-20, -62, 22, -26, fill);    // Santa
        c.drawPath(body, fill);
        c.drawPath(back, fill);
        line.setColor(GOLD);
        line.setStrokeWidth(5);
        c.drawLine(-76, 12, 70, 12, line);
        c.drawLine(70, 12, 92, -8, line);
        c.drawLine(-50, 10, -50, -8, line);
        c.drawLine(30, 10, 30, -10, line);
        fill.setColor(0xFFF0CDB4);
        c.drawOval(-4, -88, 20, -62, fill);     // face
        fill.setColor(WHITE);
        c.drawOval(-2, -76, 20, -56, fill);     // beard
        fill.setColor(RED);
        c.drawPath(hat, fill);
        fill.setColor(WHITE);
        c.drawOval(18, -100, 30, -88, fill);
        c.drawRect(-8, -84, 22, -80, fill);
    }

    private static Path poly(float... xy) {
        Path p = new Path();
        p.moveTo(xy[0], xy[1]);
        for (int i = 2; i < xy.length; i += 2) p.lineTo(xy[i], xy[i + 1]);
        p.close();
        return p;
    }
}
