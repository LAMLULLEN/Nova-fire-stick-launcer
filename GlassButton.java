package nl.nova.launcher;

import android.content.Context;
import android.graphics.Rect;
import android.view.Gravity;
import android.widget.TextView;

/** Glazen knop in pil-vorm (Assistent, Instellingen, microfoon...). */
final class GlassButton extends TextView {
    private final GlassDrawable glass;

    GlassButton(Context c, String text, int glassPct) {
        super(c);
        setText(text);
        setTextColor(0xFFFFFFFF);
        setTextSize(18);
        setGravity(Gravity.CENTER);
        setFocusable(true);
        setClickable(true);
        glass = new GlassDrawable(Util.dp(c, 30), c.getResources().getDisplayMetrics().density, glassPct);
        setBackground(glass);
        int h = Util.dp(c, 26), v = Util.dp(c, 14);
        setPadding(h, v, h, v);
    }

    @Override protected void onFocusChanged(boolean gained, int direction, Rect prev) {
        super.onFocusChanged(gained, direction, prev);
        glass.setFocused(gained);
        animate().scaleX(gained ? 1.07f : 1f).scaleY(gained ? 1.07f : 1f).setDuration(140).start();
    }
}
