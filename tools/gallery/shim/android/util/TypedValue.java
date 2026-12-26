package android.util;

public class TypedValue {
    public static final int COMPLEX_UNIT_PX = 0, COMPLEX_UNIT_DIP = 1, COMPLEX_UNIT_SP = 2, COMPLEX_UNIT_PT = 3,
        COMPLEX_UNIT_IN = 4, COMPLEX_UNIT_MM = 5;
    /** The MP02's 240 dpi: 1 dp = 1.5 px; font scale 1. */
    public static float applyDimension(int unit, float value, DisplayMetrics m) {
        switch (unit) {
            case COMPLEX_UNIT_PX: return value;
            case COMPLEX_UNIT_DIP: case COMPLEX_UNIT_SP: return value * 1.5f;
            case COMPLEX_UNIT_PT: return value * 240 / 72f;
            case COMPLEX_UNIT_IN: return value * 240;
            case COMPLEX_UNIT_MM: return value * 240 / 25.4f;
            default: return 0;
        }
    }
}
