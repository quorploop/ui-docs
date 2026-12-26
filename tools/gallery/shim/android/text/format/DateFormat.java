package android.text.format;

import android.content.Context;
import de.quorploop.mp02.web.JS;

public class DateFormat {
    /** 24 hours unless the page asks for 12 (window.mp02Hour12). */
    public static boolean is24HourFormat(Context c) { return !JS.hour12(); }
}
