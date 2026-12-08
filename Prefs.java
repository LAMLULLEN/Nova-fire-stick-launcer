package nl.nova.launcher;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

/** Alle NOVA-instellingen op één plek. */
final class Prefs {
    static final int[] INTERVALS_MIN = {1, 5, 15, 30, 60};

    private final SharedPreferences sp;

    Prefs(Context c) {
        sp = c.getApplicationContext().getSharedPreferences("nova", Context.MODE_PRIVATE);
    }

    int background() { return sp.getInt("bg", 0); }
    void setBackground(int v) { sp.edit().putInt("bg", v).apply(); }

    boolean autoRotate() { return sp.getBoolean("auto", false); }
    void setAutoRotate(boolean v) { sp.edit().putBoolean("auto", v).apply(); }

    int intervalIndex() { return sp.getInt("interval", 1); }
    void setIntervalIndex(int v) { sp.edit().putInt("interval", v).apply(); }

    boolean clock24() { return sp.getBoolean("clock24", true); }
    void setClock24(boolean v) { sp.edit().putBoolean("clock24", v).apply(); }

    boolean seconds() { return sp.getBoolean("seconds", false); }
    void setSeconds(boolean v) { sp.edit().putBoolean("seconds", v).apply(); }

    /** Glasdoorzichtigheid in procenten (5..40). */
    int glass() { return sp.getInt("glass", 15); }
    void setGlass(int v) { sp.edit().putInt("glass", v).apply(); }

    String lang() { return sp.getString("lang", "nl-NL"); }
    void setLang(String v) { sp.edit().putString("lang", v).apply(); }

    boolean speak() { return sp.getBoolean("speak", true); }
    void setSpeak(boolean v) { sp.edit().putBoolean("speak", v).apply(); }

    boolean hasFavorites() { return sp.contains("favs"); }
    List<String> favorites() { return getList("favs"); }
    void setFavorites(List<String> l) { setList("favs", l); }

    List<String> hidden() { return getList("hidden"); }
    void setHidden(List<String> l) { setList("hidden", l); }

    List<String> recent() { return getList("recent"); }
    void pushRecent(String pkg) {
        List<String> l = recent();
        l.remove(pkg);
        l.add(0, pkg);
        while (l.size() > 8) l.remove(l.size() - 1);
        setList("recent", l);
    }

    private List<String> getList(String key) {
        List<String> out = new ArrayList<>();
        String s = sp.getString(key, "");
        if (s == null || s.isEmpty()) return out;
        for (String p : s.split(",")) if (!p.isEmpty()) out.add(p);
        return out;
    }

    private void setList(String key, List<String> l) {
        StringBuilder sb = new StringBuilder();
        for (String s : l) {
            if (sb.length() > 0) sb.append(',');
            sb.append(s);
        }
        sp.edit().putString(key, sb.toString()).apply();
    }
}
