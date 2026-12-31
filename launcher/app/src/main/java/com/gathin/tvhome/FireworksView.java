package com.gathin.tvhome;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

/**
 * The clock screensaver's New Year (a theme's {@code new_year_show_until}): fireworks behind the clock, a countdown
 * in place of the clock for the last hour of 31 December, and a greeting for the first hour of 1 January. Each
 * burst follows from the time alone, so nothing is allocated per particle or kept between frames.
 */
final class FireworksView extends View implements Runnable {

    static final int SHOW = 0, COUNTDOWN = 1, MIDNIGHT = 2;
    /** Bursts in the air at once, sparks in each, and how long one lasts from launch to fade. */
    private static final int BURSTS = 5, SPARKS = 80;
    private static final float CYCLE_S = 3.6f, RISE = 0.22f;
    private static final long FRAME_MS = 25, STILL_MS = 1000;
    private static final int[] COLOURS = {0xFF46D6FF, 0xFFFF4FA3, 0xFFFFC24A, 0xFF8DFF7A, 0xFFB67BFF, 0xFFFF6B4A};

    private final Paint trail = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tip = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float[] lines = new float[SPARKS * 4], tips = new float[SPARKS * 2];
    private final View clock;
    private final String greeting;
    private final boolean moving;
    private boolean running;

    FireworksView(Context context, View clock, String greeting, boolean moving) {
        super(context);
        this.clock = clock;
        this.greeting = greeting;
        this.moving = moving;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        float dp = getResources().getDisplayMetrics().density;
        trail.setStrokeCap(Paint.Cap.ROUND);
        trail.setStrokeWidth(2.4f * dp);
        tip.setStrokeCap(Paint.Cap.ROUND);
        tip.setStrokeWidth(4.5f * dp);
        text.setTextAlign(Paint.Align.CENTER);
    }

    /** The last day of the show, or null when the value is absent or not a date. */
    static LocalDate until(String value) {
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    static int stage(LocalDateTime now) {
        if (now.getMonthValue() == 12 && now.getDayOfMonth() == 31 && now.getHour() == 23) return COUNTDOWN;
        if (now.getDayOfYear() == 1 && now.getHour() == 0) return MIDNIGHT;
        return SHOW;
    }

    /** {@code 00:MM:SS} to the coming midnight, rounded up so it reads 00:00:01 in the last second. */
    static String left(LocalDateTime now) {
        long ms = ChronoUnit.MILLIS.between(now, now.toLocalDate().plusDays(1).atStartOfDay());
        long s = (ms + 999) / 1000;
        return String.format(Locale.ROOT, "%02d:%02d:%02d", s / 3600, s / 60 % 60, s % 60);
    }

    void start() {
        if (running) return;
        running = true;
        run();
    }

    void stop() {
        running = false;
        removeCallbacks(this);
    }

    @Override
    public void run() {
        if (!running) return;
        clock.setVisibility(stage(LocalDateTime.now()) == SHOW ? VISIBLE : INVISIBLE);
        invalidate();
        postOnAnimationDelayed(this, moving ? FRAME_MS : STILL_MS);
    }

    @Override
    protected void onDraw(Canvas c) {
        int w = getWidth(), h = getHeight();
        if (moving) {
            double t = getDrawingTime() / 1000.0;
            for (int i = 0; i < BURSTS; i++) burst(c, i, t / CYCLE_S + i / (double) BURSTS, w, h);
        }
        LocalDateTime now = LocalDateTime.now();
        int stage = stage(now);
        if (stage == SHOW) return;
        // A new spot each minute, so the large digits never rest on the same pixels.
        float x = w / 2f + (now.getMinute() % 5 - 2) * w * 0.01f, y = h * 0.02f * (now.getMinute() % 3 - 1);
        boolean counting = stage == COUNTDOWN;
        write(c, counting ? String.valueOf(now.getYear() + 1) : greeting, x, y + h * 0.36f, h * 0.09f, 0xFFFFE3A3);
        write(c, counting ? left(now) : String.valueOf(now.getYear()), x, y + h * 0.66f, h * 0.24f, 0xFFFFFFFF);
    }

    private void write(Canvas c, String s, float x, float y, float size, int colour) {
        text.setTextSize(size);
        text.setColor(colour);
        text.setShadowLayer(size * 0.2f, 0, 0, 0xFF000000);
        c.drawText(s, x, y, text);
    }

    /** One rocket and its burst; its place and colour change with each cycle. */
    private void burst(Canvas c, int slot, double cycles, int w, int h) {
        long n = (long) cycles * BURSTS + slot;
        float p = (float) (cycles % 1.0);
        float x = w * (0.1f + 0.8f * random(n, 1)), y = h * (0.14f + 0.45f * random(n, 2));
        // one burst in three is a gold willow: it hangs and droops long after the others have faded
        boolean willow = random(n, 5) < 0.34f;
        int colour = willow ? 0xFFFFC24A : COLOURS[(int) (random(n, 3) * COLOURS.length)];
        trail.setColor(colour);
        tip.setColor(colour);
        if (p < RISE) {
            float f = p / RISE, top = h - (h - y) * (1 - (1 - f) * (1 - f));
            trail.setAlpha(170);
            c.drawLine(x, top + h * 0.07f * (1 - f), x, top, trail);
            c.drawPoint(x, top, tip);
            return;
        }
        float f = (p - RISE) / (1 - RISE), size = h * (0.17f + 0.17f * random(n, 4)), drop = size * (willow ? 0.95f : 0.4f);
        float before = Math.max(0, f - (willow ? 0.45f : 0.3f));
        for (int i = 0; i < SPARKS; i++) {
            double a = i * 2 * Math.PI / SPARKS;
            float reach = size * (i % 3 == 0 ? 0.6f : 1f);
            float dx = (float) Math.cos(a) * reach, dy = (float) Math.sin(a) * reach;
            float out = spread(f), was = spread(before);
            lines[i * 4] = x + dx * was;
            lines[i * 4 + 1] = y + dy * was + drop * before * before;
            lines[i * 4 + 2] = tips[i * 2] = x + dx * out;
            lines[i * 4 + 3] = tips[i * 2 + 1] = y + dy * out + drop * f * f;
        }
        int alpha = (int) (255 * (1 - f * f * f));
        trail.setAlpha(alpha * 3 / 4);
        tip.setAlpha(alpha);
        c.drawLines(lines, trail);
        c.drawPoints(tips, tip);
    }

    /** Fast out of the shell, slowing to its full size. */
    static float spread(float f) {
        return 1 - (1 - f) * (1 - f) * (1 - f);
    }

    /** A value from 0 up to 1 that is the same for the same burst and purpose. */
    static float random(long burst, int purpose) {
        long v = (burst * 31 + purpose) * 0x9E3779B97F4A7C15L;
        return ((v ^ (v >>> 29)) >>> 40) / (float) (1L << 24);
    }
}
