package app.template.extension;

import android.content.Context;
import android.content.om.FabricatedOverlay;
import android.content.om.OverlayManager;
import android.content.om.OverlayManagerTransaction;
import android.graphics.Color;
import android.util.TypedValue;
import android.widget.Toast;


/** Overrides the app's own color resources with a self-targeting overlay (Android 14+, no root). */
final class Accent {
    private static FabricatedOverlay overlay(Context c) {
        return new FabricatedOverlay("morphe_accent", c.getPackageName());
    }

    static void set(Context c, int color) {
        int text = Color.luminance(color) > 0.35f ? Color.BLACK : Color.WHITE;
        FabricatedOverlay o = overlay(c);
        // Night values are more specific than default ones, so both are needed.
        for (String config : new String[]{null, "night"}) {
            put(c, o, "primary", color, config);
            put(c, o, "primaryVariant", color, config);
            put(c, o, "onPrimary", text, config);
        }
        OverlayManagerTransaction t = OverlayManagerTransaction.newInstance();
        t.registerFabricatedOverlay(o);
        commit(c, t);
    }

    static void reset(Context c) {
        OverlayManagerTransaction t = OverlayManagerTransaction.newInstance();
        t.unregisterFabricatedOverlay(overlay(c).getIdentifier());
        commit(c, t);
    }

    private static void put(Context c, FabricatedOverlay o, String name, int color, String config) {
        o.setResourceValue(c.getPackageName() + ":color/" + name,
                TypedValue.TYPE_INT_COLOR_ARGB8, color, config);
    }

    private static void commit(Context c, OverlayManagerTransaction t) {
        try {
            c.getSystemService(OverlayManager.class).commit(t);
        } catch (Exception e) {
            Toast.makeText(c, "Accent failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}
