// Taschtatur v0.1.6.0 · Build 16 · 2026-12-01
package ch.housi.taschtatur;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.view.View;

/**
 * Schriftzug TASCHTATUR (Hypik, aus Icons\Taschtatur.svg) in Neon-Pink mit Leuchten.
 * Das Leuchten entsteht aus der weichgezeichneten Form des Schriftzugs (extractAlpha + BlurMaskFilter).
 */
public class Schriftzug extends View {

    private final float dp;
    private final int farbe;
    private final Drawable form;
    private Bitmap bild, schein;
    private final int[] versatz = new int[2];
    private final Paint scheinPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bildPaint = new Paint(Paint.FILTER_BITMAP_FLAG);

    public Schriftzug(Context c, int farbe, float breiteDp) {
        super(c);
        dp = c.getResources().getDisplayMetrics().density;
        this.farbe = farbe;
        form = c.getResources().getDrawable(R.drawable.schriftzug, null).mutate();
        form.setTint(farbe);
        form.setTintMode(PorterDuff.Mode.SRC_IN);
        float hoehe = breiteDp * 7.40f / 104.52f;
        int pad = Math.round(10 * dp); // Platz fuer das Leuchten
        setPadding(pad, pad, pad, pad);
        setMinimumWidth(Math.round(breiteDp * dp) + 2 * pad);
        setMinimumHeight(Math.round(hoehe * dp) + 2 * pad);
        setContentDescription("Taschtatur");
    }

    @Override
    protected void onMeasure(int w, int h) {
        setMeasuredDimension(getSuggestedMinimumWidth(), getSuggestedMinimumHeight());
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        int bw = w - getPaddingLeft() - getPaddingRight(), bh = h - getPaddingTop() - getPaddingBottom();
        if (bw <= 0 || bh <= 0) return;
        bild = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888);
        form.setBounds(0, 0, bw, bh);
        form.draw(new Canvas(bild));
        Paint blur = new Paint();
        blur.setMaskFilter(new BlurMaskFilter(7 * dp, BlurMaskFilter.Blur.NORMAL));
        schein = bild.extractAlpha(blur, versatz);
        scheinPaint.setColor(farbe);
        scheinPaint.setAlpha(200);
    }

    @Override
    protected void onDraw(Canvas c) {
        if (bild == null) return;
        float x = getPaddingLeft(), y = getPaddingTop();
        c.drawBitmap(schein, x + versatz[0], y + versatz[1], scheinPaint);
        c.drawBitmap(bild, x, y, bildPaint);
    }
}
