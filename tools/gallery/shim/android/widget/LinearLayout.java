package android.widget;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;

/** android.widget.LinearLayout without weights. */
public class LinearLayout extends ViewGroup {
    public static final int HORIZONTAL = 0, VERTICAL = 1;

    public static class LayoutParams extends ViewGroup.MarginLayoutParams {
        public float weight;
        public int gravity = -1;
        public LayoutParams(int w, int h) { super(w, h); }
        public LayoutParams(int w, int h, float weight) { super(w, h); this.weight = weight; }
        public LayoutParams(ViewGroup.LayoutParams source) { super(source); }
    }

    private int orientation = HORIZONTAL, gravity = Gravity.START | Gravity.TOP, total;

    public LinearLayout(Context c) { super(c); }

    public void setOrientation(int o) { orientation = o; requestLayout(); }
    public int getOrientation() { return orientation; }
    public void setGravity(int g) {
        if ((g & Gravity.HORIZONTAL_GRAVITY_MASK) == 0) g |= Gravity.START;
        if ((g & Gravity.VERTICAL_GRAVITY_MASK) == 0) g |= Gravity.TOP;
        gravity = g; requestLayout();
    }

    @Override protected ViewGroup.LayoutParams generateDefaultLayoutParams() {
        return orientation == VERTICAL ? new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
            : new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
    }
    @Override protected ViewGroup.LayoutParams generateLayoutParams(ViewGroup.LayoutParams p) { return new LayoutParams(p); }
    @Override protected boolean checkLayoutParams(ViewGroup.LayoutParams p) { return p instanceof LayoutParams; }

    @Override protected void onMeasure(int ws, int hs) {
        boolean v = orientation == VERTICAL;
        int used = 0, cross = 0;
        for (int i = 0; i < getChildCount(); i++) {
            View c = getChildAt(i);
            if (c.getVisibility() == GONE) continue;
            LayoutParams lp = (LayoutParams) c.getLayoutParams();
            if (v) {
                measureChildWithMargins(c, ws, 0, hs, used);
                used += c.getMeasuredHeight() + lp.topMargin + lp.bottomMargin;
                cross = Math.max(cross, c.getMeasuredWidth() + lp.leftMargin + lp.rightMargin);
            } else {
                measureChildWithMargins(c, ws, used, hs, 0);
                used += c.getMeasuredWidth() + lp.leftMargin + lp.rightMargin;
                cross = Math.max(cross, c.getMeasuredHeight() + lp.topMargin + lp.bottomMargin);
            }
        }
        total = used;
        int ph = getPaddingLeft() + getPaddingRight(), pv = getPaddingTop() + getPaddingBottom();
        if (v) setMeasuredDimension(resolveSize(cross + ph, ws), resolveSize(used + pv, hs));
        else setMeasuredDimension(resolveSize(used + ph, ws), resolveSize(cross + pv, hs));
    }

    @Override protected void onLayout(boolean changed, int l, int t, int r, int b) {
        boolean v = orientation == VERTICAL;
        int w = r - l, h = b - t, pl = getPaddingLeft(), pt = getPaddingTop(), pr = getPaddingRight(), pb = getPaddingBottom();
        int vg = gravity & Gravity.VERTICAL_GRAVITY_MASK, hg = gravity & Gravity.HORIZONTAL_GRAVITY_MASK;
        int at;
        if (v) at = vg == Gravity.BOTTOM ? h - pb - total : vg == Gravity.CENTER_VERTICAL ? pt + (h - pt - pb - total) / 2 : pt;
        else at = hg == Gravity.RIGHT ? w - pr - total : hg == Gravity.CENTER_HORIZONTAL ? pl + (w - pl - pr - total) / 2 : pl;
        for (int i = 0; i < getChildCount(); i++) {
            View c = getChildAt(i);
            if (c.getVisibility() == GONE) continue;
            LayoutParams lp = (LayoutParams) c.getLayoutParams();
            int cw = c.getMeasuredWidth(), ch = c.getMeasuredHeight();
            int g = lp.gravity >= 0 ? lp.gravity : gravity;
            if (v) {
                int cg = g & Gravity.HORIZONTAL_GRAVITY_MASK, x;
                if (cg == Gravity.CENTER_HORIZONTAL) x = pl + (w - pl - pr - cw) / 2 + lp.leftMargin - lp.rightMargin;
                else if (cg == Gravity.RIGHT) x = w - pr - cw - lp.rightMargin;
                else x = pl + lp.leftMargin;
                at += lp.topMargin;
                c.layout(x, at, x + cw, at + ch);
                at += ch + lp.bottomMargin;
            } else {
                int cg = g & Gravity.VERTICAL_GRAVITY_MASK, y;
                if (cg == Gravity.CENTER_VERTICAL) y = pt + (h - pt - pb - ch) / 2 + lp.topMargin - lp.bottomMargin;
                else if (cg == Gravity.BOTTOM) y = h - pb - ch - lp.bottomMargin;
                else y = pt + lp.topMargin;
                at += lp.leftMargin;
                c.layout(at, y, at + cw, y + ch);
                at += cw + lp.rightMargin;
            }
        }
    }
}
