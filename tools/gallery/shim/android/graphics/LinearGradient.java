package android.graphics;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;

public class LinearGradient extends Shader {
    private final float x0, y0, x1, y1;
    private final int[] colors;
    private final float[] positions;

    public LinearGradient(float x0, float y0, float x1, float y1, int c0, int c1, TileMode t) {
        this(x0, y0, x1, y1, new int[]{c0, c1}, null, t);
    }

    public LinearGradient(float x0, float y0, float x1, float y1, int[] colors, float[] positions, TileMode t) {
        this.x0 = x0; this.y0 = y0; this.x1 = x1; this.y1 = y1; this.colors = colors.clone();
        this.positions = positions == null ? null : positions.clone();
    }

    @Override JSObject create(JSObject ctx, int alpha) {
        JSObject g = jsCreate(ctx, x0, y0, x1, y1);
        for (int i = 0; i < colors.length; i++) {
            float at = positions != null ? positions[i] : colors.length == 1 ? 0 : i / (float) (colors.length - 1);
            int c = colors[i];
            int a = (c >>> 24) * alpha / 255;
            jsStop(g, Math.max(0, Math.min(1, at)), Paint.css((c & 0xffffff) | (a << 24)));
        }
        return g;
    }

    @JSBody(params = {"c", "a", "b", "d", "e"}, script = "return c.createLinearGradient(a, b, d, e);")
    private static native JSObject jsCreate(JSObject c, float a, float b, float d, float e);
    @JSBody(params = {"g", "at", "s"}, script = "g.addColorStop(at, s);") private static native void jsStop(JSObject g, float at, String s);
}
