package android.view.animation;

public class DecelerateInterpolator implements Interpolator {
    private final float factor;
    public DecelerateInterpolator() { this(1); }
    public DecelerateInterpolator(float factor) { this.factor = factor; }
    @Override public float getInterpolation(float t) {
        return factor == 1 ? 1 - (1 - t) * (1 - t) : (float) (1 - Math.pow(1 - t, 2 * factor));
    }
}
