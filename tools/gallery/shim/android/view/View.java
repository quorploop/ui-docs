package android.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.IBinder;
import de.quorploop.mp02.web.Loop;
import de.quorploop.mp02.web.WebWindow;
import java.util.ArrayList;

/**
 * android.view.View, as much as mp02-ui uses: measure and layout, drawing with translation, scale and alpha, focus,
 * keys, visibility, posted callbacks (one queue for all views, as on the UI thread) and the property animator.
 */
public class View implements Drawable.Callback {
    public static final int VISIBLE = 0, INVISIBLE = 4, GONE = 8;
    public static final int FOCUS_BACKWARD = 1, FOCUS_FORWARD = 2, FOCUS_LEFT = 17, FOCUS_UP = 33, FOCUS_RIGHT = 66, FOCUS_DOWN = 130;
    public static final int FOCUSABLES_ALL = 0, FOCUSABLES_TOUCH_MODE = 1;
    public static final int NO_ID = -1;
    public static final int LAYER_TYPE_NONE = 0, LAYER_TYPE_SOFTWARE = 1, LAYER_TYPE_HARDWARE = 2;
    public static final int IMPORTANT_FOR_ACCESSIBILITY_NO = 2;
    /** All views post into one queue, as they share the UI thread's handler. */
    static final Object QUEUE = new Object();
    private static final IBinder TOKEN = new IBinder() { };

    public interface OnKeyListener { boolean onKey(View v, int keyCode, KeyEvent event); }
    public interface OnLayoutChangeListener {
        void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob);
    }
    public interface OnFocusChangeListener { void onFocusChange(View v, boolean hasFocus); }
    public interface OnClickListener { void onClick(View v); }

    public static class MeasureSpec {
        public static final int UNSPECIFIED = 0, EXACTLY = 1 << 30, AT_MOST = 2 << 30;
        private static final int MODE_MASK = 3 << 30;
        public static int makeMeasureSpec(int size, int mode) { return (size & ~MODE_MASK) | (mode & MODE_MASK); }
        public static int getMode(int spec) { return spec & MODE_MASK; }
        public static int getSize(int spec) { return spec & ~MODE_MASK; }
    }

    private final Context context;
    ViewParent parent;
    WebWindow window;
    private ViewGroup.LayoutParams layoutParams;
    private int left, top, right, bottom, measuredWidth, measuredHeight;
    private int visibility = VISIBLE, id = NO_ID;
    private float translationX, translationY, scaleX = 1, scaleY = 1, pivotX, pivotY, alpha = 1;
    private boolean pivotSet, focusable, focusableInTouchMode, layoutRequested = true, enabled = true;
    private Drawable background;
    private Object tag;
    protected int mPaddingLeft, mPaddingTop, mPaddingRight, mPaddingBottom;
    private OnKeyListener onKey;
    private OnFocusChangeListener onFocus;
    private final ArrayList<OnLayoutChangeListener> layoutListeners = new ArrayList<>();
    private ViewOverlay overlay;
    private ViewPropertyAnimator animator;
    private int scrollX, scrollY;

    public View(Context c) { context = c; }

    public Context getContext() { return context; }
    public android.content.res.Resources getResources() { return context.getResources(); }

    // ---------------------------------------------------------------- tree

    public final ViewParent getParent() { return parent; }
    public View getRootView() { View v = this; while (v.parent instanceof View) v = (View) v.parent; return v; }
    public boolean isAttachedToWindow() { return window != null; }
    public IBinder getWindowToken() { return window != null ? TOKEN : null; }
    public ViewTreeObserver getViewTreeObserver() { return window != null ? window.observer : Loop.window().observer; }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Object getTag() { return tag; }
    public void setTag(Object t) { tag = t; }

    public <T extends View> T findViewById(int id) { return findViewTraversal(id); }
    @SuppressWarnings("unchecked") <T extends View> T findViewTraversal(int id) { return this.id == id ? (T) this : null; }
    public final <T extends View> T findViewWithTag(Object tag) { return findViewWithTagTraversal(tag); }
    @SuppressWarnings("unchecked") <T extends View> T findViewWithTagTraversal(Object t) { return t != null && t.equals(tag) ? (T) this : null; }

    /** Web stand-in only: called when the view enters (window set) or leaves (null) a window. */
    public void attachToWindow(WebWindow w) {
        if (window == w) return;
        if (w == null) {
            if (window != null && window.focused() == this) window.focusLost(this);
            onDetachedFromWindow();
            window = null;
        } else {
            window = w;
            onAttachedToWindow();
            onWindowVisibilityChanged(VISIBLE);
            requestLayout();
        }
    }

    protected void onAttachedToWindow() { }
    protected void onDetachedFromWindow() { }
    protected void onWindowVisibilityChanged(int visibility) { }
    public int getWindowVisibility() { return window != null ? VISIBLE : GONE; }

    public void bringToFront() { if (parent instanceof ViewGroup) ((ViewGroup) parent).bringChildToFront(this); }

    // ---------------------------------------------------------------- visibility

    public int getVisibility() { return visibility; }

    public void setVisibility(int v) {
        if (visibility == v) return;
        int old = visibility;
        visibility = v;
        if (v != VISIBLE && window != null) {
            View f = window.focused();
            for (View x = f; x != null; x = x.parent instanceof View ? (View) x.parent : null) if (x == this) { window.focusLost(f); break; }
        }
        dispatchVisibilityChanged(this, v);
        if (old == GONE || v == GONE) requestLayout();
        invalidate();
    }

    void dispatchVisibilityChanged(View changed, int v) { onVisibilityChanged(changed, v); }
    protected void onVisibilityChanged(View changed, int visibility) { }

    public boolean isShown() {
        View v = this;
        while (true) {
            if (v.visibility != VISIBLE) return false;
            if (!(v.parent instanceof View)) return v.window != null;
            v = (View) v.parent;
        }
    }

    // ---------------------------------------------------------------- measure and layout

    public final void measure(int ws, int hs) { onMeasure(ws, hs); }

    protected void onMeasure(int ws, int hs) {
        setMeasuredDimension(getDefaultSize(getSuggestedMinimumWidth(), ws), getDefaultSize(getSuggestedMinimumHeight(), hs));
    }

    protected int getSuggestedMinimumWidth() { return 0; }
    protected int getSuggestedMinimumHeight() { return 0; }

    public static int getDefaultSize(int size, int spec) {
        int mode = MeasureSpec.getMode(spec), s = MeasureSpec.getSize(spec);
        return mode == MeasureSpec.UNSPECIFIED ? size : s;
    }

    public static int resolveSize(int size, int spec) { return resolveSizeAndState(size, spec, 0); }

    public static int resolveSizeAndState(int size, int spec, int childState) {
        int mode = MeasureSpec.getMode(spec), s = MeasureSpec.getSize(spec);
        if (mode == MeasureSpec.EXACTLY) return s;
        if (mode == MeasureSpec.AT_MOST) return Math.min(size, s);
        return size;
    }

    protected final void setMeasuredDimension(int w, int h) { measuredWidth = w; measuredHeight = h; }
    public final int getMeasuredWidth() { return measuredWidth; }
    public final int getMeasuredHeight() { return measuredHeight; }

    public void layout(int l, int t, int r, int b) {
        int ol = left, ot = top, or = right, ob = bottom;
        boolean changed = l != ol || t != ot || r != or || b != ob;
        left = l; top = t; right = r; bottom = b;
        if (changed && (r - l != or - ol || b - t != ob - ot)) onSizeChanged(r - l, b - t, or - ol, ob - ot);
        onLayout(changed, l, t, r, b);
        layoutRequested = false;
        if (changed) for (OnLayoutChangeListener x : new ArrayList<>(layoutListeners)) x.onLayoutChange(this, l, t, r, b, ol, ot, or, ob);
    }

    protected void onLayout(boolean changed, int l, int t, int r, int b) { }
    protected void onSizeChanged(int w, int h, int ow, int oh) { }

    public void requestLayout() {
        layoutRequested = true;
        WebWindow w = window != null ? window : null;
        if (w != null) w.requestLayout();
    }
    public boolean isLayoutRequested() { return layoutRequested; }
    public void forceLayout() { layoutRequested = true; }

    public void addOnLayoutChangeListener(OnLayoutChangeListener l) { if (!layoutListeners.contains(l)) layoutListeners.add(l); }
    public void removeOnLayoutChangeListener(OnLayoutChangeListener l) { layoutListeners.remove(l); }

    public ViewGroup.LayoutParams getLayoutParams() { return layoutParams; }
    public void setLayoutParams(ViewGroup.LayoutParams lp) { layoutParams = lp; requestLayout(); }
    void setLayoutParamsQuiet(ViewGroup.LayoutParams lp) { layoutParams = lp; }

    public final int getWidth() { return right - left; }
    public final int getHeight() { return bottom - top; }
    public final int getLeft() { return left; }
    public final int getTop() { return top; }
    public final int getRight() { return right; }
    public final int getBottom() { return bottom; }
    public void getDrawingRect(Rect r) { r.set(scrollX, scrollY, scrollX + getWidth(), scrollY + getHeight()); }
    public void getLocationInWindow(int[] out) {
        int x = 0, y = 0;
        for (View v = this; v != null; v = v.parent instanceof View ? (View) v.parent : null) { x += v.left + (int) v.translationX; y += v.top + (int) v.translationY; }
        out[0] = x; out[1] = y;
    }
    public void getLocationOnScreen(int[] out) { getLocationInWindow(out); }

    public void setPadding(int l, int t, int r, int b) {
        mPaddingLeft = l; mPaddingTop = t; mPaddingRight = r; mPaddingBottom = b;
        requestLayout(); invalidate();
    }
    public void setPaddingRelative(int s, int t, int e, int b) { setPadding(s, t, e, b); }
    public int getPaddingLeft() { return mPaddingLeft; }
    public int getPaddingTop() { return mPaddingTop; }
    public int getPaddingRight() { return mPaddingRight; }
    public int getPaddingBottom() { return mPaddingBottom; }
    public int getPaddingStart() { return mPaddingLeft; }
    public int getPaddingEnd() { return mPaddingRight; }

    public final int getScrollX() { return scrollX; }
    public final int getScrollY() { return scrollY; }
    public void scrollTo(int x, int y) { if (x != scrollX || y != scrollY) { scrollX = x; scrollY = y; invalidate(); } }
    public void scrollBy(int x, int y) { scrollTo(scrollX + x, scrollY + y); }

    // ---------------------------------------------------------------- transform

    public float getTranslationX() { return translationX; }
    public void setTranslationX(float v) { if (v != translationX) { translationX = v; invalidateParent(); } }
    public float getTranslationY() { return translationY; }
    public void setTranslationY(float v) { if (v != translationY) { translationY = v; invalidateParent(); } }
    public float getScaleX() { return scaleX; }
    public void setScaleX(float v) { if (v != scaleX) { scaleX = v; invalidateParent(); } }
    public float getScaleY() { return scaleY; }
    public void setScaleY(float v) { if (v != scaleY) { scaleY = v; invalidateParent(); } }
    public float getPivotX() { return pivotSet ? pivotX : getWidth() / 2f; }
    public void setPivotX(float v) { pivotX = v; pivotSet = true; invalidateParent(); }
    public float getPivotY() { return pivotSet ? pivotY : getHeight() / 2f; }
    public void setPivotY(float v) { pivotY = v; pivotSet = true; invalidateParent(); }
    public float getAlpha() { return alpha; }
    public void setAlpha(float a) { if (a != alpha) { alpha = a; invalidateParent(); } }
    public float getX() { return left + translationX; }
    public float getY() { return top + translationY; }
    public void setX(float x) { setTranslationX(x - left); }
    public void setY(float y) { setTranslationY(y - top); }
    public void setLayerType(int type, Paint p) { }
    public void setElevation(float e) { }

    public ViewPropertyAnimator animate() { if (animator == null) animator = new ViewPropertyAnimator(this); return animator; }

    // ---------------------------------------------------------------- drawing

    public void setBackgroundColor(int c) {
        if (background instanceof ColorDrawable) ((ColorDrawable) background).setColor(c); else setBackground(new ColorDrawable(c));
        invalidate();
    }
    public void setBackground(Drawable d) { if (background != null) background.setCallback(null); background = d; if (d != null) d.setCallback(this); invalidate(); }
    @Deprecated public void setBackgroundDrawable(Drawable d) { setBackground(d); }
    public Drawable getBackground() { return background; }
    public void setBackgroundResource(int id) { setBackground(null); }
    public void setDefaultFocusHighlightEnabled(boolean e) { }
    public void setWillNotDraw(boolean w) { }
    public void setClipToOutline(boolean c) { }
    public void setKeepScreenOn(boolean k) { }
    public void setHapticFeedbackEnabled(boolean h) { }
    public void setSoundEffectsEnabled(boolean s) { }
    public void setImportantForAccessibility(int mode) { }
    public void setContentDescription(CharSequence d) { }
    public void setEnabled(boolean e) { enabled = e; invalidate(); }
    public boolean isEnabled() { return enabled; }
    public void setOnClickListener(OnClickListener l) { }
    public void setClickable(boolean c) { }
    public void setLongClickable(boolean c) { }

    public ViewOverlay getOverlay() { if (overlay == null) overlay = new ViewOverlay(this); return overlay; }

    @Override public void invalidateDrawable(Drawable who) { invalidate(); }

    public void invalidate() { if (window != null) window.invalidate(); else if (parent != null) Loop.frame(); }
    public void invalidate(int l, int t, int r, int b) { invalidate(); }
    public void invalidate(Rect r) { invalidate(); }
    private void invalidateParent() { invalidate(); }
    public void postInvalidate() { post(this::invalidate); }
    public void postInvalidateDelayed(long ms) { postDelayed(this::invalidate, ms); }
    public void postInvalidateOnAnimation() { postInvalidate(); }

    /** Draws the view at its place in the parent's coordinates. */
    public void draw(Canvas c) {
        if (visibility != VISIBLE || alpha <= 0) return;
        int w = getWidth(), h = getHeight();
        c.save();
        c.translate(left + translationX, top + translationY);
        if (scaleX != 1 || scaleY != 1) { float px = getPivotX(), py = getPivotY(); c.translate(px, py); c.scale(scaleX, scaleY); c.translate(-px, -py); }
        if (alpha < 1) c.multiplyAlpha(alpha);
        c.clipRect(0, 0, w, h);
        if (background != null) { background.setBounds(0, 0, w, h); background.draw(c); }
        if (scrollX != 0 || scrollY != 0) c.translate(-scrollX, -scrollY);
        onDraw(c);
        dispatchDraw(c);
        if (scrollX != 0 || scrollY != 0) c.translate(scrollX, scrollY);
        if (overlay != null) overlay.draw(c);
        c.restore();
    }

    protected void onDraw(Canvas c) { }
    protected void dispatchDraw(Canvas c) { }

    // ---------------------------------------------------------------- posting

    public boolean post(Runnable r) { Loop.post(QUEUE, r, 0); return true; }
    public boolean postDelayed(Runnable r, long ms) { Loop.post(QUEUE, r, ms); return true; }
    public void postOnAnimation(Runnable r) { post(r); }
    public boolean removeCallbacks(Runnable r) { Loop.remove(QUEUE, r); return true; }

    // ---------------------------------------------------------------- focus

    public void setFocusable(boolean f) { focusable = f; }
    public void setFocusable(int f) { focusable = f != 0; }
    public final boolean isFocusable() { return focusable; }
    public void setFocusableInTouchMode(boolean f) { focusableInTouchMode = f; if (f) focusable = true; }
    public final boolean isFocusableInTouchMode() { return focusableInTouchMode; }
    public boolean isFocused() { return window != null && window.focused() == this; }
    public boolean hasFocus() {
        if (window == null) return false;
        for (View f = window.focused(); f != null; f = f.parent instanceof View ? (View) f.parent : null) if (f == this) return true;
        return false;
    }
    public View findFocus() { return isFocused() ? this : null; }
    public final boolean requestFocus() { return requestFocus(FOCUS_DOWN, null); }
    public final boolean requestFocus(int direction) { return requestFocus(direction, null); }
    public boolean requestFocus(int direction, Rect previous) {
        if (!focusable || !isShown() || window == null) return false;
        window.setFocus(this);
        return true;
    }
    public void clearFocus() { if (isFocused()) window.focusLost(this); }
    public void setOnFocusChangeListener(OnFocusChangeListener l) { onFocus = l; }
    public void addFocusables(ArrayList<View> views, int direction, int mode) {
        if (focusable && visibility == VISIBLE && (mode != FOCUSABLES_TOUCH_MODE || focusableInTouchMode)) views.add(this);
    }

    /** Web stand-in only: the window moved the focus to or from this view. */
    public void focusChanged(boolean gained) {
        onFocusChanged(gained, FOCUS_DOWN, null);
        if (onFocus != null) onFocus.onFocusChange(this, gained);
        invalidate();
    }

    protected void onFocusChanged(boolean gained, int direction, Rect previous) { }

    // ---------------------------------------------------------------- keys

    public void setOnKeyListener(OnKeyListener l) { onKey = l; }

    public boolean dispatchKeyEvent(KeyEvent e) {
        if (onKey != null && enabled && onKey.onKey(this, e.getKeyCode(), e)) return true;
        return e.getAction() == KeyEvent.ACTION_DOWN ? onKeyDown(e.getKeyCode(), e) : onKeyUp(e.getKeyCode(), e);
    }

    public boolean onKeyDown(int code, KeyEvent e) { return false; }
    public boolean onKeyUp(int code, KeyEvent e) { return false; }
    public boolean onKeyLongPress(int code, KeyEvent e) { return false; }
    public boolean performClick() { return false; }
    public boolean performHapticFeedback(int c) { return false; }
}
