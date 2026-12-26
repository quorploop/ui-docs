package android.graphics;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;

/** android.graphics.Canvas on a browser 2D context. Coordinates are points; the context is scaled to its pixels. */
public class Canvas {
    private final JSObject ctx;
    private final int width, height;
    private final float scale;
    private int saves;

    public Canvas(Bitmap b) {
        this(b.context(), b.getWidth(), b.getHeight(), b.scale());
    }

    /** Web stand-in only: a canvas on the context ctx of w x h points at scale pixels per point. */
    public Canvas(JSObject ctx, int w, int h, float scale) {
        this.ctx = ctx; this.width = w; this.height = h; this.scale = scale;
        reset(ctx, scale);
    }

    public int getWidth() { return width; }
    public int getHeight() { return height; }

    /** Web stand-in only: undoes every save (the context is used again next frame). */
    public void finish() { while (saves > 0) restore(); }

    // ---------------------------------------------------------------- state

    public int save() { jsSave(ctx); return ++saves; }
    public void restore() { if (saves > 0) { saves--; jsRestore(ctx); } }
    public int getSaveCount() { return saves + 1; }
    public void restoreToCount(int count) { while (saves + 1 > count && saves > 0) restore(); }
    public void translate(float dx, float dy) { jsTranslate(ctx, dx, dy); }
    public void scale(float sx, float sy) { jsScale(ctx, sx, sy); }
    public final void scale(float sx, float sy, float px, float py) { translate(px, py); scale(sx, sy); translate(-px, -py); }
    public void rotate(float degrees) { jsRotate(ctx, degrees * Math.PI / 180); }
    public final void rotate(float degrees, float px, float py) { translate(px, py); rotate(degrees); translate(-px, -py); }
    /** Web stand-in only: multiplies the alpha of everything drawn until the next restore. */
    public void multiplyAlpha(float a) { jsAlpha(ctx, a); }

    public boolean clipRect(float l, float t, float r, float b) { jsClip(ctx, l, t, r - l, b - t); return r > l && b > t; }
    public boolean clipRect(int l, int t, int r, int b) { return clipRect((float) l, (float) t, (float) r, (float) b); }
    public boolean clipRect(Rect r) { return clipRect(r.left, r.top, r.right, r.bottom); }
    public boolean clipRect(RectF r) { return clipRect(r.left, r.top, r.right, r.bottom); }
    public boolean clipPath(Path p) { jsClipPath(ctx, p.path(), p.rule()); return true; }

    // ---------------------------------------------------------------- drawing

    public void drawColor(int color) { jsFillAll(ctx, Paint.css(color), width, height); }
    public void drawColor(int color, PorterDuff.Mode mode) {
        if (mode == PorterDuff.Mode.CLEAR) jsClearAll(ctx, width, height); else drawColor(color);
    }
    public void drawRGB(int r, int g, int b) { drawColor(Color.rgb(r, g, b)); }
    public void drawPaint(Paint p) { if (fill(p)) jsFillRectOnly(ctx, 0, 0, width, height); }

    public void drawRect(float l, float t, float r, float b, Paint p) {
        if (fill(p)) jsFillRectOnly(ctx, l, t, r - l, b - t);
        if (stroke(p)) jsStrokeRect(ctx, l, t, r - l, b - t);
    }
    public void drawRect(RectF r, Paint p) { drawRect(r.left, r.top, r.right, r.bottom, p); }
    public void drawRect(Rect r, Paint p) { drawRect(r.left, r.top, r.right, r.bottom, p); }

    public void drawCircle(float cx, float cy, float radius, Paint p) {
        if (radius <= 0) return;
        jsEllipsePath(ctx, cx, cy, radius, radius);
        paintPath(p);
    }

    public void drawOval(RectF r, Paint p) { drawOval(r.left, r.top, r.right, r.bottom, p); }
    public void drawOval(float l, float t, float r, float b, Paint p) {
        if (r <= l || b <= t) return;
        jsEllipsePath(ctx, (l + r) / 2, (t + b) / 2, (r - l) / 2, (b - t) / 2);
        paintPath(p);
    }

    public void drawArc(RectF o, float start, float sweep, boolean useCenter, Paint p) {
        drawArc(o.left, o.top, o.right, o.bottom, start, sweep, useCenter, p);
    }
    public void drawArc(float l, float t, float r, float b, float start, float sweep, boolean useCenter, Paint p) {
        if (r <= l || b <= t || sweep == 0) return;
        float cx = (l + r) / 2, cy = (t + b) / 2, rx = (r - l) / 2, ry = (b - t) / 2;
        if (Math.abs(sweep) >= 360) { jsEllipsePath(ctx, cx, cy, rx, ry); paintPath(p); return; }
        double a0 = start * Math.PI / 180, a1 = (start + sweep) * Math.PI / 180;
        jsArcPath(ctx, cx, cy, rx, ry, a0, a1, sweep < 0, useCenter);
        if (fill(p)) jsFill(ctx, "nonzero");
        if (stroke(p)) jsStroke(ctx);
    }

    public void drawRoundRect(RectF r, float rx, float ry, Paint p) { drawRoundRect(r.left, r.top, r.right, r.bottom, rx, ry, p); }
    public void drawRoundRect(float l, float t, float r, float b, float rx, float ry, Paint p) {
        if (r <= l || b <= t) return;
        rx = Math.max(0, Math.min(rx, (r - l) / 2)); ry = Math.max(0, Math.min(ry, (b - t) / 2));
        jsRoundRectPath(ctx, l, t, r, b, rx, ry);
        paintPath(p);
    }

    public void drawLine(float x0, float y0, float x1, float y1, Paint p) {
        strokeStyle(p);
        jsLine(ctx, x0, y0, x1, y1);
    }

    public void drawLines(float[] pts, Paint p) { for (int i = 0; i + 3 < pts.length; i += 4) drawLine(pts[i], pts[i + 1], pts[i + 2], pts[i + 3], p); }

    public void drawPoint(float x, float y, Paint p) {
        float w = Math.max(p.getStrokeWidth(), 1 / scale);
        jsFillStyle(ctx, p.cssColor());
        if (p.getStrokeCap() == Paint.Cap.ROUND) { jsEllipsePath(ctx, x, y, w / 2, w / 2); jsFill(ctx, "nonzero"); }
        else jsFillRectOnly(ctx, x - w / 2, y - w / 2, w, w);
    }

    public void drawPath(Path path, Paint p) {
        if (fill(p)) jsFillPath(ctx, path.path(), path.rule());
        if (stroke(p)) jsStrokePath(ctx, path.path());
    }

    public void drawText(String s, float x, float y, Paint p) {
        if (s == null || s.isEmpty()) return;
        p.applyFont(ctx);
        Paint.Align a = p.getTextAlign();
        String align = a == Paint.Align.CENTER ? "center" : a == Paint.Align.RIGHT ? "right" : "left";
        if (p.getStyle() != Paint.Style.STROKE) { fillStyle(p); jsFillText(ctx, s, x, y, align); }
        if (p.getStyle() != Paint.Style.FILL || p.isFakeBoldText()) {
            strokeStyle(p);
            if (p.isFakeBoldText() && p.getStyle() == Paint.Style.FILL) jsLineWidth(ctx, p.getTextSize() / 30);
            jsStrokeText(ctx, s, x, y, align);
        }
    }
    public void drawText(String s, int start, int end, float x, float y, Paint p) { drawText(s.substring(start, end), x, y, p); }
    public void drawText(CharSequence s, int start, int end, float x, float y, Paint p) { drawText(s.subSequence(start, end).toString(), x, y, p); }
    public void drawText(char[] s, int index, int count, float x, float y, Paint p) { drawText(new String(s, index, count), x, y, p); }

    public void drawBitmap(Bitmap b, float left, float top, Paint p) {
        jsImage(ctx, b.canvas(), 0, 0, b.pixelWidth(), b.pixelHeight(), left, top, b.getWidth(), b.getHeight(), smooth(p), alpha(p));
    }
    public void drawBitmap(Bitmap b, Rect src, Rect dst, Paint p) {
        drawBitmap(b, src, dst.left, dst.top, dst.right, dst.bottom, p);
    }
    public void drawBitmap(Bitmap b, Rect src, RectF dst, Paint p) {
        drawBitmap(b, src, dst.left, dst.top, dst.right, dst.bottom, p);
    }
    private void drawBitmap(Bitmap b, Rect src, float l, float t, float r, float bo, Paint p) {
        float s = b.scale();
        float sx = src == null ? 0 : src.left * s, sy = src == null ? 0 : src.top * s;
        float sw = src == null ? b.pixelWidth() : src.width() * s, sh = src == null ? b.pixelHeight() : src.height() * s;
        if (sw <= 0 || sh <= 0 || r <= l || bo <= t) return;
        jsImage(ctx, b.canvas(), sx, sy, sw, sh, l, t, r - l, bo - t, smooth(p), alpha(p));
    }

    private static boolean smooth(Paint p) { return p != null && p.isFilterBitmap(); }
    private static float alpha(Paint p) { return p == null ? 1 : p.getAlpha() / 255f; }

    // ---------------------------------------------------------------- paint to context

    private boolean fill(Paint p) {
        if (p.getStyle() == Paint.Style.STROKE) return false;
        fillStyle(p);
        return true;
    }

    private boolean stroke(Paint p) {
        if (p.getStyle() == Paint.Style.FILL) return false;
        strokeStyle(p);
        return true;
    }

    private void fillStyle(Paint p) {
        Shader s = p.getShader();
        if (s != null) jsFillStyle(ctx, s.create(ctx, p.getAlpha())); else jsFillStyle(ctx, p.cssColor());
    }

    private void strokeStyle(Paint p) {
        Shader s = p.getShader();
        if (s != null) jsStrokeStyleObject(ctx, s.create(ctx, p.getAlpha())); else jsStrokeStyle(ctx, p.cssColor());
        float w = p.getStrokeWidth() > 0 ? p.getStrokeWidth() : 1 / scale;
        Paint.Cap c = p.getStrokeCap();
        Paint.Join j = p.getStrokeJoin();
        PathEffect e = p.getPathEffect();
        String dash = e instanceof DashPathEffect ? ((DashPathEffect) e).css() : "";
        float phase = e instanceof DashPathEffect ? ((DashPathEffect) e).phase() : 0;
        jsStrokeSetup(ctx, w, c == Paint.Cap.ROUND ? "round" : c == Paint.Cap.SQUARE ? "square" : "butt",
            j == Paint.Join.ROUND ? "round" : j == Paint.Join.BEVEL ? "bevel" : "miter", p.getStrokeMiter(), dash, phase);
    }

    private void paintPath(Paint p) {
        if (fill(p)) jsFill(ctx, "nonzero");
        if (stroke(p)) jsStroke(ctx);
    }

    // ---------------------------------------------------------------- JavaScript

    @JSBody(params = {"c", "s"}, script = "c.setTransform(s, 0, 0, s, 0, 0); c.globalAlpha = 1; c.imageSmoothingEnabled = true;")
    private static native void reset(JSObject c, float s);
    @JSBody(params = {"c"}, script = "c.save();") private static native void jsSave(JSObject c);
    @JSBody(params = {"c"}, script = "c.restore();") private static native void jsRestore(JSObject c);
    @JSBody(params = {"c", "x", "y"}, script = "c.translate(x, y);") private static native void jsTranslate(JSObject c, float x, float y);
    @JSBody(params = {"c", "x", "y"}, script = "c.scale(x, y);") private static native void jsScale(JSObject c, float x, float y);
    @JSBody(params = {"c", "a"}, script = "c.rotate(a);") private static native void jsRotate(JSObject c, double a);
    @JSBody(params = {"c", "a"}, script = "c.globalAlpha *= a;") private static native void jsAlpha(JSObject c, float a);
    @JSBody(params = {"c", "x", "y", "w", "h"}, script = "c.beginPath(); c.rect(x, y, Math.max(0, w), Math.max(0, h)); c.clip();")
    private static native void jsClip(JSObject c, float x, float y, float w, float h);
    @JSBody(params = {"c", "p", "r"}, script = "c.clip(p, r);") private static native void jsClipPath(JSObject c, JSObject p, String r);
    @JSBody(params = {"c", "s", "w", "h"}, script = "c.save(); c.setTransform(1, 0, 0, 1, 0, 0); c.fillStyle = s;"
        + " c.fillRect(0, 0, c.canvas.width, c.canvas.height); c.restore();")
    private static native void jsFillAll(JSObject c, String s, int w, int h);
    @JSBody(params = {"c", "w", "h"}, script = "c.save(); c.setTransform(1, 0, 0, 1, 0, 0);"
        + " c.clearRect(0, 0, c.canvas.width, c.canvas.height); c.restore();") private static native void jsClearAll(JSObject c, int w, int h);
    @JSBody(params = {"c", "x", "y", "w", "h"}, script = "c.fillRect(x, y, w, h);")
    private static native void jsFillRectOnly(JSObject c, float x, float y, float w, float h);
    @JSBody(params = {"c", "x", "y", "w", "h"}, script = "c.strokeRect(x, y, w, h);")
    private static native void jsStrokeRect(JSObject c, float x, float y, float w, float h);
    @JSBody(params = {"c", "s"}, script = "c.fillStyle = s;") private static native void jsFillStyle(JSObject c, String s);
    @JSBody(params = {"c", "s"}, script = "c.fillStyle = s;") private static native void jsFillStyle(JSObject c, JSObject s);
    @JSBody(params = {"c", "s"}, script = "c.strokeStyle = s;") private static native void jsStrokeStyle(JSObject c, String s);
    @JSBody(params = {"c", "s"}, script = "c.strokeStyle = s;") private static native void jsStrokeStyleObject(JSObject c, JSObject s);
    @JSBody(params = {"c", "w"}, script = "c.lineWidth = w;") private static native void jsLineWidth(JSObject c, float w);
    @JSBody(params = {"c", "w", "cap", "join", "miter", "dash", "phase"}, script = "c.lineWidth = w; c.lineCap = cap; c.lineJoin = join;"
        + " c.miterLimit = miter; c.setLineDash(dash ? dash.split(',').map(Number) : []); c.lineDashOffset = phase;")
    private static native void jsStrokeSetup(JSObject c, float w, String cap, String join, float miter, String dash, float phase);
    @JSBody(params = {"c", "x", "y", "rx", "ry"}, script = "c.beginPath(); c.ellipse(x, y, rx, ry, 0, 0, 2 * Math.PI);")
    private static native void jsEllipsePath(JSObject c, float x, float y, float rx, float ry);
    @JSBody(params = {"c", "x", "y", "rx", "ry", "a0", "a1", "ccw", "center"}, script = "c.beginPath(); if (center) c.moveTo(x, y);"
        + " c.ellipse(x, y, rx, ry, 0, a0, a1, ccw); if (center) c.closePath();")
    private static native void jsArcPath(JSObject c, float x, float y, float rx, float ry, double a0, double a1, boolean ccw, boolean center);
    @JSBody(params = {"c", "l", "t", "r", "b", "rx", "ry"}, script = "c.beginPath(); c.moveTo(l + rx, t); c.lineTo(r - rx, t); c.ellipse(r - rx, t + ry, rx, ry, 0, -Math.PI / 2, 0);"
        + " c.lineTo(r, b - ry); c.ellipse(r - rx, b - ry, rx, ry, 0, 0, Math.PI / 2); c.lineTo(l + rx, b);"
        + " c.ellipse(l + rx, b - ry, rx, ry, 0, Math.PI / 2, Math.PI); c.lineTo(l, t + ry);"
        + " c.ellipse(l + rx, t + ry, rx, ry, 0, Math.PI, 1.5 * Math.PI); c.closePath();")
    private static native void jsRoundRectPath(JSObject c, float l, float t, float r, float b, float rx, float ry);
    @JSBody(params = {"c", "r"}, script = "c.fill(r);") private static native void jsFill(JSObject c, String r);
    @JSBody(params = {"c"}, script = "c.stroke();") private static native void jsStroke(JSObject c);
    @JSBody(params = {"c", "p", "r"}, script = "c.fill(p, r);") private static native void jsFillPath(JSObject c, JSObject p, String r);
    @JSBody(params = {"c", "p"}, script = "c.stroke(p);") private static native void jsStrokePath(JSObject c, JSObject p);
    @JSBody(params = {"c", "x0", "y0", "x1", "y1"}, script = "c.beginPath(); c.moveTo(x0, y0); c.lineTo(x1, y1); c.stroke();")
    private static native void jsLine(JSObject c, float x0, float y0, float x1, float y1);
    @JSBody(params = {"c", "s", "x", "y", "a"}, script = "c.textAlign = a; c.fillText(s, x, y);")
    private static native void jsFillText(JSObject c, String s, float x, float y, String a);
    @JSBody(params = {"c", "s", "x", "y", "a"}, script = "c.textAlign = a; c.strokeText(s, x, y);")
    private static native void jsStrokeText(JSObject c, String s, float x, float y, String a);
    @JSBody(params = {"c", "img", "sx", "sy", "sw", "sh", "x", "y", "w", "h", "smooth", "alpha"}, script = "c.save();"
        + " c.imageSmoothingEnabled = smooth; c.globalAlpha *= alpha; c.drawImage(img, sx, sy, sw, sh, x, y, w, h); c.restore();")
    private static native void jsImage(JSObject c, JSObject img, float sx, float sy, float sw, float sh, float x, float y, float w, float h,
        boolean smooth, float alpha);
}
