// Taschtatur v0.1.1.2 · Build 9 · 2026-12-01
package ch.housi.taschtatur;

import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.View;

/**
 * Glanz-Flaeche nach Regelwerk P20/P28, wie in Lyricster und auf der MainPage:
 *  - dunkle Glasflaeche, getoent mit der Funktionsfarbe (bzw. volle Farbe bei "voll")
 *  - Spiegelung: weisser Verlauf in der oberen Haelfte, helle Innenkante oben
 *  - Lichtstreifen: schmal, geneigt, am BILDSCHIRM fixiert (wie background-attachment: fixed).
 *    Darum zieht ein einziger Streifen gemeinsam ueber alle Flaechen, alle im gleichen 7-s-Takt.
 *  - bei "weniger Bewegung" (Animationen aus) kein Streifen
 */
public class Glanz extends Drawable {

    public static final int KNOPF = 0, KARTE = 1, VOLL = 2;

    private static final long TAKT_MS = 7000;      // wie CSS-Animation "shine"
    private static final float LAUF = 0.6f;         // 0–60 % Lauf, danach Pause
    private static final float NEIGUNG = -0.58f;     // ca. 30 Grad, wie linear-gradient(120deg …)

    private final View host;
    private final int art;
    private final float dp;
    private int farbe;
    private float radius;
    private boolean gedrueckt;
    private int randFarbeGedrueckt = GlanzKnopf.AKZENT;

    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint spiegel = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint kante = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rand = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint streifen = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint leiste = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();
    private final Path clip = new Path();
    private final int[] lage = new int[2];
    private float letzteHoehe = -1;

    public Glanz(View host, int art, int farbe, float radiusDp) {
        this.host = host;
        this.art = art;
        this.farbe = farbe;
        dp = host.getResources().getDisplayMetrics().density;
        radius = radiusDp * dp;
        rand.setStyle(Paint.Style.STROKE);
        kante.setStyle(Paint.Style.STROKE);
        kante.setStrokeWidth(Math.max(1f, dp));
    }

    public void setFarbe(int f) { farbe = f; letzteHoehe = -1; invalidateSelf(); }

    public void setGedrueckt(boolean g) { gedrueckt = g; invalidateSelf(); }

    public void setRandGedrueckt(int f) { randFarbeGedrueckt = f; }

    static int mische(int a, int b, float t) {
        return Color.rgb(
                Math.round(Color.red(a) + (Color.red(b) - Color.red(a)) * t),
                Math.round(Color.green(a) + (Color.green(b) - Color.green(a)) * t),
                Math.round(Color.blue(a) + (Color.blue(b) - Color.blue(a)) * t));
    }

    static int alpha(int c, float a) { return (c & 0x00FFFFFF) | (Math.round(a * 255) << 24); }

    @Override
    public void draw(Canvas c) {
        float sw = art == KARTE ? Math.max(1f, dp) : 2 * dp;
        r.set(getBounds());
        r.inset(sw / 2f, sw / 2f);
        float w = r.width(), h = r.height();
        if (w <= 0 || h <= 0) return;

        // Shader nur neu bauen, wenn sich die Groesse aendert
        if (h != letzteHoehe) {
            letzteHoehe = h;
            if (art == VOLL) {
                fill.setShader(new LinearGradient(0, r.top, 0, r.bottom,
                        mische(farbe, Color.WHITE, 0.08f), mische(farbe, Color.BLACK, 0.12f), Shader.TileMode.CLAMP));
            } else if (art == KARTE) {
                fill.setShader(new LinearGradient(r.left, r.top, r.left + w * 0.6f, r.top + h,
                        mische(Fenster.C_KARTE, farbe, 0.16f), Fenster.C_KARTE, Shader.TileMode.CLAMP));
            } else {
                fill.setShader(new LinearGradient(0, r.top, 0, r.bottom,
                        mische(0xFF14151B, farbe, 0.28f), 0xFF0D0E12, Shader.TileMode.CLAMP));
            }
            float sp = art == VOLL ? 0.38f : (art == KARTE ? 0.07f : 0.14f);
            spiegel.setShader(new LinearGradient(0, r.top, 0, r.top + h * (art == VOLL ? 0.55f : 0.48f),
                    alpha(Color.WHITE, sp), 0x00FFFFFF, Shader.TileMode.CLAMP));
            leiste.setShader(new LinearGradient(r.left, 0, r.right, 0,
                    farbe, mische(farbe, Color.WHITE, 0.65f), Shader.TileMode.CLAMP));
        }

        clip.reset();
        clip.addRoundRect(r, radius, radius, Path.Direction.CW);

        // 1. Glas
        c.drawRoundRect(r, radius, radius, fill);

        c.save();
        c.clipPath(clip);
        // 2. Akzentleiste oben (nur Karten, wie .card::before)
        if (art == KARTE) c.drawRect(r.left, r.top, r.right, r.top + 3 * dp, leiste);
        // 3. Spiegelung obere Haelfte
        c.drawRect(r, spiegel);
        // 4. Lichtstreifen, am Bildschirm fixiert
        if (ValueAnimator.areAnimatorsEnabled()) {
            long p = SystemClock.uptimeMillis() % TAKT_MS;
            if (p <= TAKT_MS * LAUF) {
                zeichneStreifen(c, h);
                host.postInvalidateOnAnimation();
            } else {
                host.postInvalidateDelayed(TAKT_MS - p); // Pause: erst zum naechsten Lauf wieder zeichnen
            }
        }
        c.restore();

        // 5. helle Innenkante oben
        if (art != KARTE) {
            kante.setColor(alpha(Color.WHITE, art == VOLL ? 0.35f : 0.12f));
            float k = sw + kante.getStrokeWidth();
            c.save();
            c.clipRect(r.left, r.top, r.right, r.top + radius);
            RectF in = new RectF(r.left + k / 2f, r.top + k / 2f, r.right - k / 2f, r.bottom - k / 2f);
            c.drawRoundRect(in, Math.max(0, radius - k / 2f), Math.max(0, radius - k / 2f), kante);
            c.restore();
        }

        // 6. Rand: Funktionsfarbe 55 %; gedrueckt Akzent bzw. weiss
        rand.setStrokeWidth(sw);
        if (gedrueckt) rand.setColor(randFarbeGedrueckt);
        else if (art == KARTE) rand.setColor(alpha(farbe, 0.35f));
        else if (art == VOLL) rand.setColor(alpha(Color.WHITE, 0.25f));
        else rand.setColor(alpha(farbe, 0.55f));
        c.drawRoundRect(r, radius, radius, rand);
    }

    private void zeichneStreifen(Canvas c, float h) {
        float t = (SystemClock.uptimeMillis() % TAKT_MS) / (float) TAKT_MS;
        int bw = host.getResources().getDisplayMetrics().widthPixels;
        int bh = host.getResources().getDisplayMetrics().heightPixels;
        float breite = 90 * dp;
        // Weg ueber den ganzen Bildschirm inkl. Neigung
        float start = -breite - Math.abs(NEIGUNG) * bh * 0.2f;
        float ende = bw + breite + Math.abs(NEIGUNG) * bh;
        float X = start + (t / LAUF) * (ende - start);

        host.getLocationOnScreen(lage);
        float links = lage[0];   // Hintergrund wird ohne Scroll-Versatz gezeichnet
        float oben = lage[1];
        float b = X - links + NEIGUNG * oben;    // Streifenmitte an lokaler y = 0
        float a = art == KARTE ? 0.10f : (art == VOLL ? 0.45f : 0.32f);
        streifen.setShader(new LinearGradient(b - breite / 2f, 0, b + breite / 2f, 0,
                new int[]{0x00FFFFFF, alpha(Color.WHITE, a), 0x00FFFFFF},
                new float[]{0.42f, 0.5f, 0.58f}, Shader.TileMode.CLAMP));
        c.save();
        c.skew(NEIGUNG, 0);
        c.drawRect(b - breite / 2f - Math.abs(NEIGUNG) * h, -h, b + breite / 2f + Math.abs(NEIGUNG) * h, 2 * h, streifen);
        c.restore();
    }

    @Override public void setAlpha(int alpha) { }

    @Override public void setColorFilter(ColorFilter cf) { }

    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
