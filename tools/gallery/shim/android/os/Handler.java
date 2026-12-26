package android.os;

import de.quorploop.mp02.web.Loop;

/** A handler of the one main thread; its callbacks run on browser timers. */
public class Handler {
    public interface Callback { boolean handleMessage(Message m); }
    public Handler() { }
    public Handler(Looper l) { }
    public Handler(Callback c) { }
    public Handler(Looper l, Callback c) { }
    public final boolean post(Runnable r) { Loop.post(this, r, 0); return true; }
    public final boolean postDelayed(Runnable r, long ms) { Loop.post(this, r, ms); return true; }
    public final boolean postAtTime(Runnable r, long uptime) { Loop.post(this, r, uptime - SystemClock.uptimeMillis()); return true; }
    public final void removeCallbacks(Runnable r) { Loop.remove(this, r); }
    public final void removeCallbacksAndMessages(Object token) { Loop.remove(this, null); }
    public final Looper getLooper() { return Looper.getMainLooper(); }
}
