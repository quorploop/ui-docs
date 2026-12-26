package android.animation;

import de.quorploop.mp02.web.Loop;
import java.util.ArrayList;

/** android.animation.ValueAnimator for floats and ints, on the frame loop. */
public class ValueAnimator extends Animator implements Loop.Ticker {
    public static final int INFINITE = -1, RESTART = 1, REVERSE = 2;
    public interface AnimatorUpdateListener { void onAnimationUpdate(ValueAnimator a); }

    private float[] floats;
    private int[] ints;
    private long duration = 300, delay, start;
    private TimeInterpolator interpolator = new android.view.animation.AccelerateDecelerateInterpolator();
    private final ArrayList<AnimatorUpdateListener> updates = new ArrayList<>();
    private boolean running;
    private float fraction;
    private int repeatCount, repeatMode = RESTART, repeated;

    public ValueAnimator() { }

    public static ValueAnimator ofFloat(float... v) { ValueAnimator a = new ValueAnimator(); a.setFloatValues(v); return a; }
    public static ValueAnimator ofInt(int... v) { ValueAnimator a = new ValueAnimator(); a.setIntValues(v); return a; }
    public void setFloatValues(float... v) { floats = v.clone(); ints = null; }
    public void setIntValues(int... v) { ints = v.clone(); floats = null; }

    @Override public ValueAnimator setDuration(long d) { duration = d; return this; }
    @Override public long getDuration() { return duration; }
    @Override public void setStartDelay(long d) { delay = d; }
    @Override public void setInterpolator(TimeInterpolator i) { interpolator = i; }
    public void setRepeatCount(int n) { repeatCount = n; }
    public void setRepeatMode(int m) { repeatMode = m; }
    public void addUpdateListener(AnimatorUpdateListener l) { updates.add(l); }
    public void removeUpdateListener(AnimatorUpdateListener l) { updates.remove(l); }
    public void removeAllUpdateListeners() { updates.clear(); }
    @Override public boolean isRunning() { return running; }
    public float getAnimatedFraction() { return fraction; }

    public Object getAnimatedValue() {
        float e = interpolator != null ? interpolator.getInterpolation(fraction) : fraction;
        if (floats != null) return value(floats, e);
        if (ints != null) {
            float[] f = new float[ints.length];
            for (int i = 0; i < f.length; i++) f[i] = ints[i];
            return Math.round(value(f, e));
        }
        return 0f;
    }

    private static float value(float[] v, float e) {
        if (v.length == 1) return v[0] * e;
        float pos = e * (v.length - 1);
        int i = Math.max(0, Math.min(v.length - 2, (int) Math.floor(pos)));
        return v[i] + (v[i + 1] - v[i]) * (pos - i);
    }

    @Override public void start() {
        if (running) Loop.removeTicker(this);
        running = true; fraction = 0; repeated = 0;
        start = Loop.uptime() + delay;
        for (AnimatorListener l : new ArrayList<>(listeners)) l.onAnimationStart(this);
        if (delay == 0) update();
        Loop.addTicker(this);
    }

    @Override public void cancel() {
        if (!running) return;
        running = false;
        Loop.removeTicker(this);
        for (AnimatorListener l : new ArrayList<>(listeners)) l.onAnimationCancel(this);
        for (AnimatorListener l : new ArrayList<>(listeners)) l.onAnimationEnd(this);
    }

    @Override public void end() {
        if (!running) return;
        fraction = 1; update();
        finish();
    }

    private void finish() {
        running = false;
        Loop.removeTicker(this);
        for (AnimatorListener l : new ArrayList<>(listeners)) l.onAnimationEnd(this);
    }

    private void update() { for (AnimatorUpdateListener l : new ArrayList<>(updates)) l.onAnimationUpdate(this); }

    @Override public boolean tick(long now) {
        if (!running) return false;
        if (now < start) return true;
        float f = duration <= 0 ? 1 : (now - start) / (float) duration;
        if (f >= 1 && (repeatCount == INFINITE || repeated < repeatCount)) {
            repeated++;
            start += duration;
            f -= 1;
            for (AnimatorListener l : new ArrayList<>(listeners)) l.onAnimationRepeat(this);
        }
        f = Math.min(1, f);
        fraction = repeatMode == REVERSE && repeated % 2 == 1 ? 1 - f : f;
        update();
        if (f < 1) return true;
        finish();
        return false;
    }
}
