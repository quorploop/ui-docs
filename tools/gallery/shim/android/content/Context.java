package android.content;

import android.content.pm.ApplicationInfo;
import android.content.res.AssetManager;
import android.content.res.Resources;
import android.os.PowerManager;
import android.view.inputmethod.InputMethodManager;

/** android.content.Context: one app, one set of resources, the few system services mp02-ui asks for. */
public abstract class Context {
    public static final String POWER_SERVICE = "power", WIFI_SERVICE = "wifi", TELEPHONY_SERVICE = "phone",
        INPUT_METHOD_SERVICE = "input_method", AUDIO_SERVICE = "audio", VIBRATOR_SERVICE = "vibrator",
        ALARM_SERVICE = "alarm", NOTIFICATION_SERVICE = "notification", WINDOW_SERVICE = "window";
    public static final int MODE_PRIVATE = 0;

    private static final Resources RESOURCES = new Resources();
    private static final AssetManager ASSETS = new AssetManager();
    private static final ContentResolver RESOLVER = new ContentResolver();
    private static final ApplicationInfo INFO = new ApplicationInfo();
    private static final PowerManager POWER = new PowerManager();
    private static final InputMethodManager IME = new InputMethodManager();

    public Resources getResources() { return RESOURCES; }
    public AssetManager getAssets() { return ASSETS; }
    public ContentResolver getContentResolver() { return RESOLVER; }
    public ApplicationInfo getApplicationInfo() { return INFO; }
    public String getPackageName() { return de.quorploop.mp02.web.Strings.PACKAGE; }
    public abstract Context getApplicationContext();
    public final String getString(int id) { return RESOURCES.getString(id); }
    public final String getString(int id, Object... args) { return RESOURCES.getString(id, args); }
    public final CharSequence getText(int id) { return RESOURCES.getString(id); }

    public Object getSystemService(String name) {
        if (POWER_SERVICE.equals(name)) return POWER;
        if (INPUT_METHOD_SERVICE.equals(name)) return IME;
        return null;   // no Wi-Fi, telephony or audio in the browser: mp02-ui leaves those parts out
    }

    public int checkSelfPermission(String permission) { return android.content.pm.PackageManager.PERMISSION_DENIED; }
    public Intent registerReceiver(BroadcastReceiver r, IntentFilter f) { return null; }
    public void unregisterReceiver(BroadcastReceiver r) { }
    public void startActivity(Intent i) { }
    public void sendBroadcast(Intent i) { }
}
