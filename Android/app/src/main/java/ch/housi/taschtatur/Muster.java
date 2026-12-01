// Taschtatur v0.1.2.0 · Build 10 · 2026-12-01
package ch.housi.taschtatur;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;

/**
 * Farbmuster: zeigt eine Farbe oder einen Verlauf als glaenzende Flaeche.
 * Mit Akzent und Tastenfarbe zeigt es eine Mini-Tastatur (fuer Vorlagen).
 * Gewaehlt = weisser Rand. Klick-Rueckmeldung (P21): Rand in Akzentfarbe, Inhalt 1 px tiefer.
 */
public class Muster extends View {

    private final float dp;
    private int[] farben;
    private int[] akzent;      // optional: Mini-Tastatur
    private int taste;
    private boolean gewaehlt;
    private float radiusDp = 10;
    private int hoeheDp = 40;

    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rand = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();
    private final RectF k = new RectF();

    public Muster(Context c, int[] farben) {
        super(c);
        dp = c.getResources().getDisplayMetrics().density;
        this.farben = farben;
        rand.setStyle(Paint.Style.STROKE);
        setClickable(true);
    }

    public Muster hoehe(int dpWert) { hoeheDp = dpWert; requestLayout(); return this; }

    public Muster radius(float dpWert) { radiusDp = dpWert; invalidate(); return this; }

    public void setFarben(int[] f) { farben = f; invalidate(); }

    public void setMiniTastatur(int[] akzent, int taste) { this.akzent = akzent; this.taste = taste; invalidate(); }

    public void setGewaehlt(boolean g) { gewaehlt = g; invalidate(); }

    @Override
    protected void onMeasure(int w, int h) {
        int b = MeasureSpec.getMode(w) == MeasureSpec.UNSPECIFIED ? Math.round(hoeheDp * dp) : MeasureSpec.getSize(w);
        setMeasuredDimension(b, Math.round(hoeheDp * dp));
    }

    @Override
    protected void drawableStateChanged() {
        super.drawableStateChanged();
        invalidate();
    }

    private Shader verlauf(int[] f, float x0, float x1) {
        return f.length < 2 ? null : new LinearGradient(x0, 0, x1, 0, f, null, Shader.TileMode.CLAMP);
    }

    @Override
    protected void onDraw(Canvas c) {
        float rad = radiusDp * dp;
        float sw = 2 * dp;
        r.set(sw, sw, getWidth() - sw, getHeight() - sw);
        if (isPressed()) c.translate(0, 1);

        p.setShader(verlauf(farben, r.left, r.right));
        if (farben.length < 2) p.setColor(farben[0]); else p.setColor(Color.WHITE);
        c.drawRoundRect(r, rad, rad, p);

        if (akzent != null) {
            // Mini-Tastatur: 2 Reihen kleine Tasten im Akzent-Rand
            Paint t = new Paint(Paint.ANTI_ALIAS_FLAG);
            Paint s = new Paint(Paint.ANTI_ALIAS_FLAG);
            s.setStyle(Paint.Style.STROKE);
            s.setStrokeWidth(1.2f * dp);
            s.setShader(verlauf(akzent, r.left, r.right));
            if (akzent.length < 2) s.setColor(akzent[0]); else s.setColor(Color.WHITE);
            t.setColor(taste);
            int n = 5;
            float pad = 8 * dp, gap = 4 * dp;
            float kw = (r.width() - 2 * pad - (n - 1) * gap) / n;
            float kh = (r.height() - 2 * pad - gap) / 2f;
            for (int reihe = 0; reihe < 2; reihe++) {
                for (int i = 0; i < n; i++) {
                    float x = r.left + pad + i * (kw + gap);
                    float y = r.top + pad + reihe * (kh + gap);
                    k.set(x, y, x + kw, y + kh);
                    c.drawRoundRect(k, 3 * dp, 3 * dp, t);
                    c.drawRoundRect(k, 3 * dp, 3 * dp, s);
                }
            }
        }

        // Glanz: Spiegelung oben
        p.setShader(new LinearGradient(0, r.top, 0, r.top + r.height() * 0.5f, 0x40FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
        c.drawRoundRect(r, rad, rad, p);

        rand.setStrokeWidth(sw);
        rand.setColor(isPressed() ? GlanzKnopf.AKZENT : (gewaehlt ? Color.WHITE : 0x40FFFFFF));
        c.drawRoundRect(r, rad, rad, rand);
    }
}
