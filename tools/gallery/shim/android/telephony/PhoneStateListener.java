package android.telephony;

public class PhoneStateListener {
    public static final int LISTEN_NONE = 0, LISTEN_SIGNAL_STRENGTHS = 0x100;
    public PhoneStateListener() { }
    public void onSignalStrengthsChanged(SignalStrength s) { }
}
