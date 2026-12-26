package android.os;

/** The page's screen is on while the page is visible. */
public final class PowerManager {
    public boolean isInteractive() { return isVisible(); }
    @Deprecated public boolean isScreenOn() { return isVisible(); }
    @org.teavm.jso.JSBody(script = "return document.visibilityState !== 'hidden';")
    private static native boolean isVisible();
}
