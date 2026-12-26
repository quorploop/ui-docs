package android.view;

import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import java.util.ArrayList;

public class ViewOverlay {
    private final View host;
    private final ArrayList<Drawable> drawables = new ArrayList<>();
    ViewOverlay(View host) { this.host = host; }
    public void add(Drawable d) { if (!drawables.contains(d)) { drawables.add(d); d.setCallback(host); host.invalidate(); } }
    public void remove(Drawable d) { drawables.remove(d); host.invalidate(); }
    public void clear() { drawables.clear(); host.invalidate(); }
    void draw(Canvas c) { for (Drawable d : new ArrayList<>(drawables)) d.draw(c); }
}
