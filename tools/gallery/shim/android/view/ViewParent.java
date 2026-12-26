package android.view;

public interface ViewParent {
    ViewParent getParent();
    void requestLayout();
    boolean isLayoutRequested();
}
