package android.graphics;

import android.content.res.AssetManager;
import de.quorploop.mp02.web.JS;

/**
 * android.graphics.Typeface: every face is the gallery's font (Noto Sans Display, loaded by the page as "mp02"), as
 * the phone draws. The vertical metrics come from the font file (hhea and head), as Android reads them.
 */
public class Typeface {
    public static final int NORMAL = 0, BOLD = 1, ITALIC = 2, BOLD_ITALIC = 3;
    private static final String FAMILY = "mp02";
    private static float ascent = -1.069f, descent = 0.293f, leading, top = -1.1f, bottom = 0.3f;
    static { readMetrics(); }

    public static final Typeface DEFAULT = new Typeface(false), DEFAULT_BOLD = new Typeface(true),
        SANS_SERIF = DEFAULT, SERIF = DEFAULT, MONOSPACE = DEFAULT;

    private final boolean bold;
    private Typeface(boolean bold) { this.bold = bold; }

    public static Typeface createFromAsset(AssetManager m, String path) { return DEFAULT; }
    public static Typeface create(Typeface family, int style) { return (style & BOLD) != 0 ? DEFAULT_BOLD : DEFAULT; }
    public static Typeface create(String family, int style) { return create(DEFAULT, style); }
    public static Typeface defaultFromStyle(int style) { return create(DEFAULT, style); }

    public int getStyle() { return bold ? BOLD : NORMAL; }
    public boolean isBold() { return bold; }
    String family() { return FAMILY; }
    float ascent() { return ascent; }
    float descent() { return descent; }
    float leading() { return leading; }
    float top() { return top; }
    float bottom() { return bottom; }

    /** Reads unitsPerEm and the bounding box (head) and ascender, descender, line gap (hhea) of the font. */
    private static void readMetrics() {
        org.teavm.jso.typedarrays.Int8Array a = JS.asset("noto_sans_display.ttf");
        if (a == null) return;
        int n = a.getLength();
        byte[] b = new byte[Math.min(n, 4096)];
        for (int i = 0; i < b.length; i++) b[i] = a.get(i);
        int tables = u16(b, 4), head = -1, hhea = -1;
        for (int i = 0; i < tables; i++) {
            int r = 12 + 16 * i;
            String tag = new String(new char[]{(char) b[r], (char) b[r + 1], (char) b[r + 2], (char) b[r + 3]});
            int off = (int) u32(b, r + 8);
            if (tag.equals("head")) head = off; else if (tag.equals("hhea")) hhea = off;
        }
        if (head < 0 || hhea < 0 || head + 54 > n || hhea + 36 > n) return;
        byte[] h = new byte[54], v = new byte[36];
        for (int i = 0; i < 54; i++) h[i] = a.get(head + i);
        for (int i = 0; i < 36; i++) v[i] = a.get(hhea + i);
        float em = u16(h, 18);
        top = -s16(h, 42) / em; bottom = -s16(h, 38) / em;
        ascent = -s16(v, 4) / em; descent = -s16(v, 6) / em; leading = s16(v, 8) / em;
    }

    private static int u16(byte[] b, int o) { return ((b[o] & 0xff) << 8) | (b[o + 1] & 0xff); }
    private static int s16(byte[] b, int o) { return (short) u16(b, o); }
    private static long u32(byte[] b, int o) { return ((long) u16(b, o) << 16) | u16(b, o + 2); }
}
