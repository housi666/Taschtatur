// Taschtatur v0.1.1.2 · Build 9 · 2026-12-01
package ch.housi.taschtatur;

import android.content.Context;
import android.graphics.Canvas;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.TextView;

/**
 * Glaenzender Display-Knopf nach Regelwerk (P20, P21, P28), Glanz wie Lyricster/MainPage (siehe Glanz).
 * Klick-Rueckmeldung (P21): Rand und Text in Akzentfarbe, Text 1 px tiefer; ausgeloest beim Loslassen,
 * die Rueckmeldung bleibt danach noch kurz (180 ms) sichtbar.
 */
public class GlanzKnopf extends TextView {

    public static final int AKZENT = 0xFFFF2BD6;
    private static final long HIT_MS = 180;

    private final Glanz glanz;
    private boolean hit = false;
    private boolean warGedrueckt = false;
    private final Runnable hitAus = () -> { hit = false; aktualisiere(); };

    public GlanzKnopf(Context c, String text, int farbe) {
        this(c, text, farbe, Glanz.KNOPF);
    }

    public GlanzKnopf(Context c, String text, int farbe, int art) {
        super(c);
        float dp = c.getResources().getDisplayMetrics().density;
        setText(text);
        setGravity(Gravity.CENTER);
        normalText = art == Glanz.VOLL ? 0xFF0B0B10 : 0xFFE8E9EE;
        setTextColor(normalText);
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        try { setTypeface(c.getResources().getFont(R.font.inter_semibold)); } catch (Exception ignored) { }
        int p = Math.round(14 * dp);
        setPadding(p, p, p, p);
        setClickable(true);
        setFocusable(true);
        glanz = new Glanz(this, art, farbe, 12);
        setBackground(glanz);
    }

    public Glanz glanz() { return glanz; }

    @Override
    protected void onDraw(Canvas c) {
        c.save();
        if (isPressed() || hit) c.translate(0, 1); // Text 1 px nach unten
        super.onDraw(c);
        c.restore();
    }

    @Override
    protected void drawableStateChanged() {
        super.drawableStateChanged();
        boolean g = isPressed();
        if (warGedrueckt && !g) { // losgelassen: Rueckmeldung kurz halten
            hit = true;
            removeCallbacks(hitAus);
            postDelayed(hitAus, HIT_MS);
        }
        warGedrueckt = g;
        aktualisiere();
    }

    private int normalText = 0;

    private void aktualisiere() {
        boolean an = isPressed() || hit;
        if (normalText == 0) return; // noch im Konstruktor
        if (glanz != null) glanz.setGedrueckt(an);
        setTextColor(an ? AKZENT : normalText);
        invalidate();
    }

}
