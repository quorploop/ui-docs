package android.widget;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;

public class FrameLayout extends ViewGroup {
    public static class LayoutParams extends ViewGroup.MarginLayoutParams {
        public static final int UNSPECIFIED_GRAVITY = -1;
        public int gravity = UNSPECIFIED_GRAVITY;
        public LayoutParams(int w, int h) { super(w, h); }
        public LayoutParams(int w, int h, int gravity) { super(w, h); this.gravity = gravity; }
        public LayoutParams(ViewGroup.LayoutParams source) {
            super(source);
            if (source instanceof LayoutParams) gravity = ((LayoutParams) source).gravity;
        }
    }

    public FrameLayout(Context c) { super(c); }

    @Override protected ViewGroup.LayoutParams generateDefaultLayoutParams() { return new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT); }
    @Override protected ViewGroup.LayoutParams generateLayoutParams(ViewGroup.LayoutParams p) { return new LayoutParams(p); }
    @Override protected boolean checkLayoutParams(ViewGroup.LayoutParams p) { return p instanceof LayoutParams; }

    @Override protected void onMeasure(int ws, int hs) {
        int mw = 0, mh = 0;
        for (int i = 0; i < getChildCount(); i++) {
            View c = getChildAt(i);
            if (c.getVisibility() == GONE) continue;
            measureChildWithMargins(c, ws, 0, hs, 0);
            LayoutParams lp = (LayoutParams) c.getLayoutParams();
            mw = Math.max(mw, c.getMeasuredWidth() + lp.leftMargin + lp.rightMargin);
            mh = Math.max(mh, c.getMeasuredHeight() + lp.topMargin + lp.bottomMargin);
        }
        setMeasuredDimension(resolveSize(mw + getPaddingLeft() + getPaddingRight(), ws), resolveSize(mh + getPaddingTop() + getPaddingBottom(), hs));
    }

    @Override protected void onLayout(boolean changed, int l, int t, int r, int b) {
        int pl = getPaddingLeft(), pt = getPaddingTop(), pr = r - l - getPaddingRight(), pb = b - t - getPaddingBottom();
        for (int i = 0; i < getChildCount(); i++) {
            View c = getChildAt(i);
            if (c.getVisibility() == GONE) continue;
            LayoutParams lp = (LayoutParams) c.getLayoutParams();
            int w = c.getMeasuredWidth(), h = c.getMeasuredHeight();
            int g = lp.gravity == LayoutParams.UNSPECIFIED_GRAVITY ? Gravity.TOP | Gravity.START : lp.gravity;
            int hg = g & Gravity.HORIZONTAL_GRAVITY_MASK, vg = g & Gravity.VERTICAL_GRAVITY_MASK;
            int x, y;
            if (hg == Gravity.CENTER_HORIZONTAL) x = pl + (pr - pl - w) / 2 + lp.leftMargin - lp.rightMargin;
            else if (hg == Gravity.RIGHT) x = pr - w - lp.rightMargin;
            else x = pl + lp.leftMargin;
            if (vg == Gravity.CENTER_VERTICAL) y = pt + (pb - pt - h) / 2 + lp.topMargin - lp.bottomMargin;
            else if (vg == Gravity.BOTTOM) y = pb - h - lp.bottomMargin;
            else y = pt + lp.topMargin;
            c.layout(x, y, x + w, y + h);
        }
    }
}
