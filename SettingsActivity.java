package nl.nova.launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

public class SettingsActivity extends Activity {
    private Prefs prefs;
    private View bgView;

    private abstract class Item {
        final String title;
        Item(String t) { title = t; }
        abstract String value();
        abstract void change(int dir); // -1 links, +1 rechts / selecteren
    }

    private final class Row extends LinearLayout {
        final Item item;
        final TextView valueView;
        private final GlassDrawable glass;

        Row(Item it) {
            super(SettingsActivity.this);
            item = it;
            setOrientation(HORIZONTAL);
            setGravity(Gravity.CENTER_VERTICAL);
            setFocusable(true);
            setClickable(true);
            glass = new GlassDrawable(Util.dp(getContext(), 22), getResources().getDisplayMetrics().density, prefs.glass());
            setBackground(glass);
            int h = Util.dp(getContext(), 28), v = Util.dp(getContext(), 18);
            setPadding(h, v, h, v);
            TextView t = new TextView(getContext());
            t.setText(it.title);
            t.setTextColor(0xFFFFFFFF);
            t.setTextSize(20);
            addView(t, new LayoutParams(0, -2, 1f));
            valueView = new TextView(getContext());
            valueView.setTextColor(GlassDrawable.ACCENT);
            valueView.setTextSize(20);
            addView(valueView);
            refresh();
            setOnClickListener(new OnClickListener() {
                @Override public void onClick(View view) { item.change(1); refresh(); }
            });
        }

        void refresh() { valueView.setText(item.value()); }

        @Override protected void onFocusChanged(boolean gained, int d, android.graphics.Rect r) {
            super.onFocusChanged(gained, d, r);
            glass.setFocused(gained);
        }
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = new Prefs(this);
        FrameLayout root = new FrameLayout(this);
        bgView = new View(this);
        root.addView(bgView, new FrameLayout.LayoutParams(-1, -1));
        bgView.setBackground(Backgrounds.make(this, prefs.background()));

        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        int pad = Util.dp(this, 32);
        col.setPadding(pad, pad, pad, pad);
        scroll.addView(col, new FrameLayout.LayoutParams(Util.dp(this, 820), -2));
        FrameLayout.LayoutParams sp = new FrameLayout.LayoutParams(Util.dp(this, 820) + 2 * pad, -1, Gravity.CENTER_HORIZONTAL);
        root.addView(scroll, sp);
        setContentView(root);

        TextView title = new TextView(this);
        title.setText("Instellingen");
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(36);
        title.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        col.addView(title);
        TextView hint = new TextView(this);
        hint.setText("Links/rechts wijzigt een waarde. Selecteer schakelt of opent. Terug sluit.");
        hint.setTextColor(0x99FFFFFF);
        hint.setTextSize(15);
        col.addView(hint);

        List<Item> items = new ArrayList<>();
        items.add(new Item("Achtergrond") {
            String value() { return Backgrounds.NAMES[prefs.background()]; }
            void change(int d) {
                int n = Backgrounds.NAMES.length;
                prefs.setBackground((prefs.background() + d + n) % n);
                bgView.setBackground(Backgrounds.make(SettingsActivity.this, prefs.background()));
            }
        });
        items.add(new Item("Automatisch achtergrond wisselen") {
            String value() { return prefs.autoRotate() ? "Aan" : "Uit"; }
            void change(int d) { prefs.setAutoRotate(!prefs.autoRotate()); }
        });
        items.add(new Item("Wisselen elke") {
            String value() { return Prefs.INTERVALS_MIN[prefs.intervalIndex()] + " min"; }
            void change(int d) {
                int n = Prefs.INTERVALS_MIN.length;
                prefs.setIntervalIndex((prefs.intervalIndex() + d + n) % n);
            }
        });
        items.add(new Item("Klok") {
            String value() { return prefs.clock24() ? "24-uurs" : "12-uurs"; }
            void change(int d) { prefs.setClock24(!prefs.clock24()); }
        });
        items.add(new Item("Seconden tonen") {
            String value() { return prefs.seconds() ? "Aan" : "Uit"; }
            void change(int d) { prefs.setSeconds(!prefs.seconds()); }
        });
        items.add(new Item("Glas-intensiteit") {
            String value() { return prefs.glass() + "%"; }
            void change(int d) {
                int v = prefs.glass() + 5 * d;
                if (v > 40) v = 5;
                if (v < 5) v = 40;
                prefs.setGlass(v);
            }
        });
        items.add(new Item("Favorieten aanpassen") {
            String value() { return prefs.favorites().size() + " apps  >"; }
            void change(int d) { pickApps("Favorieten", true); }
        });
        items.add(new Item("Apps verbergen") {
            String value() { return prefs.hidden().size() + " verborgen  >"; }
            void change(int d) { pickApps("Apps verbergen", false); }
        });
        items.add(new Item("Assistent: taal") {
            String value() { return prefs.lang().startsWith("nl") ? "Nederlands" : "English"; }
            void change(int d) { prefs.setLang(prefs.lang().startsWith("nl") ? "en-US" : "nl-NL"); }
        });
        items.add(new Item("Assistent: antwoorden uitspreken") {
            String value() { return prefs.speak() ? "Aan" : "Uit"; }
            void change(int d) { prefs.setSpeak(!prefs.speak()); }
        });
        items.add(new Item("Over NOVA") {
            String value() { return "v0.1.0  >"; }
            void change(int d) {
                new AlertDialog.Builder(SettingsActivity.this, AlertDialog.THEME_DEVICE_DEFAULT_DARK)
                        .setTitle("NOVA 0.1.0")
                        .setMessage("NOVA bevat geen reclame.\n\nNOVA draait als gewone app op je Fire TV Stick. "
                                + "Fire OS 7 staat niet toe dat een gewone app de Alexa-knop of de Home-knop overneemt; "
                                + "open NOVA via Apps of via een afstandsbediening-shortcut (zie handleiding).")
                        .setPositiveButton("OK", null).show();
            }
        });

        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, -2);
        rp.topMargin = Util.dp(this, 10);
        boolean first = true;
        for (Item it : items) {
            Row r = new Row(it);
            col.addView(r, rp);
            if (first) { r.requestFocus(); first = false; }
        }
    }

    @Override public boolean dispatchKeyEvent(KeyEvent e) {
        if (e.getAction() == KeyEvent.ACTION_DOWN) {
            int k = e.getKeyCode();
            View f = getCurrentFocus();
            if (f instanceof Row && (k == KeyEvent.KEYCODE_DPAD_LEFT || k == KeyEvent.KEYCODE_DPAD_RIGHT)) {
                Row r = (Row) f;
                r.item.change(k == KeyEvent.KEYCODE_DPAD_LEFT ? -1 : 1);
                r.refresh();
                return true;
            }
        }
        return super.dispatchKeyEvent(e);
    }

    private void pickApps(final String title, final boolean favorites) {
        final List<AppInfo> all = AppRepo.load(this, true);
        final List<String> chosen = favorites ? prefs.favorites() : prefs.hidden();
        String[] names = new String[all.size()];
        boolean[] checked = new boolean[all.size()];
        for (int i = 0; i < all.size(); i++) {
            names[i] = all.get(i).label;
            checked[i] = chosen.contains(all.get(i).pkg);
        }
        new AlertDialog.Builder(this, AlertDialog.THEME_DEVICE_DEFAULT_DARK)
                .setTitle(title)
                .setMultiChoiceItems(names, checked, new DialogInterface.OnMultiChoiceClickListener() {
                    @Override public void onClick(DialogInterface d, int which, boolean on) {
                        String pkg = all.get(which).pkg;
                        if (on && !chosen.contains(pkg)) chosen.add(pkg);
                        if (!on) chosen.remove(pkg);
                    }
                })
                .setPositiveButton("Klaar", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        if (favorites) prefs.setFavorites(chosen); else prefs.setHidden(chosen);
                        recreate();
                    }
                })
                .setNegativeButton("Annuleren", null)
                .show();
    }
}
