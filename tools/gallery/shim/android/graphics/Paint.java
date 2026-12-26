package android.graphics;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;

/** android.graphics.Paint. Text is measured in the browser with the gallery's font, metrics from the font file. */
public class Paint {
    public static final int ANTI_ALIAS_FLAG = 1, FILTER_BITMAP_FLAG = 2, DITHER_FLAG = 4, UNDERLINE_TEXT_FLAG = 8,
        STRIKE_THRU_TEXT_FLAG = 16, FAKE_BOLD_TEXT_FLAG = 32, LINEAR_TEXT_FLAG = 64, SUBPIXEL_TEXT_FLAG = 128;

    public enum Style { FILL, STROKE, FILL_AND_STROKE }
    public enum Cap { BUTT, ROUND, SQUARE }
    public enum Join { MITER, ROUND, BEVEL }
    public enum Align { LEFT, CENTER, RIGHT }

    public static class FontMetrics { public float top, ascent, descent, bottom, leading; }
    public static class FontMetricsInt { public int top, ascent, descent, bottom, leading; }

    private int flags, color = 0xff000000;
    private Style style = Style.FILL;
    private Cap cap = Cap.BUTT;
    private Join join = Join.MITER;
    private Align align = Align.LEFT;
    private float strokeWidth, miter = 4, textSize = 12, letterSpacing;
    private Typeface typeface;
    private Shader shader;
    private PathEffect pathEffect;
    private String css;

    public Paint() { this(0); }
    public Paint(int flags) { this.flags = flags; }
    public Paint(Paint p) { set(p); }

    public void set(Paint p) {
        flags = p.flags; color = p.color; style = p.style; cap = p.cap; join = p.join; align = p.align;
        strokeWidth = p.strokeWidth; miter = p.miter; textSize = p.textSize; letterSpacing = p.letterSpacing;
        typeface = p.typeface; shader = p.shader; pathEffect = p.pathEffect; css = p.css;
    }

    public void reset() { set(new Paint()); }

    public int getFlags() { return flags; }
    public void setFlags(int f) { flags = f; }
    public void setAntiAlias(boolean a) { flags = a ? flags | ANTI_ALIAS_FLAG : flags & ~ANTI_ALIAS_FLAG; }
    public boolean isAntiAlias() { return (flags & ANTI_ALIAS_FLAG) != 0; }
    public void setFilterBitmap(boolean f) { flags = f ? flags | FILTER_BITMAP_FLAG : flags & ~FILTER_BITMAP_FLAG; }
    public boolean isFilterBitmap() { return (flags & FILTER_BITMAP_FLAG) != 0; }
    public void setDither(boolean d) { }
    public void setSubpixelText(boolean s) { }
    public void setFakeBoldText(boolean b) { flags = b ? flags | FAKE_BOLD_TEXT_FLAG : flags & ~FAKE_BOLD_TEXT_FLAG; }
    public boolean isFakeBoldText() { return (flags & FAKE_BOLD_TEXT_FLAG) != 0; }

    public int getColor() { return color; }
    public void setColor(int c) { if (c != color) { color = c; css = null; } }
    public int getAlpha() { return color >>> 24; }
    public void setAlpha(int a) { setColor((color & 0xffffff) | ((a & 0xff) << 24)); }
    public void setARGB(int a, int r, int g, int b) { setColor(Color.argb(a, r, g, b)); }

    public Style getStyle() { return style; }
    public void setStyle(Style s) { style = s; }
    public float getStrokeWidth() { return strokeWidth; }
    public void setStrokeWidth(float w) { strokeWidth = w; }
    public float getStrokeMiter() { return miter; }
    public void setStrokeMiter(float m) { miter = m; }
    public Cap getStrokeCap() { return cap; }
    public void setStrokeCap(Cap c) { cap = c; }
    public Join getStrokeJoin() { return join; }
    public void setStrokeJoin(Join j) { join = j; }
    public Shader getShader() { return shader; }
    public Shader setShader(Shader s) { shader = s; return s; }
    public PathEffect getPathEffect() { return pathEffect; }
    public PathEffect setPathEffect(PathEffect e) { pathEffect = e; return e; }
    public ColorFilter setColorFilter(ColorFilter f) { return f; }
    public Xfermode setXfermode(Xfermode x) { return x; }

    public Align getTextAlign() { return align; }
    public void setTextAlign(Align a) { align = a; }
    public float getTextSize() { return textSize; }
    public void setTextSize(float s) { textSize = s; }
    public Typeface getTypeface() { return typeface; }
    public Typeface setTypeface(Typeface t) { typeface = t; return t; }
    public float getLetterSpacing() { return letterSpacing; }
    public void setLetterSpacing(float s) { letterSpacing = s; }

    // ---------------------------------------------------------------- colour as CSS

    String cssColor() { if (css == null) css = css(color); return css; }

    static String css(int c) {
        int a = c >>> 24, r = (c >> 16) & 0xff, g = (c >> 8) & 0xff, b = c & 0xff;
        if (a == 255) return "rgb(" + r + "," + g + "," + b + ")";
        return "rgba(" + r + "," + g + "," + b + "," + (Math.round(a / 255.0 * 1000) / 1000.0) + ")";
    }

    // ---------------------------------------------------------------- text

    private static JSObject measure;
    private String font() {
        Typeface t = typeface != null ? typeface : Typeface.DEFAULT;
        return (t.isBold() ? "bold " : "") + textSize + "px " + t.family();
    }

    void applyFont(JSObject ctx) { jsFont(ctx, font(), letterSpacing * textSize); }

    private static JSObject measurer() {
        if (measure == null) measure = jsContext();
        return measure;
    }

    public float measureText(String s) {
        if (s == null || s.isEmpty()) return 0;
        JSObject m = measurer();
        jsFont(m, font(), letterSpacing * textSize);
        return (float) jsWidth(m, s);
    }
    public float measureText(String s, int start, int end) { return measureText(s.substring(start, end)); }
    public float measureText(CharSequence s, int start, int end) { return measureText(s.subSequence(start, end).toString()); }
    public float measureText(char[] s, int index, int count) { return measureText(new String(s, index, count)); }

    public int getTextWidths(String s, float[] widths) {
        for (int i = 0; i < s.length(); i++) widths[i] = measureText(s.substring(i, i + 1));
        return s.length();
    }

    /** As Android: how many characters of s (from the start, or from the end) fit into maxWidth. */
    public int breakText(String s, boolean forwards, float maxWidth, float[] measured) {
        int n = s.length(), lo = 0, hi = n;
        while (lo < hi) {   // the largest count whose width fits
            int mid = (lo + hi + 1) / 2;
            float w = measureText(forwards ? s.substring(0, mid) : s.substring(n - mid));
            if (w <= maxWidth) lo = mid; else hi = mid - 1;
        }
        if (measured != null && measured.length > 0) measured[0] = lo == 0 ? 0 : measureText(forwards ? s.substring(0, lo) : s.substring(n - lo));
        return lo;
    }
    public int breakText(CharSequence s, int start, int end, boolean forwards, float maxWidth, float[] measured) {
        return breakText(s.subSequence(start, end).toString(), forwards, maxWidth, measured);
    }
    public int breakText(char[] s, int index, int count, float maxWidth, float[] measured) {
        return breakText(new String(s, index, count), true, maxWidth, measured);
    }

    private Typeface face() { return typeface != null ? typeface : Typeface.DEFAULT; }
    public float ascent() { return face().ascent() * textSize; }
    public float descent() { return face().descent() * textSize; }
    public float getFontSpacing() { return getFontMetrics(null); }

    public FontMetrics getFontMetrics() { FontMetrics m = new FontMetrics(); getFontMetrics(m); return m; }
    public float getFontMetrics(FontMetrics m) {
        Typeface t = face();
        if (m != null) {
            m.top = t.top() * textSize; m.ascent = t.ascent() * textSize; m.descent = t.descent() * textSize;
            m.bottom = t.bottom() * textSize; m.leading = t.leading() * textSize;
        }
        return (t.descent() - t.ascent() + t.leading()) * textSize;
    }
    public FontMetricsInt getFontMetricsInt() { FontMetricsInt m = new FontMetricsInt(); getFontMetricsInt(m); return m; }
    public int getFontMetricsInt(FontMetricsInt m) {
        FontMetrics f = getFontMetrics();
        if (m != null) {
            m.top = (int) Math.floor(f.top); m.ascent = Math.round(f.ascent); m.descent = Math.round(f.descent);
            m.bottom = (int) Math.ceil(f.bottom); m.leading = Math.round(f.leading);
        }
        return Math.round(f.descent) - Math.round(f.ascent) + Math.round(f.leading);
    }

    public void getTextBounds(String s, int start, int end, Rect bounds) {
        String t = s.substring(start, end);
        JSObject m = measurer();
        jsFont(m, font(), letterSpacing * textSize);
        double[] b = {jsLeft(m, t), jsRight(m, t), jsAscent(m, t), jsDescent(m, t)};
        bounds.set((int) Math.floor(-b[0]), (int) Math.floor(-b[2]), (int) Math.ceil(b[1]), (int) Math.ceil(b[3]));
    }
    public void getTextBounds(char[] s, int index, int count, Rect bounds) { getTextBounds(new String(s), index, index + count, bounds); }

    @JSBody(script = "return document.createElement('canvas').getContext('2d');")
    private static native JSObject jsContext();
    @JSBody(params = {"c", "f", "ls"}, script = "if (c.font !== f) c.font = f; if (c.letterSpacing !== undefined) c.letterSpacing = ls + 'px';")
    private static native void jsFont(JSObject c, String f, float ls);
    @JSBody(params = {"c", "s"}, script = "return c.measureText(s).width;") private static native double jsWidth(JSObject c, String s);
    @JSBody(params = {"c", "s"}, script = "return c.measureText(s).actualBoundingBoxLeft;") private static native double jsLeft(JSObject c, String s);
    @JSBody(params = {"c", "s"}, script = "return c.measureText(s).actualBoundingBoxRight;") private static native double jsRight(JSObject c, String s);
    @JSBody(params = {"c", "s"}, script = "return c.measureText(s).actualBoundingBoxAscent;") private static native double jsAscent(JSObject c, String s);
    @JSBody(params = {"c", "s"}, script = "return c.measureText(s).actualBoundingBoxDescent;") private static native double jsDescent(JSObject c, String s);
}
