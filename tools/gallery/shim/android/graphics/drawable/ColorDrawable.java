package android.graphics.drawable;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;

public class ColorDrawable extends Drawable {
    private final Paint p = new Paint();
    public ColorDrawable() { this(0); }
    public ColorDrawable(int color) { p.setColor(color); }
    public int getColor() { return p.getColor(); }
    public void setColor(int c) { p.setColor(c); invalidateSelf(); }
    @Override public void draw(Canvas c) { if ((p.getColor() >>> 24) != 0) c.drawRect(getBounds(), p); }
    @Override public void setAlpha(int a) { p.setAlpha(a); }
    @Override public void setColorFilter(ColorFilter cf) { }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
