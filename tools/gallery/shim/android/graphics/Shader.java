package android.graphics;

import org.teavm.jso.JSObject;

public class Shader {
    public enum TileMode { CLAMP, REPEAT, MIRROR }
    /** Web stand-in only: the CSS gradient or pattern for ctx, with the paint's alpha. */
    JSObject create(JSObject ctx, int alpha) { return null; }
    public void setLocalMatrix(Matrix m) { }
}
