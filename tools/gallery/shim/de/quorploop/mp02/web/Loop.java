package de.quorploop.mp02.web;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * The main thread of the web gallery: posted callbacks (on browser timers), and one frame loop that runs the
 * animators, then lays out and draws the window when something changed. Everything runs here, one thing at a time,
 * as on Android's UI thread.
 */
public final class Loop {
    private Loop() { }

    /** Something that runs every frame while it is registered (animators). */
    public interface Ticker { /** False: done, remove me. */ boolean tick(long now); }

    private static final class Pending {
        final Object owner; final Runnable r; int id;
        Pending(Object owner, Runnable r) { this.owner = owner; this.r = r; }
    }

    private static final List<Pending> pending = new ArrayList<>();
    private static final List<Ticker> tickers = new ArrayList<>();
    private static boolean frameRequested;
    private static WebWindow window;

    public static void setWindow(WebWindow w) { window = w; }
    public static WebWindow window() { return window; }

    public static long uptime() { return (long) JS.now(); }

    /** Runs r after delay ms; owner groups the callbacks for remove (a Handler or the views' queue). */
    public static void post(Object owner, Runnable r, long delay) {
        if (r == null) return;
        Pending p = new Pending(owner, r);
        pending.add(p);
        p.id = JS.setTimeout(() -> {
            if (!pending.remove(p)) return;
            run(p.r);
        }, Math.max(0, delay));
    }

    /** Removes the callbacks of owner that are r (all of owner's with r null). */
    public static void remove(Object owner, Runnable r) {
        for (Iterator<Pending> i = pending.iterator(); i.hasNext(); ) {
            Pending p = i.next();
            if (p.owner == owner && (r == null || p.r == r)) { JS.clearTimeout(p.id); i.remove(); }
        }
    }

    /** Runs r as an event of the main thread: a crash is logged, the gallery goes on. */
    public static void run(Runnable r) {
        try { r.run(); }
        catch (Throwable t) { report(t); }
        frame();
    }

    public static void report(Throwable t) {
        StringBuilder s = new StringBuilder(String.valueOf(t));
        for (StackTraceElement e : t.getStackTrace()) s.append("\n  at ").append(e);
        JS.error(s.toString());
    }

    public static void addTicker(Ticker t) { if (!tickers.contains(t)) tickers.add(t); frame(); }
    public static void removeTicker(Ticker t) { tickers.remove(t); }

    /** Asks for a frame (runs animators, layout, drawing). */
    public static void frame() {
        if (frameRequested) return;
        frameRequested = true;
        JS.requestAnimationFrame(Loop::onFrame);
    }

    private static void onFrame() {
        frameRequested = false;
        long now = uptime();
        try {
            for (Ticker t : new ArrayList<>(tickers)) if (tickers.contains(t) && !t.tick(now)) tickers.remove(t);
            if (window != null) window.traverse();
        } catch (Throwable t) { report(t); }
        if (!tickers.isEmpty()) frame();
    }
}
