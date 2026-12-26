package de.quorploop.mp02.web;

import android.app.Activity;
import android.graphics.Canvas;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import java.util.ArrayList;
import org.teavm.jso.JSObject;

/**
 * The phone's window in the page: a canvas of 320 x 240 points (drawn at the page's scale), the decor view with the
 * content frame, the key focus, and the traversal that lays out and draws when something changed.
 */
public final class WebWindow {
    public static final int WIDTH = 320, HEIGHT = 240;

    private final JSObject canvas, ctx;
    private final int scale;
    public final FrameLayout decor;
    public final FrameLayout content;
    public final ViewTreeObserver observer = new ViewTreeObserver();
    private View focus;
    private Activity activity;
    private boolean layoutRequested = true, drawRequested = true;
    private final ArrayList<Integer> held = new ArrayList<>();
    private final ArrayList<Long> heldSince = new ArrayList<>();
    private final ArrayList<Integer> heldRepeats = new ArrayList<>();

    public WebWindow(Activity a, JSObject canvas) {
        this.canvas = canvas;
        this.scale = Math.max(1, JS.screenScale());
        JS.resize(canvas, WIDTH * scale, HEIGHT * scale);
        this.ctx = JS.context(canvas);
        activity = a;
        decor = new FrameLayout(a);
        decor.attachToWindow(this);
        content = new FrameLayout(a);
        content.setId(android.R.id.content);
        decor.addView(content, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    public void requestLayout() { layoutRequested = true; drawRequested = true; Loop.frame(); }
    public void invalidate() { drawRequested = true; Loop.frame(); }

    /** Lays out (if asked) and draws (if asked). */
    public void traverse() {
        if (layoutRequested) {
            layoutRequested = false;
            decor.measure(View.MeasureSpec.makeMeasureSpec(WIDTH, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(HEIGHT, View.MeasureSpec.EXACTLY));
            decor.layout(0, 0, WIDTH, HEIGHT);
            observer.dispatchGlobalLayout();
            if (focus == null) focusFirst();
        }
        if (drawRequested) {
            drawRequested = false;
            Canvas c = new Canvas(ctx, WIDTH, HEIGHT, scale);
            c.drawColor(0xff000000);
            decor.draw(c);
            c.finish();
        }
    }

    // ---------------------------------------------------------------- focus

    public View focused() { return focus; }

    public void setFocus(View v) {
        if (focus == v) return;
        View old = focus;
        focus = v;
        if (old != null) old.focusChanged(false);
        if (v != null) v.focusChanged(true);
        invalidate();
    }

    /** The focused view went away or was hidden: the focus goes to the first view that takes it, as on Android. */
    public void focusLost(View v) {
        if (focus != v) return;
        setFocus(null);
        Loop.post(this, () -> { if (focus == null) focusFirst(); }, 0);
    }

    private void focusFirst() {
        ArrayList<View> l = new ArrayList<>();
        decor.addFocusables(l, View.FOCUS_DOWN, View.FOCUSABLES_ALL);
        for (View v : l) if (v.isShown()) { v.requestFocus(); return; }
    }

    // ---------------------------------------------------------------- keys

    /** A key from the page, by its name (see keys.js): down, or up. */
    public void key(int code, int unicode, boolean down) {
        long now = Loop.uptime();
        int i = held.indexOf(code);
        long since; int repeat;
        if (down) {
            if (i < 0) { held.add(code); heldSince.add(now); heldRepeats.add(0); since = now; repeat = 0; }
            else { since = heldSince.get(i); repeat = heldRepeats.get(i) + 1; heldRepeats.set(i, repeat); }
        } else {
            if (i < 0) return;
            since = heldSince.get(i); repeat = 0;
            held.remove(i); heldSince.remove(i); heldRepeats.remove(i);
        }
        KeyEvent e = new KeyEvent(since, now, down ? KeyEvent.ACTION_DOWN : KeyEvent.ACTION_UP, code, repeat, unicode);
        Loop.run(() -> dispatch(e));
    }

    private void dispatch(KeyEvent e) {
        if (decor.dispatchKeyEvent(e)) return;
        if (activity == null) return;
        if (e.getAction() == KeyEvent.ACTION_DOWN) activity.onKeyDown(e.getKeyCode(), e);
        else activity.onKeyUp(e.getKeyCode(), e);
    }
}
