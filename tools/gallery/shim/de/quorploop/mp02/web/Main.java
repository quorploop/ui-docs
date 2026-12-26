package de.quorploop.mp02.web;

import android.view.KeyEvent;
import android.widget.EditText;
import de.quorploop.mp02.ui.Mp02;
import de.quorploop.mp02.ui.Theme;
import de.quorploop.mp02.ui.demo.Galerie;
import java.util.Locale;

/**
 * Starts mp02-ui's gallery app (de.quorploop.mp02.ui.demo.Galerie, unchanged) in the page's canvas #mp02-screen and lets
 * the page send keys (window.mp02.key) and change the colour settings (window.mp02.applySettings).
 */
public final class Main {
    private Main() { }

    public static void main(String[] args) {
        Locale.setDefault(new Locale(JS.language()));
        Galerie g = new Galerie();
        try { g.webStart(JS.element("mp02-screen")); } catch (Throwable t) { Loop.report(t); }
        WebWindow w = g.webWindow();
        JS.export((key, down, repeat) -> {
            int[] k = code(key, w);
            if (k != null) w.key(k[0], k[1], down);
        }, () -> Loop.run(() -> { Theme.reload(g); Mp02.apply(g); w.requestLayout(); }));
        Loop.frame();
    }

    /** The Android key code and character of a key by its DOM name (KeyboardEvent.key), or null for keys not used. */
    static int[] code(String key, WebWindow w) {
        switch (key) {
            case "ArrowUp": return new int[]{KeyEvent.KEYCODE_DPAD_UP, 0};
            case "ArrowDown": return new int[]{KeyEvent.KEYCODE_DPAD_DOWN, 0};
            case "ArrowLeft": return new int[]{KeyEvent.KEYCODE_DPAD_LEFT, 0};
            case "ArrowRight": return new int[]{KeyEvent.KEYCODE_DPAD_RIGHT, 0};
            case "Enter": case "OK": return new int[]{KeyEvent.KEYCODE_DPAD_CENTER, 0};
            case "Escape": case "Back": return new int[]{KeyEvent.KEYCODE_BACK, 0};
            case "Backspace": return new int[]{w.focused() instanceof EditText ? KeyEvent.KEYCODE_DEL : KeyEvent.KEYCODE_BACK, 0};
            case "Delete": return new int[]{KeyEvent.KEYCODE_FORWARD_DEL, 0};
            case "VolumeUp": return new int[]{KeyEvent.KEYCODE_VOLUME_UP, 0};
            case "VolumeDown": return new int[]{KeyEvent.KEYCODE_VOLUME_DOWN, 0};
            default: break;
        }
        if (key.length() != 1) return null;
        char c = key.charAt(0);
        if (c >= '0' && c <= '9') return new int[]{KeyEvent.KEYCODE_0 + (c - '0'), c};
        if (c == '*') return new int[]{KeyEvent.KEYCODE_STAR, c};
        if (c == '#') return new int[]{KeyEvent.KEYCODE_POUND, c};
        if (c == ' ') return new int[]{KeyEvent.KEYCODE_SPACE, c};
        char l = Character.toLowerCase(c);
        if (l >= 'a' && l <= 'z') return new int[]{KeyEvent.KEYCODE_A + (l - 'a'), c};
        return new int[]{KeyEvent.KEYCODE_UNKNOWN, c};
    }
}
