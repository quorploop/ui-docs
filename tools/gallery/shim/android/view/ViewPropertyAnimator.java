package android.view;

import android.animation.TimeInterpolator;
import de.quorploop.mp02.web.Loop;

/** View.animate(): translation, scale and alpha from where they stand to the targets set, on the frame loop. */
public class ViewPropertyAnimator implements Loop.Ticker {
    private final View v;
    private long duration = 300, delay, start;
    private TimeInterpolator interpolator = new android.view.animation.AccelerateDecelerateInterpolator();
    private final float[] from = new float[6], to = new float[6];
    private final boolean[] set = new boolean[6];
    private boolean running;
    private Runnable endAction, startAction;

    ViewPropertyAnimator(View v) { this.v = v; }

    public ViewPropertyAnimator translationX(float x) { set[0] = true; to[0] = x; return schedule(); }
    public ViewPropertyAnimator translationY(float y) { set[1] = true; to[1] = y; return schedule(); }
    public ViewPropertyAnimator scaleX(float s) { set[2] = true; to[2] = s; return schedule(); }
    public ViewPropertyAnimator scaleY(float s) { set[3] = true; to[3] = s; return schedule(); }
    public ViewPropertyAnimator alpha(float a) { set[4] = true; to[4] = a; return schedule(); }
    public ViewPropertyAnimator translationXBy(float x) { return translationX(v.getTranslationX() + x); }
    public ViewPropertyAnimator alphaBy(float a) { return alpha(v.getAlpha() + a); }
    public ViewPropertyAnimator setDuration(long d) { duration = d; return this; }
    public long getDuration() { return duration; }
    public ViewPropertyAnimator setStartDelay(long d) { delay = d; return this; }
    public ViewPropertyAnimator setInterpolator(TimeInterpolator i) { interpolator = i; return this; }
    public ViewPropertyAnimator withEndAction(Runnable r) { endAction = r; return this; }
    public ViewPropertyAnimator withStartAction(Runnable r) { startAction = r; return this; }
    public ViewPropertyAnimator withLayer() { return this; }
    public ViewPropertyAnimator setListener(android.animation.Animator.AnimatorListener l) { return this; }

    /** As Android: the animation starts by itself on the next frame unless start() comes first. */
    private ViewPropertyAnimator schedule() { if (!running) Loop.post(this, this::start, 0); return this; }

    public void start() {
        Loop.remove(this, null);
        if (running) Loop.removeTicker(this);
        from[0] = v.getTranslationX(); from[1] = v.getTranslationY(); from[2] = v.getScaleX(); from[3] = v.getScaleY(); from[4] = v.getAlpha();
        start = Loop.uptime() + delay;
        running = true;
        Runnable s = startAction; startAction = null;
        if (s != null) s.run();
        Loop.addTicker(this);
    }

    public void cancel() {
        Loop.remove(this, null);
        if (running) { running = false; Loop.removeTicker(this); }
        for (int i = 0; i < set.length; i++) set[i] = false;
        endAction = null;
    }

    @Override public boolean tick(long now) {
        if (!running) return false;
        if (now < start) return true;
        float f = duration <= 0 ? 1 : Math.min(1, (now - start) / (float) duration);
        float e = interpolator != null ? interpolator.getInterpolation(f) : f;
        if (set[0]) v.setTranslationX(from[0] + (to[0] - from[0]) * e);
        if (set[1]) v.setTranslationY(from[1] + (to[1] - from[1]) * e);
        if (set[2]) v.setScaleX(from[2] + (to[2] - from[2]) * e);
        if (set[3]) v.setScaleY(from[3] + (to[3] - from[3]) * e);
        if (set[4]) v.setAlpha(from[4] + (to[4] - from[4]) * e);
        if (f < 1) return true;
        running = false;
        for (int i = 0; i < set.length; i++) set[i] = false;
        Runnable r = endAction; endAction = null;
        if (r != null) r.run();
        return false;
    }
}
