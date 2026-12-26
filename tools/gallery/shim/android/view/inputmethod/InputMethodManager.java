package android.view.inputmethod;

import android.os.IBinder;
import android.view.View;

/** No on-screen keyboard in the browser: the page's keyboard types. */
public final class InputMethodManager {
    public static final int SHOW_IMPLICIT = 1, SHOW_FORCED = 2, HIDE_IMPLICIT_ONLY = 1, HIDE_NOT_ALWAYS = 2;
    public boolean showSoftInput(View v, int flags) { return true; }
    public boolean hideSoftInputFromWindow(IBinder token, int flags) { return true; }
    public void toggleSoftInput(int show, int hide) { }
    public boolean isActive(View v) { return v.isFocused(); }
    public void restartInput(View v) { }
}
