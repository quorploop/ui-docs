package android.graphics.drawable;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Rect;

public abstract class Drawable {
    private final Rect bounds = new Rect();
    private Callback callback;

    public interface Callback { void invalidateDrawable(Drawable who); }

    public Drawable() { }
    public abstract void draw(Canvas c);
    public abstract void setAlpha(int alpha);
    public abstract void setColorFilter(ColorFilter cf);
    public abstract int getOpacity();

    public void setBounds(int l, int t, int r, int b) { bounds.set(l, t, r, b); }
    public void setBounds(Rect r) { bounds.set(r); }
    public final Rect getBounds() { return bounds; }
    public int getIntrinsicWidth() { return -1; }
    public int getIntrinsicHeight() { return -1; }
    public boolean getPadding(Rect padding) { padding.set(0, 0, 0, 0); return false; }
    public final void setCallback(Callback cb) { callback = cb; }
    public void invalidateSelf() { if (callback != null) callback.invalidateDrawable(this); }
}
