package nl.nova.launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.TransitionDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int COLUMNS = 6;

    private Prefs prefs;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private View bgView;
    private TextView clock, date;
    private LinearLayout content;
    private List<AppInfo> apps = new ArrayList<>();
    private int shownBg = -1;
    private long lastRotate;

    private final Runnable ticker = new Runnable() {
        @Override public void run() {
            updateClock();
            if (prefs.autoRotate()) {
                long every = Prefs.INTERVALS_MIN[prefs.intervalIndex()] * 60_000L;
                if (System.currentTimeMillis() - lastRotate >= every) {
                    prefs.setBackground((prefs.background() + 1) % Backgrounds.NAMES.length);
                    lastRotate = System.currentTimeMillis();
                    applyBackground();
                }
            }
            handler.postDelayed(this, 1000);
        }
    };

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = new Prefs(this);
        FrameLayout root = new FrameLayout(this);
        bgView = new View(this);
        root.addView(bgView, new FrameLayout.LayoutParams(-1, -1));

        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setClipToPadding(false);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int p = Util.dp(this, 48);
        content.setPadding(p, Util.dp(this, 32), p, Util.dp(this, 48));
        scroll.addView(content, new ScrollView.LayoutParams(-1, -2));
        root.addView(scroll, new FrameLayout.LayoutParams(-1, -1));
        setContentView(root);
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
    }

    @Override protected void onResume() {
        super.onResume();
        lastRotate = System.currentTimeMillis();
        apps = AppRepo.load(this, false);
        AppRepo.ensureDefaultFavorites(this, AppRepo.load(this, true), prefs);
        applyBackground();
        buildContent();
        handler.removeCallbacks(ticker);
        handler.post(ticker);
    }

    @Override protected void onPause() {
        super.onPause();
        handler.removeCallbacks(ticker);
    }

    private void applyBackground() {
        int idx = prefs.background();
        if (idx == shownBg) return;
        Drawable next = Backgrounds.make(this, idx);
        Drawable prev = bgView.getBackground();
        if (prev != null && shownBg != -1) {
            TransitionDrawable td = new TransitionDrawable(new Drawable[]{prev, next});
            bgView.setBackground(td);
            td.startTransition(1500);
        } else {
            bgView.setBackground(next);
        }
        shownBg = idx;
    }

    private void updateClock() {
        String pattern = prefs.clock24() ? (prefs.seconds() ? "HH:mm:ss" : "HH:mm")
                : (prefs.seconds() ? "h:mm:ss a" : "h:mm a");
        Locale nl = new Locale("nl", "NL");
        Date now = new Date();
        clock.setText(new SimpleDateFormat(pattern, nl).format(now));
        String d = new SimpleDateFormat("EEEE d MMMM yyyy", nl).format(now);
        date.setText(d.substring(0, 1).toUpperCase(nl) + d.substring(1));
    }

    private void buildContent() {
        content.removeAllViews();
        int glass = prefs.glass();

        // Bovenste rij: klok + datum links, knoppen rechts
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        clock = new TextView(this);
        clock.setTextColor(0xFFFFFFFF);
        clock.setTextSize(64);
        clock.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        clock.setShadowLayer(12, 0, 2, 0x88000000);
        date = new TextView(this);
        date.setTextColor(0xCCFFFFFF);
        date.setTextSize(20);
        left.addView(clock);
        left.addView(date);
        top.addView(left, new LinearLayout.LayoutParams(0, -2, 1f));

        GlassButton assistant = new GlassButton(this, "Assistent", glass);
        assistant.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { openAssistant(); }
        });
        GlassButton settings = new GlassButton(this, "Instellingen", glass);
        settings.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { startActivity(new Intent(MainActivity.this, SettingsActivity.class)); }
        });
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-2, -2);
        bp.leftMargin = Util.dp(this, 16);
        top.addView(assistant, bp);
        top.addView(settings, bp);
        content.addView(top);
        updateClock();

        // Favorieten
        List<AppInfo> favs = new ArrayList<>();
        for (String pkg : prefs.favorites()) {
            AppInfo a = AppRepo.find(apps, pkg);
            if (a != null) favs.add(a);
        }
        addSection("Favorieten");
        if (favs.isEmpty()) {
            addHint("Nog geen favorieten. Houd Selecteer ingedrukt (of druk op Menu) op een app om hem toe te voegen.");
        } else {
            content.addView(rowOf(favs, true));
        }

        // Recent (alleen apps die via NOVA zijn gestart)
        List<AppInfo> recent = new ArrayList<>();
        for (String pkg : prefs.recent()) {
            AppInfo a = AppRepo.find(apps, pkg);
            if (a != null) recent.add(a);
        }
        if (!recent.isEmpty()) {
            addSection("Recent gebruikt");
            content.addView(rowOf(recent, false));
        }

        // Alle apps
        addSection("Alle apps");
        for (int i = 0; i < apps.size(); i += COLUMNS) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setClipChildren(false);
            for (int j = i; j < Math.min(i + COLUMNS, apps.size()); j++) row.addView(tile(apps.get(j), false), tileParams());
            LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-2, -2);
            rp.bottomMargin = Util.dp(this, 8);
            content.addView(row, rp);
        }
        content.setClipChildren(false);

        View first = firstTile(content);
        if (first != null) first.requestFocus();
    }

    private View firstTile(ViewGroup g) {
        for (int i = 0; i < g.getChildCount(); i++) {
            View v = g.getChildAt(i);
            if (v instanceof GlassTile) return v;
            if (v instanceof ViewGroup) {
                View r = firstTile((ViewGroup) v);
                if (r != null) return r;
            }
        }
        return null;
    }

    private void addSection(String title) {
        TextView t = new TextView(this);
        t.setText(title);
        t.setTextColor(0xFFFFFFFF);
        t.setTextSize(22);
        t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.topMargin = Util.dp(this, 28);
        lp.bottomMargin = Util.dp(this, 12);
        content.addView(t, lp);
    }

    private void addHint(String s) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextColor(0xAAFFFFFF);
        t.setTextSize(16);
        content.addView(t);
    }

    private HorizontalScrollView rowOf(List<AppInfo> list, boolean isFavRow) {
        HorizontalScrollView hs = new HorizontalScrollView(this);
        hs.setHorizontalScrollBarEnabled(false);
        hs.setClipToPadding(false);
        hs.setClipChildren(false);
        int pad = Util.dp(this, 10);
        hs.setPadding(pad, pad, pad, pad);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setClipChildren(false);
        for (AppInfo a : list) row.addView(tile(a, isFavRow), tileParams());
        hs.addView(row);
        return hs;
    }

    private LinearLayout.LayoutParams tileParams() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(Util.dp(this, 150), Util.dp(this, 150));
        int m = Util.dp(this, 8);
        lp.setMargins(m, m, m, m);
        return lp;
    }

    private GlassTile tile(final AppInfo app, final boolean inFavRow) {
        GlassTile t = new GlassTile(this, app, prefs.glass());
        t.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (!AppRepo.launch(MainActivity.this, app.pkg))
                    Toast.makeText(MainActivity.this, "Kan " + app.label + " niet openen", Toast.LENGTH_SHORT).show();
            }
        });
        t.setOnLongClickListener(new View.OnLongClickListener() {
            @Override public boolean onLongClick(View v) { showMenu(app); return true; }
        });
        return t;
    }

    private void showMenu(final AppInfo app) {
        final List<String> favs = prefs.favorites();
        final boolean isFav = favs.contains(app.pkg);
        final List<String> labels = new ArrayList<>();
        final List<Integer> actions = new ArrayList<>(); // 0 toggle, 1 links, 2 rechts
        labels.add(isFav ? "Verwijderen uit favorieten" : "Toevoegen aan favorieten");
        actions.add(0);
        if (isFav) {
            labels.add("Naar links verplaatsen"); actions.add(1);
            labels.add("Naar rechts verplaatsen"); actions.add(2);
        }
        new AlertDialog.Builder(this, AlertDialog.THEME_DEVICE_DEFAULT_DARK)
                .setTitle(app.label)
                .setItems(labels.toArray(new String[0]), new android.content.DialogInterface.OnClickListener() {
                    @Override public void onClick(android.content.DialogInterface d, int which) {
                        int act = actions.get(which);
                        int pos = favs.indexOf(app.pkg);
                        if (act == 0) {
                            if (isFav) favs.remove(app.pkg); else favs.add(app.pkg);
                        } else if (act == 1 && pos > 0) {
                            favs.remove(pos); favs.add(pos - 1, app.pkg);
                        } else if (act == 2 && pos >= 0 && pos < favs.size() - 1) {
                            favs.remove(pos); favs.add(pos + 1, app.pkg);
                        }
                        prefs.setFavorites(favs);
                        buildContent();
                        refocus(app.pkg);
                    }
                }).show();
    }

    private void refocus(String pkg) {
        View v = content.findViewWithTag(pkg);
        if (v != null) v.requestFocus();
    }

    private void openAssistant() {
        startActivity(new Intent(this, AssistantActivity.class));
    }

    @Override public boolean onKeyDown(int keyCode, KeyEvent e) {
        View f = getCurrentFocus();
        if (keyCode == KeyEvent.KEYCODE_MENU) {
            if (f instanceof GlassTile) showMenu(((GlassTile) f).app);
            else startActivity(new Intent(this, SettingsActivity.class));
            return true;
        }
        // Op Fire OS 7 gaat de microfoonknop meestal naar Alexa; als hij toch bij NOVA aankomt, openen we de assistent.
        if (keyCode == KeyEvent.KEYCODE_SEARCH || keyCode == KeyEvent.KEYCODE_VOICE_ASSIST
                || keyCode == KeyEvent.KEYCODE_ASSIST) {
            openAssistant();
            return true;
        }
        return super.onKeyDown(keyCode, e);
    }

    @Override public void onBackPressed() {
        // Een launcher sluit zichzelf niet.
    }
}
