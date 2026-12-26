package android.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Rect;
import de.quorploop.mp02.web.WebWindow;
import java.util.ArrayList;

public abstract class ViewGroup extends View implements ViewParent {
    public static final int FOCUS_BEFORE_DESCENDANTS = 0x20000, FOCUS_AFTER_DESCENDANTS = 0x40000, FOCUS_BLOCK_DESCENDANTS = 0x60000;

    public static class LayoutParams {
        public static final int MATCH_PARENT = -1, FILL_PARENT = -1, WRAP_CONTENT = -2;
        public int width, height;
        public LayoutParams(int width, int height) { this.width = width; this.height = height; }
        public LayoutParams(LayoutParams source) { this(source.width, source.height); }
    }

    public static class MarginLayoutParams extends LayoutParams {
        public int leftMargin, topMargin, rightMargin, bottomMargin;
        public MarginLayoutParams(int width, int height) { super(width, height); }
        public MarginLayoutParams(LayoutParams source) {
            super(source);
            if (source instanceof MarginLayoutParams) {
                MarginLayoutParams m = (MarginLayoutParams) source;
                leftMargin = m.leftMargin; topMargin = m.topMargin; rightMargin = m.rightMargin; bottomMargin = m.bottomMargin;
            }
        }
        public void setMargins(int l, int t, int r, int b) { leftMargin = l; topMargin = t; rightMargin = r; bottomMargin = b; }
    }

    private final ArrayList<View> children = new ArrayList<>();
    private int descendantFocusability = FOCUS_BEFORE_DESCENDANTS;

    public ViewGroup(Context c) { super(c); }

    public int getChildCount() { return children.size(); }
    public View getChildAt(int i) { return i >= 0 && i < children.size() ? children.get(i) : null; }
    public int indexOfChild(View v) { return children.indexOf(v); }

    public void addView(View v) { addView(v, -1); }
    public void addView(View v, int index) {
        LayoutParams lp = v.getLayoutParams();
        addView(v, index, lp != null ? lp : generateDefaultLayoutParams());
    }
    public void addView(View v, int w, int h) { addView(v, -1, new LayoutParams(w, h)); }
    public void addView(View v, LayoutParams lp) { addView(v, -1, lp); }
    public void addView(View v, int index, LayoutParams lp) {
        if (v.parent != null) throw new IllegalStateException("The specified child already has a parent.");
        if (!checkLayoutParams(lp)) lp = generateLayoutParams(lp);
        v.setLayoutParamsQuiet(lp);
        v.parent = this;
        if (index < 0 || index > children.size()) children.add(v); else children.add(index, v);
        if (window != null) v.attachToWindow(window);
        requestLayout();
        invalidate();
    }

    public void removeView(View v) {
        if (!children.remove(v)) return;
        v.attachToWindow(null);
        v.parent = null;
        requestLayout();
        invalidate();
    }
    public void removeViewAt(int i) { removeView(getChildAt(i)); }
    public void removeAllViews() { while (!children.isEmpty()) removeView(children.get(children.size() - 1)); }

    public void bringChildToFront(View v) {
        if (children.remove(v)) { children.add(v); requestLayout(); invalidate(); }
    }

    protected LayoutParams generateDefaultLayoutParams() { return new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT); }
    protected LayoutParams generateLayoutParams(LayoutParams p) { return p; }
    protected boolean checkLayoutParams(LayoutParams p) { return p != null; }

    @Override public void attachToWindow(WebWindow w) {
        if (w == null) for (View c : new ArrayList<>(children)) c.attachToWindow(null);
        super.attachToWindow(w);
        if (w != null) for (View c : new ArrayList<>(children)) c.attachToWindow(w);
    }

    @Override void dispatchVisibilityChanged(View changed, int v) {
        super.dispatchVisibilityChanged(changed, v);
        for (View c : new ArrayList<>(children)) c.dispatchVisibilityChanged(changed, v);
    }

    @Override <T extends View> T findViewTraversal(int id) {
        T t = super.findViewTraversal(id);
        if (t != null) return t;
        for (View c : children) { t = c.findViewTraversal(id); if (t != null) return t; }
        return null;
    }

    @Override <T extends View> T findViewWithTagTraversal(Object tag) {
        T t = super.findViewWithTagTraversal(tag);
        if (t != null) return t;
        for (View c : children) { t = c.findViewWithTagTraversal(tag); if (t != null) return t; }
        return null;
    }

    // ---------------------------------------------------------------- focus

    public void setDescendantFocusability(int f) { descendantFocusability = f; }
    public int getDescendantFocusability() { return descendantFocusability; }

    @Override public boolean requestFocus(int direction, Rect previous) {
        if (descendantFocusability == FOCUS_BLOCK_DESCENDANTS) return super.requestFocus(direction, previous);
        if (descendantFocusability == FOCUS_BEFORE_DESCENDANTS && super.requestFocus(direction, previous)) return true;
        for (View c : children) if (c.getVisibility() == VISIBLE && c.requestFocus(direction, previous)) return true;
        return descendantFocusability == FOCUS_AFTER_DESCENDANTS && super.requestFocus(direction, previous);
    }

    @Override public View findFocus() {
        if (isFocused()) return this;
        for (View c : children) { View f = c.findFocus(); if (f != null) return f; }
        return null;
    }

    @Override public void addFocusables(ArrayList<View> views, int direction, int mode) {
        if (getVisibility() != VISIBLE) return;
        if (descendantFocusability != FOCUS_AFTER_DESCENDANTS) super.addFocusables(views, direction, mode);
        if (descendantFocusability != FOCUS_BLOCK_DESCENDANTS) for (View c : children) c.addFocusables(views, direction, mode);
        if (descendantFocusability == FOCUS_AFTER_DESCENDANTS) super.addFocusables(views, direction, mode);
    }

    @Override public boolean dispatchKeyEvent(KeyEvent e) {
        if (isFocused()) return super.dispatchKeyEvent(e);
        for (View c : new ArrayList<>(children)) if (c.hasFocus()) return c.dispatchKeyEvent(e);
        return false;
    }

    // ---------------------------------------------------------------- measure, layout, draw

    public static int getChildMeasureSpec(int spec, int padding, int childDimension) {
        int mode = MeasureSpec.getMode(spec), size = Math.max(0, MeasureSpec.getSize(spec) - padding);
        int rs = 0, rm = 0;
        if (childDimension >= 0) { rs = childDimension; rm = MeasureSpec.EXACTLY; }
        else if (childDimension == LayoutParams.MATCH_PARENT) {
            rs = size; rm = mode == MeasureSpec.UNSPECIFIED ? MeasureSpec.UNSPECIFIED : mode;
            if (mode == MeasureSpec.UNSPECIFIED) rs = 0;
        } else if (childDimension == LayoutParams.WRAP_CONTENT) {
            rs = size; rm = mode == MeasureSpec.UNSPECIFIED ? MeasureSpec.UNSPECIFIED : MeasureSpec.AT_MOST;
            if (mode == MeasureSpec.UNSPECIFIED) rs = 0;
        }
        return MeasureSpec.makeMeasureSpec(rs, rm);
    }

    protected void measureChild(View child, int ws, int hs) {
        LayoutParams lp = child.getLayoutParams();
        child.measure(getChildMeasureSpec(ws, getPaddingLeft() + getPaddingRight(), lp.width),
            getChildMeasureSpec(hs, getPaddingTop() + getPaddingBottom(), lp.height));
    }

    protected void measureChildWithMargins(View child, int ws, int widthUsed, int hs, int heightUsed) {
        LayoutParams lp = child.getLayoutParams();
        int mh = 0, mv = 0;
        if (lp instanceof MarginLayoutParams) {
            MarginLayoutParams m = (MarginLayoutParams) lp;
            mh = m.leftMargin + m.rightMargin; mv = m.topMargin + m.bottomMargin;
        }
        child.measure(getChildMeasureSpec(ws, getPaddingLeft() + getPaddingRight() + mh + widthUsed, lp.width),
            getChildMeasureSpec(hs, getPaddingTop() + getPaddingBottom() + mv + heightUsed, lp.height));
    }

    @Override protected abstract void onLayout(boolean changed, int l, int t, int r, int b);

    @Override protected void dispatchDraw(Canvas c) {
        for (View v : new ArrayList<>(children)) v.draw(c);
    }

    public void setClipChildren(boolean c) { }
    public void setClipToPadding(boolean c) { }
}
