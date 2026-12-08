package nl.nova.launcher;

import android.graphics.drawable.Drawable;

final class AppInfo {
    final String label;
    final String pkg;
    final Drawable icon;

    AppInfo(String label, String pkg, Drawable icon) {
        this.label = label;
        this.pkg = pkg;
        this.icon = icon;
    }
}
