package android.telephony;

public class TelephonyManager {
    public static final int SIM_STATE_UNKNOWN = 0, SIM_STATE_ABSENT = 1, SIM_STATE_READY = 5;
    public int getSimState() { return SIM_STATE_ABSENT; }
    public void listen(PhoneStateListener l, int events) { }
}
