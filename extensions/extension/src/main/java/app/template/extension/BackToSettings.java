package app.template.extension;

import android.app.Activity;
import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

/** After a change redraws the app, returns to the Morphe section of the settings. */
final class BackToSettings {
    static void request(Context c) {
        Morphe.prefs(c).edit().putBoolean("reopen", true).commit();
    }

    static void run(Activity a) {
        if (!Morphe.prefs(a).getBoolean("reopen", false)) return;
        Morphe.prefs(a).edit().remove("reopen").apply();
        View root = a.getWindow().getDecorView();
        root.postDelayed(() -> {
            // WiFiAnalyzer opens on its first screen again, so pick Settings in its side menu.
            View menu = a.findViewById(Morphe.res(a, "nav_view", "id"));
            int title = Morphe.res(a, "action_settings", "string");
            if (menu != null && title != 0) click(menu, a.getString(title));
            root.postDelayed(() -> {
                View content = a.findViewById(Morphe.res(a, "main_fragment", "id"));
                scrollDown(content != null ? content : a.findViewById(android.R.id.content));
            }, 250);
        }, 150);
    }

    private static boolean click(View v, String label) {
        if (v instanceof TextView && label.contentEquals(((TextView) v).getText())) {
            View target = v;
            while (!target.hasOnClickListeners() && target.getParent() instanceof View) {
                target = (View) target.getParent();
            }
            return target.performClick();
        }
        if (v instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) v;
            for (int i = 0; i < group.getChildCount(); i++) {
                if (click(group.getChildAt(i), label)) return true;
            }
        }
        return false;
    }

    /** The Morphe section is at the bottom of the list. */
    private static boolean scrollDown(View v) {
        if (v == null) return false;
        if (v.canScrollVertically(1)) {
            v.scrollBy(0, 100000);
            return true;
        }
        if (v instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) v;
            for (int i = 0; i < group.getChildCount(); i++) {
                if (scrollDown(group.getChildAt(i))) return true;
            }
        }
        return false;
    }
}
