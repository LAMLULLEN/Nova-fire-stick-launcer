package nl.nova.launcher;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Vindt automatisch alle geïnstalleerde (Fire TV-)apps en start ze. */
final class AppRepo {
    private AppRepo() {}

    // Bekende pakketnamen op Fire TV, gebruikt voor de eerste favorietenrij.
    private static final String[] DEFAULT_FAVORITES = {
            "com.amazon.firetv.youtube", "com.google.android.youtube.tv",
            "com.netflix.ninja", "com.disney.disneyplus",
            "com.amazon.avod", "com.amazon.avod.thirdpartyclient",
            "nl.rtl.videoland.v2", "com.spotify.tv.android"
    };

    static List<AppInfo> load(Context ctx, boolean includeHidden) {
        PackageManager pm = ctx.getPackageManager();
        Prefs prefs = new Prefs(ctx);
        List<String> hidden = prefs.hidden();
        Map<String, AppInfo> map = new LinkedHashMap<>();
        String[] cats = {Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER};
        for (String cat : cats) {
            Intent i = new Intent(Intent.ACTION_MAIN);
            i.addCategory(cat);
            for (ResolveInfo ri : pm.queryIntentActivities(i, 0)) {
                String pkg = ri.activityInfo.packageName;
                if (pkg.equals(ctx.getPackageName()) || map.containsKey(pkg)) continue;
                if (!includeHidden && hidden.contains(pkg)) continue;
                map.put(pkg, new AppInfo(String.valueOf(ri.loadLabel(pm)), pkg, ri.loadIcon(pm)));
            }
        }
        List<AppInfo> out = new ArrayList<>(map.values());
        Collections.sort(out, new Comparator<AppInfo>() {
            @Override public int compare(AppInfo a, AppInfo b) {
                return a.label.toLowerCase(Locale.getDefault()).compareTo(b.label.toLowerCase(Locale.getDefault()));
            }
        });
        return out;
    }

    /** Zet bij het eerste gebruik bekende streamingapps als favoriet. */
    static void ensureDefaultFavorites(Context ctx, List<AppInfo> apps, Prefs prefs) {
        if (prefs.hasFavorites()) return;
        List<String> favs = new ArrayList<>();
        for (String p : DEFAULT_FAVORITES)
            for (AppInfo a : apps) if (a.pkg.equals(p) && !favs.contains(p)) favs.add(p);
        prefs.setFavorites(favs);
    }

    static AppInfo find(List<AppInfo> apps, String pkg) {
        for (AppInfo a : apps) if (a.pkg.equals(pkg)) return a;
        return null;
    }

    static boolean launch(Context ctx, String pkg) {
        PackageManager pm = ctx.getPackageManager();
        Intent i = pm.getLeanbackLaunchIntentForPackage(pkg);
        if (i == null) i = pm.getLaunchIntentForPackage(pkg);
        if (i == null) return false;
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            ctx.startActivity(i);
            new Prefs(ctx).pushRecent(pkg);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
