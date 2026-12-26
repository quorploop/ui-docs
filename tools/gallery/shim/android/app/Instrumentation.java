package android.app;

/** No second input path in the browser: mp02-ui then types early digits itself (TextField.typeRaw). */
public class Instrumentation {
    public Instrumentation() { }
    public void sendKeyDownUpSync(int code) { throw new RuntimeException("no instrumentation in the browser"); }
}
