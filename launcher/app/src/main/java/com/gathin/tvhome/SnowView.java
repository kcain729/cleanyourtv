package com.gathin.tvhome;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

import java.util.Random;

/**
 * Continuous snow behind the tiles (a theme's {@code snowfall}, while its festive skin is active). Three depths:
 * far flakes are small, faint and slow, near ones larger and quicker. Each flake's place follows from the time
 * alone, so nothing is allocated or stored per frame, and each depth is one drawPoints call. Drawn at about 30
 * frames a second, and only between {@link #start()} and {@link #stop()}: Home stops it whenever it is paused.
 */
final class SnowView extends View implements Runnable {

    /** Under two 60 Hz frames, so the next draw lands on the second one; 33 just misses it and gives 20 fps. */
    private static final long FRAME_MS = 25;
    private static final int DEPTHS = 3;
    private static final int[] ALPHA = {110, 165, 220};
    /** Flake diameter in dp, and seconds to cross the screen. */
    private static final float[] SIZE = {2f, 3.2f, 4.8f}, FALL_S = {26f, 18f, 12f};

    private final float density;
    private final Paint[] paints = new Paint[DEPTHS];
    private final float[][] points = new float[DEPTHS][];
    private final float[] x, y, sway, pace;
    private boolean running;

    SnowView(Context context, int flakes) {
        super(context);
        density = getResources().getDisplayMetrics().density;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        x = new float[flakes];
        y = new float[flakes];
        sway = new float[flakes];
        pace = new float[flakes];
        Random rnd = new Random();
        for (int i = 0; i < flakes; i++) {
            x[i] = rnd.nextFloat();
            y[i] = rnd.nextFloat();
            sway[i] = rnd.nextFloat() * 6.28f;
            pace[i] = 0.8f + rnd.nextFloat() * 0.4f;
        }
        for (int d = 0; d < DEPTHS; d++) {
            points[d] = new float[2 * ((flakes + DEPTHS - 1 - d) / DEPTHS)];
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setColor(0xFFF4F8FF);
            p.setAlpha(ALPHA[d]);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeWidth(SIZE[d] * density);
            paints[d] = p;
        }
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
        invalidate();
        postOnAnimationDelayed(this, FRAME_MS);
    }

    @Override
    protected void onDraw(Canvas c) {
        double t = getDrawingTime() / 1000.0;
        int w = getWidth(), h = getHeight();
        for (int i = 0; i < x.length; i++) {
            int d = i % DEPTHS, at = i / DEPTHS * 2;
            float r = SIZE[d] * density;
            points[d][at] = x[i] * w + 14 * density * (float) Math.sin(t * 0.6 * pace[i] + sway[i]);
            points[d][at + 1] = fallen(y[i], t, FALL_S[d] / pace[i]) * (h + 2 * r) - r;
        }
        for (int d = 0; d < DEPTHS; d++) c.drawPoints(points[d], paints[d]);
    }

    /** How far down its fall a flake is, 0 to 1, starting over from the top once it has left the bottom. */
    static float fallen(float from, double seconds, float fallSeconds) {
        return (float) ((from + seconds / fallSeconds) % 1.0);
    }
}
