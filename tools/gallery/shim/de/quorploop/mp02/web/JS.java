package de.quorploop.mp02.web;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;

/** The few browser calls the stand-ins need, as plain JavaScript snippets. */
public final class JS {
    private JS() { }

    @JSFunctor public interface Callback extends JSObject { void run(); }
    @JSFunctor public interface KeyCallback extends JSObject { void key(String key, boolean down, boolean repeat); }
    @JSFunctor public interface IntCallback extends JSObject { void set(int value); }

    @JSBody(script = "return performance.now();")
    public static native double now();

    @JSBody(params = {"f", "ms"}, script = "return setTimeout(f, ms);")
    public static native int setTimeout(Callback f, double ms);

    @JSBody(params = {"id"}, script = "clearTimeout(id);")
    public static native void clearTimeout(int id);

    @JSBody(params = {"f"}, script = "requestAnimationFrame(f);")
    public static native void requestAnimationFrame(Callback f);

    @JSBody(params = {"s"}, script = "console.error(s);")
    public static native void error(String s);

    @JSBody(params = {"s"}, script = "console.log(s);")
    public static native void log(String s);

    // ---------------------------------------------------------------- canvases

    @JSBody(params = {"id"}, script = "return document.getElementById(id);")
    public static native JSObject element(String id);

    @JSBody(params = {"w", "h"}, script = "return (function(w, h) { var c = document.createElement('canvas'); c.width = w; c.height = h;"
        + " return c; })(w, h);")
    public static native JSObject createCanvas(int w, int h);

    @JSBody(params = {"c"}, script = "return c.getContext('2d');")
    public static native JSObject context(JSObject canvas);

    @JSBody(params = {"c", "w", "h"}, script = "c.width = w; c.height = h;")
    public static native void resize(JSObject canvas, int w, int h);

    /** Scale of the screen canvas: CSS size times the device pixel ratio, as set by the page. */
    @JSBody(script = "return window.mp02Scale || 2;")
    public static native int screenScale();

    // ---------------------------------------------------------------- what the page hands over

    @JSBody(params = {"name"}, script = "return (function(name) { var a = window.mp02Assets && window.mp02Assets[name];"
        + " return a ? new Int8Array(a) : null; })(name);")
    public static native org.teavm.jso.typedarrays.Int8Array asset(String name);

    @JSBody(script = "return window.mp02Language || 'en';")
    public static native String language();

    @JSBody(script = "return !!window.mp02Hour12;")
    public static native boolean hour12();

    @JSBody(params = {"key", "def"}, script = "return (function(key, def) { var s = window.mp02Settings; return s && (key in s) ? s[key] : def;"
        + " })(key, def);")
    public static native int setting(String key, int def);

    @JSBody(params = {"key", "value"}, script = "(window.mp02Settings = window.mp02Settings || {})[key] = value;")
    public static native void setSetting(String key, int value);

    /** Lets the page send keys and change settings: window.mp02.key(name, down, repeat), window.mp02.applySettings(). */
    @JSBody(params = {"key", "apply"}, script = "window.mp02 = window.mp02 || {}; window.mp02.key = key; window.mp02.applySettings = apply;"
        + " if (window.mp02.ready) window.mp02.ready();")
    public static native void export(KeyCallback key, Callback apply);
}
