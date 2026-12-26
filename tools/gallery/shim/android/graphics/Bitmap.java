package android.graphics;

import de.quorploop.mp02.web.JS;
import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;

/**
 * android.graphics.Bitmap on an offscreen canvas. A bitmap drawn into (a map picture) keeps the screen's pixels per
 * point, so it stays sharp; pixels set one by one are put in place without smoothing.
 */
public final class Bitmap {
    public enum Config { ALPHA_8, RGB_565, ARGB_4444, ARGB_8888, HARDWARE, RGBA_F16 }

    private final int width, height;
    private final int scale;
    private final JSObject canvas, ctx;
    private final Config config;
    private boolean recycled;

    private Bitmap(int w, int h, Config c) {
        width = w; height = h; config = c;
        scale = Math.max(1, JS.screenScale());
        canvas = JS.createCanvas(w * scale, h * scale);
        ctx = JS.context(canvas);
    }

    public static Bitmap createBitmap(int w, int h, Config c) {
        if (w <= 0 || h <= 0) throw new IllegalArgumentException("width and height must be > 0");
        Bitmap b = new Bitmap(w, h, c);
        if (c == Config.RGB_565) b.eraseColor(0xff000000);
        return b;
    }

    public static Bitmap createBitmap(int[] colors, int w, int h, Config c) {
        Bitmap b = createBitmap(w, h, c);
        b.setPixels(colors, 0, w, 0, 0, w, h);
        return b;
    }

    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public Config getConfig() { return config; }
    public void recycle() { recycled = true; }
    public boolean isRecycled() { return recycled; }
    public boolean hasAlpha() { return config != Config.RGB_565; }

    public void eraseColor(int c) { jsErase(ctx, Paint.css(c)); }

    public void setPixels(int[] px, int offset, int stride, int x, int y, int w, int h) {
        if (w <= 0 || h <= 0) return;
        int[] rgba = new int[w * h];
        boolean opaque = config == Config.RGB_565;
        for (int j = 0; j < h; j++)
            for (int i = 0; i < w; i++) {
                int c = px[offset + j * stride + i];
                rgba[j * w + i] = opaque ? c | 0xff000000 : c;
            }
        jsPut(ctx, picture(rgba, w, h), x, y, w, h, scale);
    }

    public void setPixel(int x, int y, int c) { setPixels(new int[]{c}, 0, 1, x, y, 1, 1); }

    public void getPixels(int[] px, int offset, int stride, int x, int y, int w, int h) {
        if (w <= 0 || h <= 0) return;
        int[] got = jsGet(canvas, x, y, w, h, scale);
        for (int j = 0; j < h; j++)
            for (int i = 0; i < w; i++) px[offset + j * stride + i] = got[j * w + i];
    }

    public int getPixel(int x, int y) { int[] p = new int[1]; getPixels(p, 0, 1, x, y, 1, 1); return p[0]; }

    JSObject canvas() { return canvas; }
    JSObject context() { return ctx; }
    int scale() { return scale; }
    int pixelWidth() { return width * scale; }
    int pixelHeight() { return height * scale; }

    @JSBody(params = {"c", "s"}, script = "c.save(); c.setTransform(1, 0, 0, 1, 0, 0); c.clearRect(0, 0, c.canvas.width, c.canvas.height);"
        + " c.fillStyle = s; c.fillRect(0, 0, c.canvas.width, c.canvas.height); c.restore();")
    private static native void jsErase(JSObject c, String s);

    /** A 1:1 picture up to the bitmap's scale, without smoothing. */
    @JSBody(params = {"c", "pic", "x", "y", "w", "h", "s"}, script = "c.save(); c.setTransform(1, 0, 0, 1, 0, 0); c.imageSmoothingEnabled = false;"
        + " c.clearRect(x * s, y * s, w * s, h * s); c.drawImage(pic, x * s, y * s, w * s, h * s); c.restore();")
    private static native void jsPut(JSObject c, JSObject pic, int x, int y, int w, int h, int s);

    /** ARGB ints as a w x h canvas. */
    @JSBody(params = {"px", "w", "h"}, script = "return (function(px, w, h) { var t = document.createElement('canvas'); t.width = w;"
        + " t.height = h; var tc = t.getContext('2d'), d = tc.createImageData(w, h), b = d.data;"
        + " for (var i = 0; i < px.length; i++) { var v = px[i]; b[4*i] = (v >> 16) & 255; b[4*i+1] = (v >> 8) & 255;"
        + " b[4*i+2] = v & 255; b[4*i+3] = (v >>> 24) & 255; } tc.putImageData(d, 0, 0); return t; })(px, w, h);")
    private static native JSObject picture(int[] px, int w, int h);

    @JSBody(params = {"cv", "x", "y", "w", "h", "s"}, script = "return (function(cv, x, y, w, h, s) { var t = document.createElement('canvas'); t.width = w;"
        + " t.height = h; var tc = t.getContext('2d'); tc.imageSmoothingEnabled = false;"
        + " tc.drawImage(cv, x * s, y * s, w * s, h * s, 0, 0, w, h);"
        + " var b = tc.getImageData(0, 0, w, h).data, r = new Int32Array(w * h); for (var i = 0; i < r.length;"
        + " i++) r[i] = (b[4*i+3] << 24) | (b[4*i] << 16) | (b[4*i+1] << 8) | b[4*i+2]; return r;"
        + " })(cv, x, y, w, h, s);")
    private static native int[] jsGet(JSObject cv, int x, int y, int w, int h, int s);
}
