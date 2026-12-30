package app.template.extension;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import java.util.WeakHashMap;

/** Runtime part of the AdAway patches. init() is called from AdAwayApplication.onCreate. */
public final class Morphe implements Application.ActivityLifecycleCallbacks {
    static final String EXTRA = "morphe";
    private final WeakHashMap<Activity, Boolean> applied = new WeakHashMap<>();

    public static void init(Application app) {
        app.registerActivityLifecycleCallbacks(new Morphe());
    }

    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("morphe", Context.MODE_PRIVATE);
    }

    static int res(Context c, String name, String type) {
        return c.getResources().getIdentifier(name, type, c.getPackageName());
    }

    private static boolean amoled(Activity a) {
        boolean night = (a.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        return night && res(a, "MorpheAmoled", "style") != 0 && prefs(a).getBoolean("amoled", true);
    }

    @Override
    public void onActivityCreated(Activity a, Bundle state) {
        // Runs inside super.onCreate(), before the app inflates its layout.
        boolean on = amoled(a);
        applied.put(a, on);
        if (on) a.getTheme().applyStyle(res(a, "MorpheAmoled", "style"), true);
    }

    @Override
    public void onActivityStarted(Activity a) {
        // The Morphe screen borrows HelpActivity, so the manifest stays untouched (safe for mounting).
        if (a.getIntent().getBooleanExtra(EXTRA, false)
                && a.findViewById(android.R.id.content).findViewWithTag(EXTRA) == null) {
            MorpheScreen.show(a);
        }
    }

    @Override
    public void onActivityResumed(Activity a) {
        Boolean was = applied.get(a);
        if (was != null && was != amoled(a)) {
            a.recreate();
            return;
        }
        if (was == null || !was) return;
        // The home header uses colorPrimary, so blacken it separately.
        View header = a.findViewById(res(a, "headerFrameLayout", "id"));
        if (header == null) return;
        header.setBackgroundColor(Color.BLACK);
        for (String id : new String[]{"appNameTextView", "versionTextView", "appDescriptionTextView"}) {
            View v = a.findViewById(res(a, id, "id"));
            if (v instanceof TextView) ((TextView) v).setTextColor(Color.WHITE);
        }
    }

    @Override public void onActivityPaused(Activity a) {}
    @Override public void onActivityStopped(Activity a) {}
    @Override public void onActivitySaveInstanceState(Activity a, Bundle out) {}
    @Override public void onActivityDestroyed(Activity a) {}
}
