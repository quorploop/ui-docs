package android.os;

import de.quorploop.mp02.web.Loop;

public final class SystemClock {
    public static long uptimeMillis() { return Loop.uptime(); }
    public static long elapsedRealtime() { return Loop.uptime(); }
    public static long currentThreadTimeMillis() { return Loop.uptime(); }
    public static void sleep(long ms) { }
}
