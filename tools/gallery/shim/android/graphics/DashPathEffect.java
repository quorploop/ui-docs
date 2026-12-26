package android.graphics;

public class DashPathEffect extends PathEffect {
    private final float[] intervals;
    private final float phase;
    public DashPathEffect(float[] intervals, float phase) { this.intervals = intervals.clone(); this.phase = phase; }
    String css() {
        StringBuilder s = new StringBuilder();
        for (float f : intervals) { if (s.length() > 0) s.append(','); s.append(f); }
        return s.toString();
    }
    float phase() { return phase; }
}
