package android.view;

/** android.view.KeyEvent: the keys of the MP02 and a keyboard. */
public class KeyEvent {
    public static final int ACTION_DOWN = 0, ACTION_UP = 1, ACTION_MULTIPLE = 2;
    public static final int KEYCODE_UNKNOWN = 0, KEYCODE_SOFT_LEFT = 1, KEYCODE_SOFT_RIGHT = 2, KEYCODE_HOME = 3, KEYCODE_BACK = 4,
        KEYCODE_CALL = 5, KEYCODE_ENDCALL = 6, KEYCODE_0 = 7, KEYCODE_1 = 8, KEYCODE_2 = 9, KEYCODE_3 = 10, KEYCODE_4 = 11,
        KEYCODE_5 = 12, KEYCODE_6 = 13, KEYCODE_7 = 14, KEYCODE_8 = 15, KEYCODE_9 = 16, KEYCODE_STAR = 17, KEYCODE_POUND = 18,
        KEYCODE_DPAD_UP = 19, KEYCODE_DPAD_DOWN = 20, KEYCODE_DPAD_LEFT = 21, KEYCODE_DPAD_RIGHT = 22, KEYCODE_DPAD_CENTER = 23,
        KEYCODE_VOLUME_UP = 24, KEYCODE_VOLUME_DOWN = 25, KEYCODE_POWER = 26, KEYCODE_CAMERA = 27, KEYCODE_CLEAR = 28,
        KEYCODE_A = 29, KEYCODE_Z = 54, KEYCODE_COMMA = 55, KEYCODE_PERIOD = 56, KEYCODE_TAB = 61, KEYCODE_SPACE = 62,
        KEYCODE_ENTER = 66, KEYCODE_DEL = 67, KEYCODE_MENU = 82, KEYCODE_MEDIA_PLAY_PAUSE = 85, KEYCODE_MEDIA_STOP = 86,
        KEYCODE_MEDIA_NEXT = 87, KEYCODE_MEDIA_PREVIOUS = 88, KEYCODE_PAGE_UP = 92, KEYCODE_PAGE_DOWN = 93,
        KEYCODE_ESCAPE = 111, KEYCODE_FORWARD_DEL = 112, KEYCODE_MEDIA_PLAY = 126, KEYCODE_MEDIA_PAUSE = 127,
        KEYCODE_NUMPAD_ENTER = 160, KEYCODE_VOLUME_MUTE = 164;
    public static final int FLAG_LONG_PRESS = 0x80, FLAG_SOFT_KEYBOARD = 0x2;

    private final long downTime, eventTime;
    private final int action, code, repeat, unicode;

    public KeyEvent(int action, int code) { this(0, 0, action, code, 0, 0); }
    public KeyEvent(long downTime, long eventTime, int action, int code, int repeat) { this(downTime, eventTime, action, code, repeat, 0); }
    /** Web stand-in only: with the character the key types. */
    public KeyEvent(long downTime, long eventTime, int action, int code, int repeat, int unicode) {
        this.downTime = downTime; this.eventTime = eventTime; this.action = action; this.code = code; this.repeat = repeat;
        this.unicode = unicode;
    }

    public final int getAction() { return action; }
    public final int getKeyCode() { return code; }
    public final int getRepeatCount() { return repeat; }
    public final long getDownTime() { return downTime; }
    public final long getEventTime() { return eventTime; }
    public int getUnicodeChar() { return unicode; }
    public int getUnicodeChar(int meta) { return unicode; }
    public final int getFlags() { return repeat > 0 ? FLAG_LONG_PRESS : 0; }
    public final int getMetaState() { return 0; }
    public final boolean isLongPress() { return repeat == 1; }
    public final boolean isCanceled() { return false; }
    public boolean isPrintingKey() { return unicode != 0; }
    public final boolean isShiftPressed() { return false; }
    public static boolean isGamepadButton(int code) { return false; }
    @Override public String toString() { return "KeyEvent { action=" + action + ", keyCode=" + code + ", repeatCount=" + repeat + " }"; }
}
