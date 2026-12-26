package android.app;

import android.content.Context;
import java.util.ArrayList;

public class Application extends Context {
    public interface ActivityLifecycleCallbacks {
        void onActivityCreated(Activity a, android.os.Bundle b);
        void onActivityStarted(Activity a);
        void onActivityResumed(Activity a);
        void onActivityPaused(Activity a);
        void onActivityStopped(Activity a);
        void onActivitySaveInstanceState(Activity a, android.os.Bundle b);
        void onActivityDestroyed(Activity a);
    }

    final ArrayList<ActivityLifecycleCallbacks> callbacks = new ArrayList<>();
    static final Application APP = new Application();

    public void onCreate() { }
    @Override public Context getApplicationContext() { return this; }
    public void registerActivityLifecycleCallbacks(ActivityLifecycleCallbacks c) { callbacks.add(c); }
    public void unregisterActivityLifecycleCallbacks(ActivityLifecycleCallbacks c) { callbacks.remove(c); }
}
