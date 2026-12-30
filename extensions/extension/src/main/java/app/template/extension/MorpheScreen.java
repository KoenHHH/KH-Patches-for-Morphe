package app.template.extension;

import android.app.Activity;
import android.os.Build;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

/** The in-app Morphe menu. Shows only the settings of the patches that were applied. */
final class MorpheScreen {
    static void show(Activity a) {
        float dp = a.getResources().getDisplayMetrics().density;
        LinearLayout list = new LinearLayout(a);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setGravity(Gravity.CENTER_HORIZONTAL);
        int pad = (int) (20 * dp);
        list.setPadding(pad, pad, pad, pad);

        if (Morphe.res(a, "MorpheAmoled", "style") != 0) {
            Switch toggle = new Switch(a);
            toggle.setText("AMOLED Black Theme (dark mode)");
            toggle.setChecked(Morphe.prefs(a).getBoolean("amoled", true));
            toggle.setOnCheckedChangeListener((v, on) -> {
                Morphe.prefs(a).edit().putBoolean("amoled", on).apply();
                a.recreate();
            });
            list.addView(toggle, -1, -2);
        }

        if (Morphe.res(a, "morphe_accent", "string") != 0) {
            TextView title = new TextView(a);
            title.setText(Build.VERSION.SDK_INT >= 34 ? "Accent color" : "Accent color needs Android 14+");
            title.setPadding(0, pad, 0, pad);
            list.addView(title, -2, -2);
            if (Build.VERSION.SDK_INT >= 34) addWheel(a, list, dp);
        }

        ScrollView scroll = new ScrollView(a);
        scroll.setTag(Morphe.EXTRA);
        scroll.addView(list);
        a.setContentView(scroll);
        a.setTitle("Morphe");
    }

    private static void addWheel(Activity a, LinearLayout list, float dp) {
        ColorWheel wheel = new ColorWheel(a, Morphe.prefs(a).getInt("accent", 0xffef5350));
        SeekBar bright = new SeekBar(a);
        bright.setMax(80);
        bright.setProgress(Math.round(wheel.hsv[2] * 100) - 20);
        Runnable save = () -> {
            int color = wheel.color();
            Morphe.prefs(a).edit().putInt("accent", color).apply();
            Accent.set(a, color);
        };
        wheel.onPicked = save;
        bright.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean user) {
                if (!user) return;
                wheel.hsv[2] = (p + 20) / 100f;
                wheel.invalidate();
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) { save.run(); }
        });
        Button reset = new Button(a);
        reset.setText("Original color");
        reset.setOnClickListener(v -> {
            Morphe.prefs(a).edit().remove("accent").apply();
            Accent.reset(a);
        });
        list.addView(wheel, (int) (240 * dp), (int) (240 * dp));
        list.addView(bright, (int) (240 * dp), (int) (48 * dp));
        list.addView(reset, -2, -2);
    }
}
