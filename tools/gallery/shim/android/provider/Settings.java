package android.provider;

import android.content.ContentResolver;
import de.quorploop.mp02.web.JS;

/** The system settings mp02-ui reads (accent and background colour) come from the page (window.mp02Settings). */
public final class Settings {
    public static class SettingNotFoundException extends Exception { public SettingNotFoundException(String s) { super(s); } }
    public static final class Global {
        public static int getInt(ContentResolver r, String key, int def) { return JS.setting(key, def); }
        public static int getInt(ContentResolver r, String key) throws SettingNotFoundException { return JS.setting(key, 0); }
        public static boolean putInt(ContentResolver r, String key, int value) { JS.setSetting(key, value); return true; }
        public static String getString(ContentResolver r, String key) { return null; }
    }
    public static final class Secure {
        public static int getInt(ContentResolver r, String key, int def) { return JS.setting(key, def); }
        public static int getInt(ContentResolver r, String key) throws SettingNotFoundException { return JS.setting(key, 0); }
        public static String getString(ContentResolver r, String key) { return null; }
    }
    public static final class System {
        public static int getInt(ContentResolver r, String key, int def) { return JS.setting(key, def); }
        public static String getString(ContentResolver r, String key) { return null; }
    }
}
