package android.view.animation;

/** A cubic Bézier from (0,0) to (1,1) with control points (x1,y1), (x2,y2): y for x, solved by bisection. */
public class PathInterpolator implements Interpolator {
    private final float x1, y1, x2, y2;
    public PathInterpolator(float x1, float y1, float x2, float y2) { this.x1 = x1; this.y1 = y1; this.x2 = x2; this.y2 = y2; }
    public PathInterpolator(float cx, float cy) { this(cx * 2 / 3f, cy * 2 / 3f, 1 + (cx - 1) * 2 / 3f, 1 + (cy - 1) * 2 / 3f); }
    private static float bez(float a, float b, float t) { float u = 1 - t; return 3 * u * u * t * a + 3 * u * t * t * b + t * t * t; }
    @Override public float getInterpolation(float x) {
        if (x <= 0) return 0;
        if (x >= 1) return 1;
        float lo = 0, hi = 1, t = x;
        for (int i = 0; i < 30; i++) {
            t = (lo + hi) / 2;
            if (bez(x1, x2, t) < x) lo = t; else hi = t;
        }
        return bez(y1, y2, t);
    }
}
