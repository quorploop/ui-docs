package android.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.text.Editable;
import android.text.InputType;
import android.text.Layout;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import java.util.ArrayList;
import java.util.List;

/**
 * android.widget.TextView: text with size, colour, gravity and padding, wrapped to the width (one line when single
 * line). Holds the editable text for EditText.
 */
public class TextView extends View {
    final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    CharSequence text = "";
    private CharSequence hint;
    private int textColor = 0xff000000, hintColor = 0x80000000, gravity = Gravity.TOP | Gravity.START, inputType = InputType.TYPE_CLASS_TEXT;
    private int imeOptions, maxLines = Integer.MAX_VALUE;
    boolean singleLine, includeFontPadding = true;
    final ArrayList<TextWatcher> watchers = new ArrayList<>();
    private final Layout layout = new Layout() {
        @Override public int getLineBaseline(int line) { return Math.round(lineTop() + line * lineHeight()); }
        @Override public int getLineCount() { return lines(width()).size(); }
        @Override public int getHeight() { return (int) Math.ceil(getLineCount() * lineHeight()); }
        @Override public int getLineTop(int line) { return Math.round(line * lineHeight()); }
        @Override public int getWidth() { return width(); }
    };

    public TextView(Context c) {
        super(c);
        paint.setTextSize(14 * 1.5f);
    }

    // ---------------------------------------------------------------- properties

    public void setText(CharSequence t) { text = t == null ? "" : t; requestLayout(); invalidate(); }
    public void setText(int resId) { setText(getContext().getString(resId)); }
    public CharSequence getText() { return text; }
    public int length() { return text.length(); }
    public void setHint(CharSequence h) { hint = h; invalidate(); }
    public void setHint(int resId) { setHint(getContext().getString(resId)); }
    public CharSequence getHint() { return hint; }
    public void setTextColor(int c) { textColor = c; invalidate(); }
    public final int getCurrentTextColor() { return textColor; }
    public void setHintTextColor(int c) { hintColor = c; invalidate(); }
    public void setTypeface(Typeface t) { paint.setTypeface(t); requestLayout(); invalidate(); }
    public void setTypeface(Typeface t, int style) { setTypeface(Typeface.create(t, style)); }
    public Typeface getTypeface() { return paint.getTypeface(); }
    public void setTextSize(float sp) { setTextSize(TypedValue.COMPLEX_UNIT_SP, sp); }
    public void setTextSize(int unit, float size) { paint.setTextSize(TypedValue.applyDimension(unit, size, null)); requestLayout(); invalidate(); }
    public float getTextSize() { return paint.getTextSize(); }
    public Paint getPaint() { return paint; }
    public void setGravity(int g) {
        if ((g & Gravity.HORIZONTAL_GRAVITY_MASK) == 0) g |= Gravity.START;
        if ((g & Gravity.VERTICAL_GRAVITY_MASK) == 0) g |= Gravity.TOP;
        gravity = g; invalidate();
    }
    public int getGravity() { return gravity; }
    public void setSingleLine(boolean s) { singleLine = s; if (s) maxLines = 1; requestLayout(); invalidate(); }
    public void setSingleLine() { setSingleLine(true); }
    public void setMaxLines(int n) { maxLines = n; requestLayout(); }
    public void setLines(int n) { maxLines = n; requestLayout(); }
    public void setIncludeFontPadding(boolean b) { includeFontPadding = b; requestLayout(); invalidate(); }
    public void setInputType(int t) { inputType = t; }
    public int getInputType() { return inputType; }
    public void setImeOptions(int o) { imeOptions = o; }
    public int getImeOptions() { return imeOptions; }
    public void setEllipsize(Object where) { }
    public void setHorizontallyScrolling(boolean h) { }
    public void setLineSpacing(float add, float mult) { }
    public void setLetterSpacing(float s) { paint.setLetterSpacing(s); }
    public void setCursorVisible(boolean v) { }
    public void setTextIsSelectable(boolean s) { }
    public void setShadowLayer(float r, float dx, float dy, int c) { }
    public void addTextChangedListener(TextWatcher w) { watchers.add(w); }
    public void removeTextChangedListener(TextWatcher w) { watchers.remove(w); }
    public Layout getLayout() { return getWidth() > 0 ? layout : null; }

    // ---------------------------------------------------------------- metrics

    float lineHeight() {
        Paint.FontMetrics m = paint.getFontMetrics();
        return includeFontPadding ? m.bottom - m.top : m.descent - m.ascent;
    }

    /** Baseline of the first line below the top of the text. */
    float lineTop() {
        Paint.FontMetrics m = paint.getFontMetrics();
        return includeFontPadding ? -m.top : -m.ascent;
    }

    int width() { return Math.max(0, getWidth() - getPaddingLeft() - getPaddingRight()); }

    List<String> lines(int w) {
        ArrayList<String> out = new ArrayList<>();
        String s = text.toString();
        if (singleLine || maxLines == 1) { out.add(s.replace('\n', ' ')); return out; }
        for (String para : s.split("\n", -1)) {
            if (para.isEmpty()) { out.add(""); continue; }
            while (!para.isEmpty()) {
                int n = w <= 0 ? para.length() : paint.breakText(para, true, w, null);
                if (n < para.length()) { int sp = para.lastIndexOf(' ', n); if (sp > 0) n = sp + 1; }
                if (n <= 0) n = 1;
                out.add(para.substring(0, n).trim());
                para = para.substring(n);
            }
        }
        while (out.size() > maxLines) out.remove(out.size() - 1);
        return out;
    }

    /** Padding above the text block, as Android places it for the vertical gravity. */
    public int getExtendedPaddingTop() {
        int vg = gravity & Gravity.VERTICAL_GRAVITY_MASK;
        if (vg == Gravity.TOP) return getPaddingTop();
        float block = lines(width()).size() * lineHeight();
        float room = getHeight() - getPaddingTop() - getPaddingBottom() - block;
        return getPaddingTop() + Math.round(vg == Gravity.BOTTOM ? room : room / 2);
    }
    public int getTotalPaddingTop() { return getExtendedPaddingTop(); }
    public int getLineHeight() { return Math.round(lineHeight()); }
    public int getLineCount() { return lines(width()).size(); }

    @Override protected void onMeasure(int ws, int hs) {
        int wMode = MeasureSpec.getMode(ws);
        int w = wMode == MeasureSpec.EXACTLY ? MeasureSpec.getSize(ws)
            : (int) Math.ceil(paint.measureText(text.toString()) + getPaddingLeft() + getPaddingRight());
        if (wMode == MeasureSpec.AT_MOST) w = Math.min(w, MeasureSpec.getSize(ws));
        int n = Math.max(1, lines(w - getPaddingLeft() - getPaddingRight()).size());
        int h = (int) Math.ceil(n * lineHeight()) + getPaddingTop() + getPaddingBottom();
        setMeasuredDimension(w, resolveSize(h, hs));
    }

    // ---------------------------------------------------------------- drawing

    @Override protected void onDraw(Canvas c) {
        boolean showHint = text.length() == 0 && hint != null;
        CharSequence was = text;
        if (showHint) text = hint;
        List<String> l = lines(width());
        text = was;
        paint.setColor(showHint ? hintColor : textColor);
        float y = getExtendedPaddingTop() + lineTop(), lh = lineHeight();
        int hg = gravity & Gravity.HORIZONTAL_GRAVITY_MASK;
        for (String s : l) {
            float tw = paint.measureText(s), x;
            if (hg == Gravity.CENTER_HORIZONTAL) x = getPaddingLeft() + (width() - tw) / 2;
            else if (hg == Gravity.RIGHT) x = getWidth() - getPaddingRight() - tw;
            else x = getPaddingLeft();
            c.drawText(s, x, y, paint);
            y += lh;
        }
    }

    void textChanged(int start, int before, int count) {
        for (TextWatcher w : new ArrayList<>(watchers)) w.onTextChanged(text, start, before, count);
        if (text instanceof Editable) for (TextWatcher w : new ArrayList<>(watchers)) w.afterTextChanged((Editable) text);
    }

    void textChanging(int start, int count, int after) {
        for (TextWatcher w : new ArrayList<>(watchers)) w.beforeTextChanged(text, start, count, after);
    }
}
