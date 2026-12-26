package android.graphics;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;

/** android.graphics.Path on a browser Path2D. */
public class Path {
    public enum FillType { WINDING, EVEN_ODD, INVERSE_WINDING, INVERSE_EVEN_ODD }
    public enum Direction { CW, CCW }

    private JSObject p = create();
    private FillType fill = FillType.WINDING;
    private boolean empty = true;
    private float lastX, lastY;

    public Path() { }
    public Path(Path src) { set(src); }

    public void set(Path src) { p = copy(src.p); fill = src.fill; empty = src.empty; lastX = src.lastX; lastY = src.lastY; }
    public void reset() { p = create(); empty = true; lastX = 0; lastY = 0; }
    public void rewind() { reset(); }
    public boolean isEmpty() { return empty; }
    public FillType getFillType() { return fill; }
    public void setFillType(FillType f) { fill = f; }

    public void moveTo(float x, float y) { jsMove(p, x, y); lastX = x; lastY = y; empty = false; }
    public void rMoveTo(float dx, float dy) { moveTo(lastX + dx, lastY + dy); }
    public void lineTo(float x, float y) { if (empty) moveTo(0, 0); jsLine(p, x, y); lastX = x; lastY = y; }
    public void rLineTo(float dx, float dy) { lineTo(lastX + dx, lastY + dy); }
    public void quadTo(float x1, float y1, float x2, float y2) { if (empty) moveTo(0, 0); jsQuad(p, x1, y1, x2, y2); lastX = x2; lastY = y2; }
    public void cubicTo(float x1, float y1, float x2, float y2, float x3, float y3) {
        if (empty) moveTo(0, 0);
        jsCubic(p, x1, y1, x2, y2, x3, y3); lastX = x3; lastY = y3;
    }
    public void close() { jsClose(p); }

    public void addRect(float l, float t, float r, float b, Direction d) { jsRect(p, l, t, r - l, b - t); empty = false; }
    public void addRect(RectF r, Direction d) { addRect(r.left, r.top, r.right, r.bottom, d); }
    public void addCircle(float x, float y, float r, Direction d) { jsEllipse(p, x, y, r, r, d == Direction.CCW); empty = false; }
    public void addOval(RectF o, Direction d) { addOval(o.left, o.top, o.right, o.bottom, d); }
    public void addOval(float l, float t, float r, float b, Direction d) {
        jsEllipse(p, (l + r) / 2, (t + b) / 2, (r - l) / 2, (b - t) / 2, d == Direction.CCW); empty = false;
    }
    public void addRoundRect(RectF r, float rx, float ry, Direction d) {
        float l = r.left, t = r.top, ri = r.right, b = r.bottom;
        rx = Math.min(rx, (ri - l) / 2); ry = Math.min(ry, (b - t) / 2);
        jsRoundRect(p, l, t, ri, b, rx, ry); empty = false;
    }
    public void addArc(RectF o, float start, float sweep) { arcTo(o, start, sweep, true); }
    public void arcTo(RectF o, float start, float sweep, boolean forceMoveTo) {
        float cx = o.centerX(), cy = o.centerY(), rx = o.width() / 2, ry = o.height() / 2;
        double a0 = Math.toRadians(start), a1 = Math.toRadians(start + sweep);
        float sx = (float) (cx + rx * Math.cos(a0)), sy = (float) (cy + ry * Math.sin(a0));
        if (forceMoveTo || empty) moveTo(sx, sy); else lineTo(sx, sy);
        jsArc(p, cx, cy, rx, ry, a0, a1, sweep < 0);
        lastX = (float) (cx + rx * Math.cos(a1)); lastY = (float) (cy + ry * Math.sin(a1));
    }
    public void arcTo(RectF o, float start, float sweep) { arcTo(o, start, sweep, false); }
    public void addPath(Path src) { jsAdd(p, src.p); empty &= src.empty; }

    /** Web stand-in only. */
    public JSObject path() { return p; }
    String rule() { return fill == FillType.EVEN_ODD || fill == FillType.INVERSE_EVEN_ODD ? "evenodd" : "nonzero"; }

    @JSBody(script = "return new Path2D();") private static native JSObject create();
    @JSBody(params = {"p"}, script = "return new Path2D(p);") private static native JSObject copy(JSObject p);
    @JSBody(params = {"p", "x", "y"}, script = "p.moveTo(x, y);") private static native void jsMove(JSObject p, float x, float y);
    @JSBody(params = {"p", "x", "y"}, script = "p.lineTo(x, y);") private static native void jsLine(JSObject p, float x, float y);
    @JSBody(params = {"p", "a", "b", "c", "d"}, script = "p.quadraticCurveTo(a, b, c, d);")
    private static native void jsQuad(JSObject p, float a, float b, float c, float d);
    @JSBody(params = {"p", "a", "b", "c", "d", "e", "f"}, script = "p.bezierCurveTo(a, b, c, d, e, f);")
    private static native void jsCubic(JSObject p, float a, float b, float c, float d, float e, float f);
    @JSBody(params = {"p"}, script = "p.closePath();") private static native void jsClose(JSObject p);
    @JSBody(params = {"p", "x", "y", "w", "h"}, script = "p.rect(x, y, w, h);") private static native void jsRect(JSObject p, float x, float y, float w, float h);
    @JSBody(params = {"p", "x", "y", "rx", "ry", "ccw"}, script = "p.moveTo(x + rx, y); p.ellipse(x, y, rx, ry, 0, 0, 2 * Math.PI, ccw); p.closePath();")
    private static native void jsEllipse(JSObject p, float x, float y, float rx, float ry, boolean ccw);
    @JSBody(params = {"p", "x", "y", "rx", "ry", "a0", "a1", "ccw"}, script = "p.ellipse(x, y, rx, ry, 0, a0, a1, ccw);")
    private static native void jsArc(JSObject p, float x, float y, float rx, float ry, double a0, double a1, boolean ccw);
    @JSBody(params = {"p", "l", "t", "r", "b", "rx", "ry"}, script = "p.moveTo(l + rx, t); p.lineTo(r - rx, t); p.ellipse(r - rx, t + ry, rx, ry, 0, -Math.PI / 2, 0);"
        + " p.lineTo(r, b - ry); p.ellipse(r - rx, b - ry, rx, ry, 0, 0, Math.PI / 2); p.lineTo(l + rx, b);"
        + " p.ellipse(l + rx, b - ry, rx, ry, 0, Math.PI / 2, Math.PI); p.lineTo(l, t + ry);"
        + " p.ellipse(l + rx, t + ry, rx, ry, 0, Math.PI, 1.5 * Math.PI); p.closePath();")
    private static native void jsRoundRect(JSObject p, float l, float t, float r, float b, float rx, float ry);
    @JSBody(params = {"p", "q"}, script = "p.addPath(q);") private static native void jsAdd(JSObject p, JSObject q);
}
