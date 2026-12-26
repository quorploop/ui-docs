package android.view.animation;

public class AccelerateInterpolator implements Interpolator {
    private final float factor;
    public AccelerateInterpolator() { this(1); }
    public AccelerateInterpolator(float factor) { this.factor = factor; }
    @Override public float getInterpolation(float t) { return factor == 1 ? t * t : (float) Math.pow(t, 2 * factor); }
}
