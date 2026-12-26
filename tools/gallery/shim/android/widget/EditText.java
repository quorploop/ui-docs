package android.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.text.Editable;
import android.text.InputType;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;

/**
 * android.widget.EditText for one line: the page's keyboard types into it (characters, Backspace, left/right), with
 * a blinking cursor; the line scrolls sideways to keep the cursor in view. Phone fields take only dial characters.
 */
public class EditText extends TextView {
    private static final int CURSOR = 0xff80cbc4;   // material_deep_teal_200, the accent of Theme.Material
    private int cursor;
    private boolean blinkOn = true;
    private final Runnable blink = () -> { blinkOn = !blinkOn; invalidate(); scheduleBlink(); };

    public EditText(Context c) {
        super(c);
        setFocusable(true);
        setFocusableInTouchMode(true);
        setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        // as Material's text field background at 240 dpi: 4 dp at the sides, 10 dp above and below (measured on the
        // emulator's reply field)
        setPadding(6, 15, 6, 15);
        text = new Ed();
    }

    @Override public void setText(CharSequence t) {
        Ed e = (Ed) text;
        String s = t == null ? "" : t.toString();
        e.replace(0, e.length(), s);
        cursor = Math.min(cursor, s.length());
    }

    @Override public Editable getText() { return (Editable) text; }
    public void setSelection(int i) { cursor = Math.max(0, Math.min(i, text.length())); invalidate(); }
    public void setSelection(int a, int b) { setSelection(b); }
    public int getSelectionStart() { return cursor; }
    public int getSelectionEnd() { return cursor; }
    public void selectAll() { setSelection(text.length()); }
    public void extendSelection(int i) { setSelection(i); }

    public InputConnection onCreateInputConnection(EditorInfo a) { return null; }

    @Override protected void onFocusChanged(boolean focused, int direction, Rect previous) {
        super.onFocusChanged(focused, direction, previous);
        if (focused) onCreateInputConnection(new EditorInfo());
        blinkOn = true;
        scheduleBlink();
    }

    private void scheduleBlink() { removeCallbacks(blink); if (isFocused()) postDelayed(blink, 500); }

    private boolean takes(int ch) {
        int cls = getInputType() & InputType.TYPE_MASK_CLASS;
        if (cls == InputType.TYPE_CLASS_PHONE) return "0123456789+*#,;() -".indexOf(ch) >= 0;
        if (cls == InputType.TYPE_CLASS_NUMBER) return ch >= '0' && ch <= '9';
        return ch >= ' ';
    }

    @Override public boolean onKeyDown(int code, KeyEvent e) {
        if (code == KeyEvent.KEYCODE_DEL) {
            if (cursor > 0) { ((Ed) text).delete(cursor - 1, cursor); }
            return true;
        }
        if (code == KeyEvent.KEYCODE_FORWARD_DEL) { if (cursor < text.length()) ((Ed) text).delete(cursor, cursor + 1); return true; }
        if (code == KeyEvent.KEYCODE_DPAD_LEFT) { if (cursor > 0) setSelection(cursor - 1); return cursor > 0 || text.length() > 0; }
        if (code == KeyEvent.KEYCODE_DPAD_RIGHT) { if (cursor < text.length()) setSelection(cursor + 1); return true; }
        int ch = e.getUnicodeChar();
        if (ch != 0 && takes(ch)) {
            String s = String.valueOf((char) ch);
            int cls = getInputType() & InputType.TYPE_MASK_CLASS;
            if (cls == InputType.TYPE_CLASS_TEXT && Character.isLowerCase((char) ch) && capitalize()) s = s.toUpperCase();
            ((Ed) text).replace(cursor, cursor, s);
            return true;
        }
        return super.onKeyDown(code, e);
    }

    @Override public boolean onKeyUp(int code, KeyEvent e) {
        if (code == KeyEvent.KEYCODE_DEL || code == KeyEvent.KEYCODE_FORWARD_DEL) return true;
        int ch = e.getUnicodeChar();
        return ch != 0 && takes(ch) || super.onKeyUp(code, e);
    }

    /** CAP_SENTENCES: the first letter, and after ". "; CAP_WORDS: after every space. */
    private boolean capitalize() {
        int t = getInputType();
        String before = text.toString().substring(0, cursor);
        if ((t & InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS) != 0) return true;
        if ((t & InputType.TYPE_TEXT_FLAG_CAP_WORDS) != 0) return before.isEmpty() || before.endsWith(" ");
        if ((t & InputType.TYPE_TEXT_FLAG_CAP_SENTENCES) != 0) return before.trim().isEmpty() || before.matches("(?s).*[.!?]\\s+");
        return false;
    }

    @Override protected void onDraw(Canvas c) {
        String s = text.toString();
        int left = getPaddingLeft(), room = width();
        float y = getExtendedPaddingTop() + lineTop();
        float cx = paint.measureText(s.substring(0, cursor));
        int scroll = getScrollX();
        if (cx - scroll > room - 2) scroll = (int) Math.ceil(cx - room + 2);
        if (cx - scroll < 0) scroll = (int) Math.floor(cx);
        if (paint.measureText(s) <= room) scroll = 0;
        if (scroll != getScrollX()) { scrollTo(scroll, 0); return; }   // draws again with the new scroll
        c.save();
        c.clipRect(scroll + left, 0, scroll + left + room + 1, getHeight());
        if (s.isEmpty() && getHint() != null) {
            paint.setColor(hintColorValue());
            c.drawText(getHint().toString(), left, y, paint);
        } else {
            paint.setColor(getCurrentTextColor());
            c.drawText(s, left, y, paint);
        }
        if (isFocused() && blinkOn) {   // Material's cursor: 2 px in the dark theme's accent, the height of the line
            paint.setColor(CURSOR);
            float top = y - lineTop() - 2;
            c.drawRect(left + cx, top, left + cx + 2, top + lineHeight(), paint);
        }
        c.restore();
    }

    private int hintColor = 0x80000000;
    @Override public void setHintTextColor(int c) { hintColor = c; super.setHintTextColor(c); }
    private int hintColorValue() { return hintColor; }

    /** The editable text; every change tells the watchers, moves the cursor along and redraws. */
    private final class Ed implements Editable {
        private final StringBuilder b = new StringBuilder();
        @Override public int length() { return b.length(); }
        @Override public char charAt(int i) { return b.charAt(i); }
        @Override public CharSequence subSequence(int s, int e) { return b.substring(s, e); }
        @Override public String toString() { return b.toString(); }
        @Override public Editable replace(int st, int en, CharSequence t) {
            st = Math.max(0, Math.min(st, b.length())); en = Math.max(st, Math.min(en, b.length()));
            String r = t.toString();
            textChanging(st, en - st, r.length());
            b.replace(st, en, r);
            if (cursor >= en) cursor += r.length() - (en - st); else if (cursor > st) cursor = st + r.length();
            cursor = Math.max(0, Math.min(cursor, b.length()));
            blinkOn = true; scheduleBlink();
            textChanged(st, en - st, r.length());
            invalidate();
            return this;
        }
        @Override public Editable replace(int st, int en, CharSequence t, int ts, int te) { return replace(st, en, t.subSequence(ts, te)); }
        @Override public Editable insert(int where, CharSequence t) { return replace(where, where, t); }
        @Override public Editable delete(int st, int en) { return replace(st, en, ""); }
        @Override public Editable append(CharSequence t) { return replace(b.length(), b.length(), t); }
        @Override public Editable append(CharSequence t, int s, int e) { return append(t.subSequence(s, e)); }
        @Override public Editable append(char c) { return append(String.valueOf(c)); }
        @Override public void clear() { replace(0, b.length(), ""); }
    }
}
