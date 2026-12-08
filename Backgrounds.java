package nl.nova.launcher;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;

/** Zes rustige, zelf getekende achtergronden (geen afbeeldingen nodig = licht en snel). */
final class Backgrounds {
    private Backgrounds() {}

    static final String[] NAMES = {
            "Nova Nacht", "Aurora", "Zonsondergang", "Oceaan", "Bos", "Grafiet"
    };

    // basis (3 kleuren) + 2 gloed-vlekken (kleur, x, y)
    private static final int[][] BASE = {
            {0xFF070B22, 0xFF161446, 0xFF2B1A63},
            {0xFF04141A, 0xFF08323A, 0xFF0F4A4A},
            {0xFF1A0A24, 0xFF4A1530, 0xFF7A2A2A},
            {0xFF04101F, 0xFF0A2A52, 0xFF0F4C7A},
            {0xFF06150E, 0xFF0F3320, 0xFF1D4A2C},
            {0xFF0C0D10, 0xFF1A1C22, 0xFF272A33}
    };
    private static final int[][] GLOW = {
            {0x887C5CFF, 0x5530D0FF},
            {0x8830FFC0, 0x5540A0FF},
            {0x88FF9A4A, 0x55FF4A8A},
            {0x8840C8FF, 0x5560FFE0},
            {0x8850E080, 0x55B0FF60},
            {0x66A0B0FF, 0x44FFFFFF}
    };
    private static final float[][] POS = {
            {0.15f, 0.20f, 0.85f, 0.85f},
            {0.80f, 0.15f, 0.20f, 0.90f},
            {0.20f, 0.85f, 0.85f, 0.20f},
            {0.50f, 0.10f, 0.15f, 0.80f},
            {0.85f, 0.80f, 0.15f, 0.20f},
            {0.30f, 0.30f, 0.80f, 0.80f}
    };

    static Drawable make(Context c, int index) {
        int i = ((index % NAMES.length) + NAMES.length) % NAMES.length;
        GradientDrawable base = new GradientDrawable(GradientDrawable.Orientation.TL_BR, BASE[i]);
        Drawable[] layers = new Drawable[3];
        layers[0] = base;
        for (int k = 0; k < 2; k++) {
            GradientDrawable g = new GradientDrawable();
            g.setGradientType(GradientDrawable.RADIAL_GRADIENT);
            g.setGradientRadius(Util.dp(c, 620));
            g.setGradientCenter(POS[i][k * 2], POS[i][k * 2 + 1]);
            g.setColors(new int[]{GLOW[i][k], 0x00000000});
            layers[k + 1] = g;
        }
        return new LayerDrawable(layers);
    }
}
