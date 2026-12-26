package android.view;

public interface WindowManager {
    class LayoutParams extends ViewGroup.LayoutParams {
        public static final int FLAG_KEEP_SCREEN_ON = 0x80, FLAG_FULLSCREEN = 0x400, FLAG_SHOW_WHEN_LOCKED = 0x80000,
            FLAG_TURN_SCREEN_ON = 0x200000, FLAG_DISMISS_KEYGUARD = 0x400000;
        public float screenBrightness = -1;
        public LayoutParams() { super(MATCH_PARENT, MATCH_PARENT); }
    }
}
