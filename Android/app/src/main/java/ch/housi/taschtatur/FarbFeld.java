// Taschtatur v0.1.2.0 · Build 10 · 2026-12-01
package ch.housi.taschtatur;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.MotionEvent;
import android.view.View;

/** Farbwahl ohne Bibliothek: Feld fuer Saettigung/Helligkeit, darunter die Farbton-Leiste. */
public class FarbFeld extends View {

    public interface Ziel { void farbe(int c); }

    private final float dp;
    private final float[] hsv = {320, 0.8f, 1f};
    private Ziel ziel;
    private int ziehen = 0; // 1 = Feld, 2 = Leiste

    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint marke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF feld = new RectF();
    private final RectF leiste = new RectF();
    private Shader farbtonShader;

    public FarbFeld(Context c) {
        super(c);
        dp = c.getResources().getDisplayMetrics().density;
        marke.setStyle(Paint.Style.STROKE);
    }

    public void setZiel(Ziel z) { ziel = z; }

    public void setFarbe(int c) {
        Color.colorToHSV(c, hsv);
        invalidate();
    }

    public int getFarbe() { return Color.HSVToColor(hsv); }

    @Override
    protected void onMeasure(int w, int h) {
        int b = MeasureSpec.getSize(w);
        setMeasuredDimension(b, Math.round(b * 0.55f + 16 * dp + 30 * dp));
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        float fh = w * 0.55f;
        feld.set(0, 0, w, fh);
        leiste.set(0, fh + 16 * dp, w, fh + 16 * dp + 30 * dp);
        int[] t = new int[7];
        for (int i = 0; i < 7; i++) t[i] = Color.HSVToColor(new float[]{i * 60f, 1f, 1f});
        farbtonShader = new LinearGradient(leiste.left, 0, leiste.right, 0, t, null, Shader.TileMode.CLAMP);
    }

    @Override
    protected void onDraw(Canvas c) {
        float r = 12 * dp;
        int reinerTon = Color.HSVToColor(new float[]{hsv[0], 1f, 1f});
        p.setShader(new LinearGradient(feld.left, 0, feld.right, 0, Color.WHITE, reinerTon, Shader.TileMode.CLAMP));
        c.drawRoundRect(feld, r, r, p);
        p.setShader(new LinearGradient(0, feld.top, 0, feld.bottom, 0x00000000, 0xFF000000, Shader.TileMode.CLAMP));
        c.drawRoundRect(feld, r, r, p);
        p.setShader(farbtonShader);
        c.drawRoundRect(leiste, leiste.height() / 2f, leiste.height() / 2f, p);
        p.setShader(null);

        // Marken
        float mx = feld.left + hsv[1] * feld.width();
        float my = feld.top + (1 - hsv[2]) * feld.height();
        zeichneMarke(c, mx, my, 11 * dp, getFarbe());
        float lx = leiste.left + hsv[0] / 360f * leiste.width();
        zeichneMarke(c, lx, leiste.centerY(), 13 * dp, reinerTon);
    }

    private void zeichneMarke(Canvas c, float x, float y, float r, int farbe) {
        p.setColor(farbe);
        c.drawCircle(x, y, r, p);
        marke.setStrokeWidth(3 * dp);
        marke.setColor(Color.WHITE);
        c.drawCircle(x, y, r, marke);
        marke.setStrokeWidth(1 * dp);
        marke.setColor(0x99000000);
        c.drawCircle(x, y, r + 2 * dp, marke);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        float x = e.getX(), y = e.getY();
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                ziehen = y <= feld.bottom + 8 * dp ? 1 : 2;
                // fall through
            case MotionEvent.ACTION_MOVE:
                if (ziehen == 1) {
                    hsv[1] = klemme((x - feld.left) / feld.width());
                    hsv[2] = 1 - klemme((y - feld.top) / feld.height());
                } else if (ziehen == 2) {
                    hsv[0] = klemme((x - leiste.left) / leiste.width()) * 359.9f;
                }
                invalidate();
                if (ziel != null) ziel.farbe(getFarbe());
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                ziehen = 0;
                return true;
        }
        return true;
    }

    private static float klemme(float v) { return Math.max(0f, Math.min(1f, v)); }
}
