package android.content.res;

import de.quorploop.mp02.web.JS;
import java.io.ByteArrayInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;

/** The assets the page fetched before the start (window.mp02Assets): the map and the font. */
public final class AssetManager {
    public InputStream open(String name) throws IOException {
        org.teavm.jso.typedarrays.Int8Array a = JS.asset(name);
        if (a == null) throw new FileNotFoundException(name);
        byte[] b = new byte[a.getLength()];
        for (int i = 0; i < b.length; i++) b[i] = a.get(i);
        return new ByteArrayInputStream(b);
    }
    public String[] list(String path) { return new String[0]; }
}
