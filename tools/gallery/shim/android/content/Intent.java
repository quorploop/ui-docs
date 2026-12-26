package android.content;

public class Intent {
    public static final String ACTION_BATTERY_CHANGED = "android.intent.action.BATTERY_CHANGED", ACTION_MAIN = "android.intent.action.MAIN";
    private String action;
    public Intent() { }
    public Intent(String action) { this.action = action; }
    public String getAction() { return action; }
    public int getIntExtra(String name, int def) { return def; }
    public String getStringExtra(String name) { return null; }
    public boolean getBooleanExtra(String name, boolean def) { return def; }
}
