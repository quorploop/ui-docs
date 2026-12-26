package android.util;

import de.quorploop.mp02.web.JS;

public final class Log {
    public static int d(String tag, String msg) { JS.log(tag + ": " + msg); return 0; }
    public static int i(String tag, String msg) { return d(tag, msg); }
    public static int v(String tag, String msg) { return d(tag, msg); }
    public static int w(String tag, String msg) { JS.error(tag + ": " + msg); return 0; }
    public static int w(String tag, String msg, Throwable t) { return w(tag, msg + " " + t); }
    public static int e(String tag, String msg) { return w(tag, msg); }
    public static int e(String tag, String msg, Throwable t) { return w(tag, msg + " " + t); }
}
