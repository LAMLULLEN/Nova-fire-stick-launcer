package nl.nova.launcher;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

/** Het "Liquid Glass"-materiaal van NOVA: doorzichtig vlak, glans bovenaan, lichte rand. */
final class GlassDrawable extends Drawable {
    static final int ACCENT = 0xFF7CE7FF;

    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shine = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint edge = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final float radius;
    private final float stroke;
    private final float strokeFocus;
    private int glassPct;
    private boolean focused;

    GlassDrawable(float radiusPx, float density, int glassPct) {
        this.radius = radiusPx;
        this.glassPct = glassPct;
        this.stroke = Math.max(1f, density);
        this.strokeFocus = 3f * density;
        edge.setStyle(Paint.Style.STROKE);
    }

    void setFocused(boolean f) {
        if (focused != f) {
            focused = f;
            invalidateSelf();
        }
    }

    @Override protected void onBoundsChange(android.graphics.Rect b) {
        shine.setShader(new LinearGradient(0, b.top, 0, b.top + b.height() * 0.6f,
                0x55FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
    }

    @Override public void draw(Canvas c) {
        rect.set(getBounds());
        rect.inset(strokeFocus, strokeFocus);
        int a = Math.min(255, Math.round(glassPct * 2.55f) + (focused ? 45 : 0));
        fill.setColor(Color.argb(a, 255, 255, 255));
        c.drawRoundRect(rect, radius, radius, fill);
        c.drawRoundRect(rect, radius, radius, shine);
        edge.setStrokeWidth(focused ? strokeFocus : stroke);
        edge.setColor(focused ? ACCENT : 0x66FFFFFF);
        c.drawRoundRect(rect, radius, radius, edge);
    }

    @Override public void setAlpha(int alpha) {}
    @Override public void setColorFilter(ColorFilter cf) {}
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
