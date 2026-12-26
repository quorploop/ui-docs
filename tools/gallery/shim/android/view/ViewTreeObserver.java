package android.view;

import java.util.ArrayList;

public final class ViewTreeObserver {
    public interface OnGlobalLayoutListener { void onGlobalLayout(); }
    public interface OnPreDrawListener { boolean onPreDraw(); }
    private final ArrayList<OnGlobalLayoutListener> layout = new ArrayList<>();

    public ViewTreeObserver() { }
    public boolean isAlive() { return true; }
    public void addOnGlobalLayoutListener(OnGlobalLayoutListener l) { if (!layout.contains(l)) layout.add(l); }
    public void removeOnGlobalLayoutListener(OnGlobalLayoutListener l) { layout.remove(l); }
    @Deprecated public void removeGlobalOnLayoutListener(OnGlobalLayoutListener l) { layout.remove(l); }
    public void addOnPreDrawListener(OnPreDrawListener l) { }
    public void removeOnPreDrawListener(OnPreDrawListener l) { }
    /** Web stand-in only: after each layout pass. */
    public void dispatchGlobalLayout() { for (OnGlobalLayoutListener l : new ArrayList<>(layout)) l.onGlobalLayout(); }
}
