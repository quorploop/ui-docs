package android.text;

public class TextUtils {
    public static boolean isEmpty(CharSequence s) { return s == null || s.length() == 0; }
    public static boolean equals(CharSequence a, CharSequence b) { return a == b || a != null && b != null && a.toString().equals(b.toString()); }
    public static String join(CharSequence d, Iterable<?> items) {
        StringBuilder s = new StringBuilder();
        for (Object o : items) { if (s.length() > 0) s.append(d); s.append(o); }
        return s.toString();
    }
}
