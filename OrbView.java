package nl.nova.launcher;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;

/** De AI-animatie: rustig bij stilte, pulserend bij luisteren, draaiend bij denken, snel bij spreken. */
final class OrbView extends View {
    static final int IDLE = 0, LISTENING = 1, THINKING = 2, SPEAKING = 3;

    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arc = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();
    private int state = IDLE;

    OrbView(Context c) {
        super(c);
        arc.setStyle(Paint.Style.STROKE);
        arc.setStrokeWidth(Util.dp(c, 5));
        arc.setStrokeCap(Paint.Cap.ROUND);
    }

    void setState(int s) { state = s; invalidate(); }

    private int color() {
        switch (state) {
            case LISTENING: return 0xFF7CE7FF;
            case THINKING: return 0xFFB59BFF;
            case SPEAKING: return 0xFFFF9BD0;
            default: return 0xFF9FB4FF;
        }
    }

    @Override protected void onDraw(Canvas c) {
        float t = (System.currentTimeMillis() % 100000) / 1000f;
        float cx = getWidth() / 2f, cy = getHeight() / 2f;
        float base = Math.min(cx, cy) * 0.55f;
        float speed = state == SPEAKING ? 7f : state == LISTENING ? 3.5f : 1.2f;
        float amp = state == IDLE ? 0.04f : state == THINKING ? 0.03f : 0.12f;
        float pulse = 1f + amp * (float) Math.sin(t * speed);
        int col = color();
        for (int i = 3; i >= 1; i--) {
            float r = base * pulse * (0.7f + 0.3f * i) * (1f + 0.05f * (float) Math.sin(t * speed + i));
            p.setShader(new RadialGradient(cx, cy, r,
                    new int[]{(col & 0x00FFFFFF) | 0xAA000000, (col & 0x00FFFFFF) | 0x22000000, 0x00000000},
                    new float[]{0.2f, 0.7f, 1f}, Shader.TileMode.CLAMP));
            c.drawCircle(cx, cy, r, p);
        }
        p.setShader(new RadialGradient(cx - base * 0.25f, cy - base * 0.3f, base * 0.9f,
                new int[]{0xFFFFFFFF, col, (col & 0x00FFFFFF) | 0x66000000}, null, Shader.TileMode.CLAMP));
        c.drawCircle(cx, cy, base * 0.55f * pulse, p);
        p.setShader(null);
        if (state == THINKING) {
            float r = base * 0.85f;
            oval.set(cx - r, cy - r, cx + r, cy + r);
            arc.setColor(0xCCFFFFFF);
            c.drawArc(oval, (t * 240f) % 360f, 90f, false, arc);
        }
        postInvalidateOnAnimation();
    }
}
