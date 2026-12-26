package android.app;

import android.content.Context;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import de.quorploop.mp02.web.Loop;
import de.quorploop.mp02.web.WebWindow;
import java.util.ArrayList;
import org.teavm.jso.JSObject;

/** android.app.Activity in the page's window: created, started and resumed once; keys come from the page. */
public class Activity extends Context {
    private WebWindow window;
    private Window win;

    public Activity() { }

    /** Web stand-in only: opens the activity in the canvas. */
    public final void webStart(JSObject canvas) {
        window = new WebWindow(this, canvas);
        win = new Window(window.decor);
        Loop.setWindow(window);
        window.decor.attachToWindow(window);
        onCreate(null);
        for (Application.ActivityLifecycleCallbacks c : new ArrayList<>(Application.APP.callbacks)) c.onActivityCreated(this, null);
        onStart();
        for (Application.ActivityLifecycleCallbacks c : new ArrayList<>(Application.APP.callbacks)) c.onActivityStarted(this);
        onResume();
        for (Application.ActivityLifecycleCallbacks c : new ArrayList<>(Application.APP.callbacks)) c.onActivityResumed(this);
        window.requestLayout();
    }

    /** Web stand-in only: the window. */
    public final WebWindow webWindow() { return window; }

    protected void onCreate(Bundle b) { }
    protected void onStart() { }
    protected void onResume() { }
    protected void onPause() { }
    protected void onStop() { }
    protected void onDestroy() { }

    @Override public Context getApplicationContext() { return Application.APP; }
    public final Application getApplication() { return Application.APP; }
    public Window getWindow() { return win; }

    public void setContentView(View v) {
        window.content.removeAllViews();
        window.content.addView(v, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }
    public void setContentView(View v, ViewGroup.LayoutParams lp) { window.content.removeAllViews(); window.content.addView(v, lp); }
    public void addContentView(View v, ViewGroup.LayoutParams lp) { window.content.addView(v, lp); }
    @SuppressWarnings("unchecked") public <T extends View> T findViewById(int id) { return (T) window.decor.findViewById(id); }
    public View getCurrentFocus() { return window.focused(); }

    public boolean onKeyDown(int code, KeyEvent e) {
        if (code == KeyEvent.KEYCODE_BACK) { onBackPressed(); return true; }
        return false;
    }
    public boolean onKeyUp(int code, KeyEvent e) { return false; }
    public boolean dispatchKeyEvent(KeyEvent e) { return false; }
    /** The gallery's last page: Back leaves the app on the phone; here it stays. */
    public void onBackPressed() { }
    public void finish() { }
    public boolean isFinishing() { return false; }
    public boolean isDestroyed() { return false; }
    public void runOnUiThread(Runnable r) { Loop.post(this, r, 0); }
    public void overridePendingTransition(int in, int out) { }
    public void setTitle(CharSequence t) { }
    public void setRequestedOrientation(int o) { }
    public void setVolumeControlStream(int s) { }
}
