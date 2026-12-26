package android.text;

public abstract class Layout {
    public abstract int getLineBaseline(int line);
    public abstract int getLineCount();
    public abstract int getHeight();
    public abstract int getLineTop(int line);
    public abstract int getWidth();
}
