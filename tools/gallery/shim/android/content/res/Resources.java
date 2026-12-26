package android.content.res;

import android.util.DisplayMetrics;
import de.quorploop.mp02.web.Strings;
import java.util.Locale;

/** The gallery's strings and string arrays (generated from its strings.xml), in the page's language. */
public class Resources {
    public static class NotFoundException extends RuntimeException { public NotFoundException(String s) { super(s); } }

    private final Configuration config = new Configuration();
    private final DisplayMetrics metrics = new DisplayMetrics();

    private static int language() {
        String l = Locale.getDefault().getLanguage();
        for (int i = 0; i < Strings.LANGUAGES.length; i++) if (Strings.LANGUAGES[i].equals(l)) return i;
        return 0;
    }

    public static int stringId(String name) {
        for (int i = 0; i < Strings.NAMES.length; i++) if (Strings.NAMES[i].equals(name)) return Strings.STRING_BASE + i;
        return 0;
    }

    public static int arrayId(String name) {
        for (int i = 0; i < Strings.ARRAY_NAMES.length; i++) if (Strings.ARRAY_NAMES[i].equals(name)) return Strings.ARRAY_BASE + i;
        return 0;
    }

    public String getString(int id) {
        int i = id - Strings.STRING_BASE;
        if (i < 0 || i >= Strings.NAMES.length) throw new NotFoundException("String resource ID #0x" + Integer.toHexString(id));
        return Strings.STRINGS[language()][i];
    }

    public String getString(int id, Object... args) { return String.format(Locale.getDefault(), getString(id), args); }
    public CharSequence getText(int id) { return getString(id); }

    public String[] getStringArray(int id) {
        int i = id - Strings.ARRAY_BASE;
        if (i < 0 || i >= Strings.ARRAY_NAMES.length) throw new NotFoundException("Array resource ID #0x" + Integer.toHexString(id));
        return Strings.ARRAYS[language()][i].clone();
    }

    public int getIdentifier(String name, String type, String pkg) {
        if (!Strings.PACKAGE.equals(pkg)) return 0;
        if ("string".equals(type)) return stringId(name);
        if ("array".equals(type)) return arrayId(name);
        return 0;
    }

    public String getResourcePackageName(int id) { return Strings.PACKAGE; }
    public Configuration getConfiguration() { return config; }
    public DisplayMetrics getDisplayMetrics() { return metrics; }
}
