package android.widget;

import android.content.Context;
import android.view.View;

/** Outside an activity mp02-ui shows its messages as toasts; the web gallery has no such place, so they are dropped. */
public class Toast {
    public static final int LENGTH_SHORT = 0, LENGTH_LONG = 1;
    public Toast(Context c) { }
    public static Toast makeText(Context c, CharSequence text, int duration) { return new Toast(c); }
    public void setView(View v) { }
    public void setDuration(int d) { }
    public void setGravity(int g, int x, int y) { }
    public void show() { }
    public void cancel() { }
}
