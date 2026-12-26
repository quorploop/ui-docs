package android.view;

public class Window {
    public static final int FEATURE_NO_TITLE = 1;
    private final View decor;
    public Window(View decor) { this.decor = decor; }
    public View getDecorView() { return decor; }
    public void addFlags(int f) { }
    public void clearFlags(int f) { }
    public void setFlags(int f, int mask) { }
    public void setStatusBarColor(int c) { }
    public void setNavigationBarColor(int c) { }
    public void setBackgroundDrawable(android.graphics.drawable.Drawable d) { decor.setBackground(d); }
    public WindowManager.LayoutParams getAttributes() { return new WindowManager.LayoutParams(); }
    public void setAttributes(WindowManager.LayoutParams a) { }
}
