package nl.nova.launcher;

import android.content.Context;
import android.graphics.Rect;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Eén app-tegel van glas met icoon en naam. Schaalt op en krijgt een lichte rand bij focus. */
final class GlassTile extends LinearLayout {
    final AppInfo app;
    private final GlassDrawable glass;

    GlassTile(Context c, AppInfo app, int glassPct) {
        super(c);
        this.app = app;
        setTag(app.pkg);
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER);
        setFocusable(true);
        setClickable(true);
        setLongClickable(true);
        glass = new GlassDrawable(Util.dp(c, 26), c.getResources().getDisplayMetrics().density, glassPct);
        setBackground(glass);
        int pad = Util.dp(c, 14);
        setPadding(pad, pad, pad, pad);

        ImageView icon = new ImageView(c);
        icon.setImageDrawable(app.icon);
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        addView(icon, new LayoutParams(Util.dp(c, 84), Util.dp(c, 84)));

        TextView label = new TextView(c);
        label.setText(app.label);
        label.setTextColor(0xFFFFFFFF);
        label.setTextSize(15);
        label.setSingleLine(true);
        label.setEllipsize(android.text.TextUtils.TruncateAt.END);
        label.setGravity(Gravity.CENTER);
        LayoutParams lp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lp.topMargin = Util.dp(c, 10);
        addView(label, lp);
    }

    @Override protected void onFocusChanged(boolean gained, int direction, Rect prev) {
        super.onFocusChanged(gained, direction, prev);
        glass.setFocused(gained);
        animate().scaleX(gained ? 1.1f : 1f).scaleY(gained ? 1.1f : 1f)
                .setDuration(160).start();
        if (gained) setElevation(Util.dp(getContext(), 12)); else setElevation(0);
    }
}
