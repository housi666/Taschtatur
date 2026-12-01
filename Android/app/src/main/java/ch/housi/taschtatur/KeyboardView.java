// Taschtatur v0.1.5.0 · Build 14 · 2026-12-01
package ch.housi.taschtatur;

import android.content.Context;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.SparseArray;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.widget.OverScroller;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Die Tastatur selbst: zeichnet alle Tasten auf eine Canvas und wertet die Beruehrungen aus.
 * Modi: Buchstaben (QWERTZ Deutsch Schweiz ohne ss), Symbolseiten 1/3 bis 3/3, Emoji.
 * Farben aus Design: Akzent und Hintergrund als Farbe oder Verlauf, auf Wunsch fliessend (Bewegung).
 * Wird auch als Live-Vorschau in der Einstellungs-App verwendet (dann ohne Listener).
 */
public class KeyboardView extends View {

    /** Rueckmeldungen an den Eingabedienst. */
    public interface Listener {
        void onText(String text);
        void onDelete();
        void onEnter();
        void onHinweis(String text);
        void onFeedback(int type);
        /** Werkzeugleiste und Pfeilreihe (K_KOPIEREN … K_RECHTS). */
        void onAktion(int type);
    }

    public static final int K_CHAR = 0, K_SHIFT = 1, K_DEL = 2, K_ENTER = 3, K_SPACE = 4, K_SYM = 5, K_EMOJI = 6,
            K_ABC = 7, K_SEITE = 8, K_TAB = 9, K_ZAHL = 10;
    // Werkzeugleiste
    public static final int K_KOPIEREN = 11, K_EINFUEGEN = 12, K_AUSSCHNEIDEN = 13, K_ALLES = 14, K_RUECK = 15,
            K_EINST = 16, K_PFEILREIHE = 17;
    // Pfeilreihe
    public static final int K_TABT = 18, K_HOCH = 19, K_RUNTER = 20, K_LINKS = 21, K_RECHTS = 22;

    private static final float LEISTE_DP = 44f;
    private static final float PFEIL_DP = 40f;
    private static final float EMOJI_GROSS = 1.85f;  // ganz aufgeklappt: so viel hoeher

    public static final int M_ABC = 0, M_SYM1 = 1, M_SYM2 = 2, M_SYM3 = 3, M_EMOJI = 4, M_ZAHL = 5;

    static final class Key {
        int type;
        String label;      // Kleinbuchstabe bzw. Beschriftung
        String[] alts;     // Langdruck-Zeichen, null = keine
        float units;       // Breite in Rastereinheiten
        boolean zahl;      // Zahlenblock (etwas andere Flaeche)
        int altSpalten;    // Langdruck-Raster: Spalten je Reihe (0 = eine Reihe)
        int wert;          // Reiter-Nummer bei K_TAB
        final RectF r = new RectF();
    }

    private static final class Ptr {
        Key key;
        boolean done;      // bereits ausgeloest
    }

    private static final float UNITS = 11f;
    private static final float ROW_DP = 52f;
    private static final int ROWS = 5;
    private static final long LONG_MS = 350;
    private static final long REPEAT_START_MS = 400;
    private static final long REPEAT_MS = 55;
    private static final long DOUBLE_TAP_MS = 350;
    private static final long BILD_MS = 33;          // Bewegung: ca. 30 Bilder/s (schont den Akku)
    private static final int EMOJI_SPALTEN = 8;

    // Symbolseite 3/3: Unterkategorien (Reiter)
    private static final String[] S3_REITER = {"Σ", "❖", "$", "Xₙ", "Ñ", "Ⓝ"};
    private static final int S3_AKZENTE = 4;
    // Name in der Leertaste je Reiter (alte Tastatur: «ALLE» bei Σ)
    private static final String[] S3_NAMEN = {"ALLE", "Formen", "Währung", "Hoch / tief", "Akzente", "Eingekreist"};
    private static final String[] S3_INHALT = {
            "0 1 2 3 4 5 6 7 8 9 ½ ⅓ ⅔ ¼ ¾ ⅕ ⅖ ⅗ ⅘ ⅙ ⅚ ⅐ ⅛ ⅜ ⅝ ⅞ ⅑ ⅒ ° ′ ″ + - * / % ‰ ( ) =",
            "■ □ ▪ ▫ ▲ △ ▼ ▽ ◆ ◇ ❖ ● ○ ◉ ◎ ◐ ◑ ★ ☆ ✦ ✧ ♠ ♣ ♥ ♦ ♤ ♧ ♡ ♢ ♪ ♫ ☼ ☾",
            "$ € £ ¥ ¢ ₣ ₤ ₧ ₨ ₩ ₪ ₫ ₭ ₮ ₱ ₲ ₴ ₵ ₸ ₹ ₺ ₼ ₽ ₾ ₿ ฿ ¤ ₡ ₦ ₳ ₠ ₥ ₯",
            "⁰ ¹ ² ³ ⁴ ⁵ ⁶ ⁷ ⁸ ⁹ ⁿ ₀ ₁ ₂ ₃ ₄ ₅ ₆ ₇ ₈ ₉ ₙ ⁺ ⁻ ⁼ ⁽ ⁾ ₊ ₋ ₌ ₍ ₎ ˣ",
            "à á â ã ä å æ ç è é ê ë ì í î ï ñ ò ó ô õ ø œ ù ú û ý ÿ š ž đ ð þ",
            "① ② ③ ④ ⑤ ⑥ ⑦ ⑧ ⑨ ⑩ ⓪ Ⓐ Ⓑ Ⓒ Ⓓ Ⓔ Ⓕ Ⓖ Ⓗ Ⓘ Ⓙ Ⓚ Ⓛ Ⓜ Ⓝ Ⓞ Ⓟ Ⓠ Ⓡ Ⓢ Ⓣ Ⓤ Ⓥ Ⓦ Ⓧ Ⓨ Ⓩ",
    };

    @SuppressWarnings("unchecked")
    private final List<Key[]>[] layouts = new List[6];
    private List<Key[]> rows;
    private final List<Key[]> alle = new ArrayList<>(); // Werkzeugleiste + Pfeilreihe + aktuelles Layout
    private Key[] werkzeug;
    private Key[] pfeile;
    private boolean pfeilreihe = true;
    private boolean emojiGross = false;
    private boolean tastenVorschau = true; // gedrueckte Taste gross ueber dem Finger anzeigen
    private int modus = M_ABC;
    private int s3Reiter = 0;

    private final SparseArray<Ptr> ptrs = new SparseArray<>();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final float dp;

    // ---- Design ----
    private Design design = Design.standard();
    private int cTaste, cTasteFn, cTasteDown, cPopup, cDunkel;
    private Shader akzentShader, bgShader;
    private final Matrix verschiebung = new Matrix();

    private final Paint bg = new Paint();
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint icon = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint akzentFill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint emojiPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final Path tastenRaender = new Path();
    private final RectF tmp = new RectF();
    private final Runnable naechstesBild = this::invalidate;

    private Listener listener;

    // Umschalttaste: 0 = aus, 1 = naechster Buchstabe gross, 2 = Feststelltaste
    private int shift = 0;
    private boolean shiftManual = false;
    private long lastShiftTap = 0;

    // Enter-Beschriftung (null = Pfeilsymbol)
    private String enterLabel = null;

    // Langdruck-Popup
    private Key popupKey = null;
    private int popupPtrId = -1;
    private String[] popupAlts = null;
    private final RectF popupRect = new RectF();
    private float popupCellW, popupCellH;
    private int popupSpalten = 1, popupReihen = 1;
    private int popupSel = 0;

    private int longPressPtrId = -1;
    private int repeatPtrId = -1;
    private Key repeatKey = null;

    // ---- Emoji ----
    private final RectF emojiLeiste = new RectF();
    private final RectF emojiRaster = new RectF();
    private int emojiKat = 1;
    private String[] emojiListe = new String[0];
    private float emojiScroll = 0;
    private float emojiZelleH;
    private final OverScroller scroller;
    private VelocityTracker vt;
    private final int slop;
    private int emojiPtr = -1;
    private boolean eInLeiste, eScrollt;
    private float eStartX, eStartY, eLetzteY;
    private int eGedrueckt = -1;
    private boolean eLangErledigt = false;
    private java.util.Set<String> favoriten = new java.util.HashSet<>();
    private final Runnable emojiLang = new Runnable() {
        @Override public void run() { emojiFavorit(); }
    };

    private final Runnable longPress = new Runnable() {
        @Override public void run() { openPopup(); }
    };
    private final Runnable repeat = new Runnable() {
        @Override public void run() {
            if (repeatPtrId < 0 || repeatKey == null) return;
            if (listener != null) {
                if (repeatKey.type == K_DEL) listener.onDelete(); else listener.onAktion(repeatKey.type);
                listener.onFeedback(repeatKey.type);
            }
            handler.postDelayed(this, repeatKey.type == K_DEL ? REPEAT_MS : REPEAT_MS + 25);
        }
    };

    public KeyboardView(Context c) {
        super(c);
        dp = c.getResources().getDisplayMetrics().density;
        scroller = new OverScroller(c);
        slop = ViewConfiguration.get(c).getScaledTouchSlop();
        Typeface tf;
        try {
            tf = c.getResources().getFont(R.font.inter_semibold);
        } catch (Exception e) {
            tf = Typeface.DEFAULT_BOLD;
        }
        text.setTypeface(tf);
        text.setTextAlign(Paint.Align.CENTER);
        hint.setTypeface(tf);
        hint.setTextAlign(Paint.Align.CENTER);
        emojiPaint.setTextAlign(Paint.Align.CENTER);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(1.4f * dp);
        glow.setStyle(Paint.Style.STROKE);
        glow.setStrokeWidth(3f * dp);
        icon.setStrokeJoin(Paint.Join.ROUND);
        icon.setStrokeCap(Paint.Cap.ROUND);
        buildLayouts();
        // Werkzeugleiste wie die alte Tastatur: Kopieren, Einfuegen, Ausschneiden, Alles markieren,
        // Rueckgaengig, Einstellungen, ^ (Pfeilreihe ein/aus)
        werkzeug = new Key[]{fn(K_KOPIEREN, "", 1), fn(K_EINFUEGEN, "", 1), fn(K_AUSSCHNEIDEN, "", 1),
                fn(K_ALLES, "", 1), fn(K_RUECK, "", 1), fn(K_EINST, "", 1), fn(K_PFEILREIHE, "", 1)};
        pfeile = new Key[]{fn(K_TABT, "", 1), fn(K_HOCH, "", 1), fn(K_RUNTER, "", 1), fn(K_LINKS, "", 1),
                fn(K_RECHTS, "", 1)};
        pfeilreihe = Prefs.get(c).getBoolean(Prefs.PFEILREIHE, true);
        rows = layouts[M_ABC];
        setDesign(Design.standard());
    }

    public void setListener(Listener l) { listener = l; }

    // ------------------------------------------------------------------ Design

    public void setDesign(Design d) {
        design = d;
        cTaste = d.taste;
        cTasteFn = Glanz.mische(d.taste, Color.WHITE, 0.06f);
        cTasteDown = Glanz.mische(d.taste, d.akzent[0], 0.30f);
        cPopup = Glanz.mische(Design.mittel(d.hintergrund), Color.BLACK, 0.2f);
        cDunkel = Glanz.mische(Design.mittel(d.hintergrund), Color.BLACK, 0.5f);
        if (Build.VERSION.SDK_INT >= 28) {
            glow.setMaskFilter(d.leuchten ? new BlurMaskFilter(5f * dp, BlurMaskFilter.Blur.NORMAL) : null);
        }
        baueShader();
        invalidate();
    }

    public Design getDesign() { return design; }

    private void baueShader() {
        int w = getWidth(), h = getHeight();
        if (w == 0) w = getResources().getDisplayMetrics().widthPixels;
        if (h == 0) h = Math.round((ROW_DP * ROWS + 8) * dp);
        akzentShader = verlauf(design.akzent, 0, 0, w, 0);
        bgShader = verlauf(design.hintergrund, 0, 0, w, h);
        for (Paint p : new Paint[]{stroke, glow, text, hint, icon, akzentFill}) {
            p.setShader(akzentShader);
            if (akzentShader == null) p.setColor(design.akzent[0]);
            else p.setColor(Color.WHITE);
        }
        hint.setAlpha(150);
        bg.setShader(bgShader);
        if (bgShader == null) bg.setColor(design.hintergrund[0]);
        if (Build.VERSION.SDK_INT < 28) {
            stroke.setShadowLayer(design.leuchten ? 3.5f * dp : 0, 0, 0, design.akzent[0]);
        }
    }

    /** Verlauf, der sich nahtlos wiederholt (gespiegelt), damit die Bewegung keinen Sprung hat. */
    private static Shader verlauf(int[] f, float x0, float y0, float x1, float y1) {
        if (f.length < 2) return null;
        return new LinearGradient(x0, y0, x1, y1, f, null, Shader.TileMode.MIRROR);
    }

    // ------------------------------------------------------------------ Layouts

    private void buildLayouts() {
        // ---- Buchstaben ----
        List<Key[]> abc = new ArrayList<>();
        Key[] r0 = new Key[10];
        String nums = "1234567890";
        for (int i = 0; i < 10; i++) r0[i] = ch(String.valueOf(nums.charAt(i)), 1.1f);
        abc.add(r0);
        // Langdruck wie die alte Tastatur (Screenshots 01.12.2026): obere Reihe mit Ziffern,
        // a → ä à á â ã å æ ą; dazu weitere Akzente (C)
        abc.add(new Key[]{
                ch("q", 1, "@", "1"), ch("w", 1, "2"), ch("e", 1, "€", "3", "é", "è", "ê", "ë"), ch("r", 1, "4"),
                ch("t", 1, "5"), ch("z", 1, "6", "ž"), ch("u", 1, "7", "ú", "ù", "û"), ch("i", 1, "8", "í", "ì", "î", "ï"),
                ch("o", 1, "9", "ó", "ò", "ô", "œ", "ø"), ch("p", 1, "0"), ch("ü", 1)});
        abc.add(new Key[]{
                ch("a", 1, "ä", "à", "á", "â", "ã", "å", "æ", "ą"), ch("s", 1, "š", "ś"), ch("d", 1, "đ"), ch("f", 1),
                ch("g", 1, "ĝ"), ch("h", 1, "ĥ"), ch("j", 1, "ĵ"), ch("k", 1), ch("l", 1), ch("ö", 1), ch("ä", 1)});
        abc.add(new Key[]{
                fn(K_SHIFT, "", 1.5f), ch("y", 1, "ý", "ÿ"), ch("x", 1), ch("c", 1, "ç"), ch("v", 1), ch("b", 1),
                ch("n", 1, "ñ"), ch("m", 1, "µ"), fn(K_DEL, "", 2.5f)});
        abc.add(new Key[]{fn(K_SYM, "123?", 1.5f), fn(K_EMOJI, "☺", 1f), ch(",", 1), fn(K_SPACE, "", 4f),
                punkt(), ch("?", 1, "!", "¿", "¡"), fn(K_ENTER, "", 1.5f)});
        layouts[M_ABC] = abc;

        // ---- Symbole 1:1 wie die alte Tastatur (Housis Screenshots 01.12.2026):
        //      4 Zeichenreihen, Reihe mit Seitentaste und Loeschen, untere Leiste. 6 Reihen statt 5.
        // ---- Symbole 1/3 «123!#()»: Zahlenblock rechts ----
        List<Key[]> s1 = new ArrayList<>();
        s1.add(new Key[]{s("["), s("]"), s("{"), s("}"), s("•"), s("·"), s("–", "−", "—"), s("~"), s("✓", "✔"), s("☑", "☒")});
        s1.add(new Key[]{s("£"), s("€", "¢"), s("$"), s("/"), s("\\"), s("<", "≤", "‹", "«"), s(">", "≥", "›", "»"),
                zs("1"), zs("2"), zs("3")});
        s1.add(new Key[]{s("%", "‰"), s("÷"), s("×"), s("*", "•", "★"), s("=", "≠", "≈"), s("+", "±"), s("-", "−", "–", "—"),
                zs("4"), zs("5"), zs("6")});
        s1.add(new Key[]{s("@"), s("#", "№"), s("^"), s("&"), s("'", "‘", "’", "‚"), s("\"", "„", "“", "”", "«", "»"),
                s("|"), zs("7"), zs("8"), zs("9")});
        Key null0 = nrAlt("0");
        null0.units = 1.4f;
        s1.add(new Key[]{fn(K_SEITE, "1/3", 1.6f), k5("("), k5(")"), k5(":"), k5(";"), k5("_"), k5("!", "¡"), null0,
                fn(K_DEL, "", 1.6f)});
        s1.add(symUnten("123!#()"));
        layouts[M_SYM1] = s1;

        // ---- Symbole 2/3 «{}_» ----
        List<Key[]> s2 = new ArrayList<>();
        s2.add(reihe("½ ⅓ ⅔ ¼ ¾ ² ³ ° π √"));
        s2.add(reihe("₽ ₹ ¥ ≠ ≈ ≤ ≥ ± ∞ ‰"));
        s2.add(reihe("“ ” ‘ ’ ` ´ „ ‚ ‹ ›"));
        s2.add(reihe("© ® ™ « » ¿ ¡ § ¶ №"));
        s2.add(new Key[]{fn(K_SEITE, "2/3", 1.6f), k5("—", "–"), k5("✗", "✘"), k5("✖"), k5("★"), k5("☆"), k5("✔"),
                k5("●", "•", "○"), fn(K_DEL, "", 1.6f)});
        s2.add(symUnten("{}_"));
        layouts[M_SYM2] = s2;

        // ---- Symbole 3/3 «ALLE»: Inhalt oben, Reiter unten ----
        baueSym3();

        // ---- Zahlenblock «1234» (alte Tastatur: Taste 1234 auf den Symbolseiten) ----
        List<Key[]> zb = new ArrayList<>();
        // 1:1 wie die alte Tastatur (Screenshot 01.12.2026): 4 hohe Reihen, Ziffern doppelt breit
        zb.add(new Key[]{seite("(", "{", "["), seite(")", "}", "]"), gz("1"), gz("2"), gz("3"), rechts("%", "‰")});
        zb.add(new Key[]{seite("+", "±"), seite("-", "−", "–"), gz("4"), gz("5"), gz("6"), rechts("=", "≠", "≈")});
        zb.add(new Key[]{seite("/", "\\"), seite("*", "×", "÷"), gz("7"), gz("8"), gz("9"), fn(K_DEL, "", 2.2f)});
        zb.add(new Key[]{fn(K_SYM, "123?", 1.1f), seite(","), fn(K_SPACE, "1 2 3 4", 2.2f), gz("0"), gz(".", ","),
                fn(K_ENTER, "", 2.2f)});
        layouts[M_ZAHL] = zb;

        // ---- Emoji: nur die untere Reihe sind Tasten, darueber Leiste und Raster ----
        List<Key[]> em = new ArrayList<>();
        for (int i = 0; i < 4; i++) em.add(new Key[0]);
        em.add(new Key[]{fn(K_ABC, "ABC", 2f), fn(K_SPACE, "", 5f), fn(K_DEL, "", 2f), fn(K_ENTER, "", 2f)});
        layouts[M_EMOJI] = em;
    }

    /** Grosse Taste im Zahlenblock. */
    private static Key gz(String z, String... alts) { return ch(z, 2.2f, alts); }

    /** Rechte Spalte im Zahlenblock (breit). */
    private static Key rechts(String z, String... alts) {
        Key k = ch(z, 2.2f, alts);
        k.zahl = true;
        return k;
    }

    /** Seitentaste im Zahlenblock (Rechenzeichen). */
    private static Key seite(String z, String... alts) {
        Key k = ch(z, 1.1f, alts);
        k.zahl = true;
        return k;
    }

    /** Symbolzeichen in einer 10er-Reihe. */
    private static Key s(String z, String... alts) { return ch(z, UNITS / 10f, alts); }

    /** Zahlenblock in einer 10er-Reihe. */
    private static Key zs(String z) {
        Key k = s(z);
        k.zahl = true;
        return k;
    }

    /** Zeichen in der Reihe mit Seitentaste (etwas schmaler). */
    private static Key k5(String z, String... alts) { return ch(z, 1.05f, alts); }

    private void baueSym3() {
        List<Key[]> s3 = new ArrayList<>();
        String[] z = S3_INHALT[s3Reiter].split(" ");
        for (int r = 0; r < 4; r++) {
            int von = r * 10, bis = Math.min(z.length, von + 10);
            Key[] reihe = new Key[Math.max(0, bis - von)];
            for (int i = von; i < bis; i++) {
                Key k = s(z[i]);
                if (s3Reiter == S3_AKZENTE) k.alts = new String[]{z[i].toUpperCase(Locale.GERMAN)};
                reihe[i - von] = k;
            }
            s3.add(reihe);
        }
        Key[] reiter = new Key[S3_REITER.length + 2];
        reiter[0] = fn(K_SEITE, "3/3", 1.6f);
        for (int i = 0; i < S3_REITER.length; i++) {
            reiter[i + 1] = fn(K_TAB, S3_REITER[i], 1.15f);
            reiter[i + 1].wert = i;
        }
        reiter[reiter.length - 1] = fn(K_DEL, "", 1.6f);
        s3.add(reiter);
        s3.add(symUnten(S3_NAMEN[s3Reiter]));
        layouts[M_SYM3] = s3;
        if (getWidth() > 0) ordne(s3, getWidth(), getHeight());
        if (modus == M_SYM3) { rows = s3; baueRaender(); }
    }

    /** Untere Leiste der Symbolseiten wie die alte Tastatur; die Leertaste zeigt den Seitennamen. */
    private Key[] symUnten(String name) {
        return new Key[]{fn(K_ABC, "ABC", 1.3f), fn(K_ZAHL, "1234", 1.1f), ch(",", 1f), fn(K_SPACE, name, 3.8f), punkt(),
                ch("?", 1.1f, "!", "¿", "¡"), fn(K_ENTER, "", 1.6f)};
    }

    private static Key[] reihe(String s) {
        String[] t = s.split(" ");
        Key[] r = new Key[t.length];
        for (int i = 0; i < t.length; i++) r[i] = ch(t[i], UNITS / Math.max(10, t.length));
        return r;
    }

    /** Punkt wie die alte Tastatur: Langdruck = Raster 3 x 7 Zeichen. */
    private static Key punkt() {
        Key k = ch(".", 1, "[", "]", "<", ">", "/", "\\", "¿",
                "=", "+", "-", "(", ")", "'", "\"",
                "#", "&", "*", "_", "@", ";", ":");
        k.altSpalten = 7;
        return k;
    }

    private static Key nrAlt(String s, String... alts) {
        Key k = ch(s, 1, alts);
        k.zahl = true;
        return k;
    }

    private static Key nr(String s) {
        Key k = ch(s, 1);
        k.zahl = true;
        return k;
    }

    private static Key ch(String label, float units, String... alts) {
        Key k = new Key();
        k.type = K_CHAR;
        k.label = label;
        k.units = units;
        k.alts = alts.length > 0 ? alts : null;
        return k;
    }

    private static Key fn(int type, String label, float units) {
        Key k = new Key();
        k.type = type;
        k.label = label;
        k.units = units;
        return k;
    }

    /** Hoehe des Tastenbereichs (ohne Werkzeugleiste und Pfeilreihe). */
    private float tastenH() {
        float h = (ROW_DP * ROWS + 8) * dp;
        return modus == M_EMOJI && emojiGross ? h * EMOJI_GROSS : h;
    }

    /** Oberkante des Tastenbereichs. */
    private float oben() { return (LEISTE_DP + (pfeilreihe ? PFEIL_DP : 0)) * dp; }

    /** Normale Reihenhoehe (Buchstaben). */
    private float normReihe() { return ROW_DP * dp; }

    @Override
    protected void onMeasure(int wSpec, int hSpec) {
        int w = MeasureSpec.getSize(wSpec);
        setMeasuredDimension(w, Math.round(oben() + tastenH()));
    }

    private void ordne(List<Key[]> layout, int w, int h) {
        float pad = 3 * dp;
        float gap = 2.5f * dp;
        float unit = (w - 2 * pad) / UNITS;
        float top = oben() + pad;
        float bereich = (ROW_DP * ROWS + 8) * dp - 2 * pad;
        float rowH = bereich / layout.size(); // Buchstaben 5, Symbolseiten 6, Zahlenblock 4 Reihen
        boolean emoji = layout == layouts[M_EMOJI];
        if (emoji) rowH = bereich / ROWS;
        for (int ri = 0; ri < layout.size(); ri++) {
            Key[] row = layout.get(ri);
            if (row.length == 0) continue;
            float sum = 0;
            for (Key k : row) sum += k.units;
            float x = pad + (UNITS - sum) / 2f * unit;
            // Emoji: untere Reihe immer unten (auch ganz aufgeklappt)
            float y = emoji ? h - pad - (layout.size() - ri) * rowH : top + ri * rowH;
            for (Key k : row) {
                float kw = k.units * unit;
                k.r.set(x + gap, y + gap, x + kw - gap, y + rowH - gap);
                x += kw;
            }
        }
    }

    /** Werkzeugleiste und Pfeilreihe anordnen (gleich breite Felder). */
    private void ordneOben(int w) {
        float pad = 3 * dp, gap = 2.5f * dp;
        float bw = (w - 2 * pad) / werkzeug.length;
        for (int i = 0; i < werkzeug.length; i++) {
            werkzeug[i].r.set(pad + i * bw + gap, gap, pad + (i + 1) * bw - gap, LEISTE_DP * dp - gap);
        }
        float pw = (w - 2 * pad) / pfeile.length;
        float y0 = LEISTE_DP * dp;
        for (int i = 0; i < pfeile.length; i++) {
            pfeile[i].r.set(pad + i * pw + gap, y0 + gap, pad + (i + 1) * pw - gap, y0 + PFEIL_DP * dp - gap);
        }
    }

    /** Werkzeugleiste, Pfeilreihe (falls an) und aktuelles Layout; Raender ohne Werkzeugleiste. */
    private void baueRaender() {
        alle.clear();
        alle.add(werkzeug);
        if (pfeilreihe) alle.add(pfeile);
        alle.addAll(rows);
        float rad = 6 * dp;
        tastenRaender.reset();
        for (Key[] row : alle) {
            if (row == werkzeug) continue;
            for (Key k : row) tastenRaender.addRoundRect(k.r, rad, rad, Path.Direction.CW);
        }
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        for (List<Key[]> l : layouts) ordne(l, w, h);
        ordneOben(w);
        float pad = 3 * dp;
        float rowH = ((ROW_DP * ROWS + 8) * dp - 2 * pad) / ROWS;
        float top = oben() + pad;
        emojiLeiste.set(pad, top, w - pad, top + rowH);
        emojiRaster.set(pad, top + rowH, w - pad, h - pad - rowH);
        emojiZelleH = Math.min(emojiRaster.width() / EMOJI_SPALTEN, rowH);
        emojiPaint.setTextSize(emojiZelleH * 0.62f);
        text.setTextSize(rowH * 0.40f);
        hint.setTextSize(rowH * 0.22f);
        baueRaender();
        baueShader();
    }

    /** Pfeilreihe ein-/ausklappen (Taste ^), wird gespeichert. */
    private void schaltePfeilreihe() {
        pfeilreihe = !pfeilreihe;
        Prefs.get(getContext()).edit().putBoolean(Prefs.PFEILREIHE, pfeilreihe).apply();
        baueRaender();
        requestLayout();
        invalidate();
    }

    // ------------------------------------------------------------------ Zustand von aussen

    public void setEnterLabel(String label) {
        enterLabel = label;
        invalidate();
    }

    /** Vom Dienst: soll an der Schreibmarke gross begonnen werden (Satzanfang)? */
    public void setAutoCaps(boolean caps) {
        if (shift == 2) return;
        if (shift == 1 && shiftManual) return;
        int n = caps ? 1 : 0;
        if (n != shift) { shift = n; invalidate(); }
        shiftManual = false;
    }

    /** Modus wechseln (Buchstaben, Symbolseiten, Emoji). */
    public void setModus(int m) {
        handler.removeCallbacks(longPress);
        popupKey = null;
        popupPtrId = -1;
        boolean warGross = modus == M_EMOJI && emojiGross;
        modus = m;
        rows = layouts[m];
        if (m == M_EMOJI) {
            emojiKat = Emojis.zuletzt(getContext()).length > 0 ? Emojis.ZULETZT : Emojis.SMILEYS;
            ladeEmojis();
        }
        baueRaender();
        if (warGross != (modus == M_EMOJI && emojiGross)) requestLayout();
        invalidate();
    }

    public int getModus() { return modus; }

    private void ladeEmojis() {
        emojiListe = Emojis.liste(getContext(), emojiKat);
        favoriten = new java.util.HashSet<>(java.util.Arrays.asList(Emojis.favoriten(getContext())));
        emojiScroll = 0;
        scroller.forceFinished(true);
    }

    /** Alles loslassen (Tastatur wird ausgeblendet). */
    public void reset() {
        handler.removeCallbacks(longPress);
        handler.removeCallbacks(repeat);
        handler.removeCallbacks(emojiLang);
        ptrs.clear();
        popupKey = null;
        popupPtrId = -1;
        longPressPtrId = -1;
        repeatPtrId = -1;
        emojiPtr = -1;
        eGedrueckt = -1;
        invalidate();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        removeCallbacks(naechstesBild);
        reset();
    }

    // ------------------------------------------------------------------ Zeichnen

    @Override
    protected void onDraw(Canvas c) {
        // Bewegung: Verlaeufe fliessen nach rechts, nur solange die Tastatur sichtbar ist
        long periode = Design.BEW_MS[Math.max(0, Math.min(3, design.bewegung))];
        if (periode > 0 && (akzentShader != null || bgShader != null)) {
            float t = (SystemClock.uptimeMillis() % periode) / (float) periode;
            verschiebung.setTranslate(t * 2f * getWidth(), 0);
            if (akzentShader != null) akzentShader.setLocalMatrix(verschiebung);
            if (bgShader != null) bgShader.setLocalMatrix(verschiebung);
            removeCallbacks(naechstesBild);
            postDelayed(naechstesBild, BILD_MS);
        }

        c.drawRect(0, 0, getWidth(), getHeight(), bg);
        float rad = 6 * dp;
        // Werkzeugleiste: dunkles Band, Trennlinie in Akzentfarbe
        fill.setColor(cDunkel);
        fill.setAlpha(170);
        c.drawRect(0, 0, getWidth(), LEISTE_DP * dp, fill);
        fill.setAlpha(255);
        stroke.setAlpha(90);
        c.drawLine(0, LEISTE_DP * dp, getWidth(), LEISTE_DP * dp, stroke);
        for (Key[] row : alle) {
            for (Key k : row) {
                boolean aktiv = isDown(k) || (k.type == K_TAB && k.wert == s3Reiter);
                if (row == werkzeug) {
                    if (aktiv) { fill.setColor(cTasteDown); c.drawRoundRect(k.r, rad, rad, fill); }
                    continue;
                }
                boolean fnKey = (k.type != K_CHAR && k.type != K_SPACE) || k.zahl;
                fill.setColor(aktiv ? cTasteDown : (fnKey ? cTasteFn : cTaste));
                c.drawRoundRect(k.r, rad, rad, fill);
            }
        }
        if (design.leuchten && Build.VERSION.SDK_INT >= 28) {
            glow.setAlpha(170);
            c.drawPath(tastenRaender, glow);
        }
        stroke.setAlpha(230);
        c.drawPath(tastenRaender, stroke);
        for (Key[] row : alle) {
            for (Key k : row) drawLabel(c, k);
        }
        if (modus == M_EMOJI) drawEmoji(c, rad);
        if (tastenVorschau && popupKey == null) {
            for (int i = 0; i < ptrs.size(); i++) {
                Key k = ptrs.valueAt(i).key;
                if (k.type == K_CHAR) drawVorschau(c, k, rad);
            }
        }
        if (popupKey != null) drawPopup(c, rad);
    }

    private boolean isDown(Key k) {
        for (int i = 0; i < ptrs.size(); i++) if (ptrs.valueAt(i).key == k) return true;
        return false;
    }

    private boolean grossAktiv() {
        return modus == M_ABC || (modus == M_SYM3 && s3Reiter == S3_AKZENTE);
    }

    private void drawLabel(Canvas c, Key k) {
        float cx = k.r.centerX(), cy = k.r.centerY();
        switch (k.type) {
            case K_CHAR:
                drawCentered(c, display(k.label), cx, cy, text);
                if (k.alts != null) {
                    c.drawText(k.altSpalten > 0 ? "…" : display(k.alts[0]), k.r.right - hint.getTextSize() * 0.75f,
                            k.r.top + hint.getTextSize() * 1.05f, hint);
                }
                break;
            case K_SHIFT:
                drawShift(c, cx, cy, k.r.height() * 0.24f);
                break;
            case K_DEL:
                drawDel(c, cx, cy, k.r.height() * 0.22f);
                break;
            case K_ENTER:
                if (enterLabel != null) {
                    float old = text.getTextSize();
                    text.setTextSize(old * 0.55f);
                    drawCentered(c, enterLabel, cx, cy, text);
                    text.setTextSize(old);
                } else {
                    drawEnter(c, cx, cy, k.r.height() * 0.22f);
                }
                break;
            case K_SPACE:
                if (!k.label.isEmpty()) { // Symbolseiten: Name der Seite wie bei der alten Tastatur
                    float old = text.getTextSize();
                    text.setTextSize(old * 0.6f);
                    drawCentered(c, k.label, cx, cy, text);
                    text.setTextSize(old);
                }
                break;
            case K_KOPIEREN: case K_EINFUEGEN: case K_AUSSCHNEIDEN: case K_ALLES: case K_RUECK: case K_EINST:
            case K_PFEILREIHE: case K_TABT: case K_HOCH: case K_RUNTER: case K_LINKS: case K_RECHTS:
                drawWerkzeug(c, k.type, cx, cy, Math.min(k.r.height(), k.r.width()) * 0.30f);
                break;
            case K_ZAHL: { // zweizeilig «12 / 34» wie die alte Tastatur
                float old = text.getTextSize();
                text.setTextSize(old * 0.5f);
                float zh = text.getTextSize() * 0.6f;
                drawCentered(c, "1 2", cx, cy - zh, text);
                drawCentered(c, "3 4", cx, cy + zh, text);
                text.setTextSize(old);
                break;
            }
            case K_EMOJI: {
                float old = emojiPaint.getTextSize();
                emojiPaint.setTextSize(k.r.height() * 0.5f);
                drawCentered(c, "😊", cx, cy, emojiPaint);
                emojiPaint.setTextSize(old);
                break;
            }
            default: {
                float old = text.getTextSize();
                float f = k.type == K_TAB ? 0.85f : 0.62f;
                text.setTextSize(old * f);
                drawCentered(c, k.label, cx, cy, text);
                text.setTextSize(old);
            }
        }
    }

    private void drawCentered(Canvas c, String s, float cx, float cy, Paint p) {
        Paint.FontMetrics fm = p.getFontMetrics();
        c.drawText(s, cx, cy - (fm.ascent + fm.descent) / 2f, p);
    }

    private void drawEmoji(Canvas c, float rad) {
        // Kategorie-Leiste
        int n = Emojis.SYMBOLE.length;
        float bw = emojiLeiste.width() / (n + 1); // letztes Feld: ganz aufklappen / zuklappen
        float old = emojiPaint.getTextSize();
        {
            float l = emojiLeiste.left + n * bw;
            float kx = l + bw / 2f, ky = emojiLeiste.centerY(), s = Math.min(bw, emojiLeiste.height()) * 0.22f;
            iconStil(Paint.Style.STROKE, 2f);
            float d = emojiGross ? 1 : -1; // gross: Pfeil nach unten (zuklappen)
            for (int j = 0; j < 2; j++) {
                float o = (j == 0 ? -0.35f : 0.35f) * s;
                path.reset();
                path.moveTo(kx - s, ky + o - d * s * 0.4f);
                path.lineTo(kx, ky + o + d * s * 0.4f);
                path.lineTo(kx + s, ky + o - d * s * 0.4f);
                c.drawPath(path, icon);
            }
        }
        emojiPaint.setTextSize(Math.min(bw, emojiLeiste.height()) * 0.5f);
        for (int i = 0; i < n; i++) {
            float l = emojiLeiste.left + i * bw;
            tmp.set(l + 2 * dp, emojiLeiste.top + 3 * dp, l + bw - 2 * dp, emojiLeiste.bottom - 3 * dp);
            if (i == emojiKat) {
                fill.setColor(cTasteDown);
                c.drawRoundRect(tmp, rad, rad, fill);
                c.drawRoundRect(tmp, rad, rad, stroke);
            }
            emojiPaint.setAlpha(i == emojiKat ? 255 : 150);
            drawCentered(c, Emojis.SYMBOLE[i], tmp.centerX(), tmp.centerY(), emojiPaint);
        }
        emojiPaint.setAlpha(255);
        emojiPaint.setTextSize(old);

        // Raster (scrollbar)
        if (scroller.computeScrollOffset()) {
            emojiScroll = scroller.getCurrY();
            postInvalidateOnAnimation();
        }
        c.save();
        c.clipRect(emojiRaster);
        float zw = emojiRaster.width() / EMOJI_SPALTEN;
        if (emojiListe.length == 0) {
            hint.setAlpha(200);
            drawCentered(c, emojiKat == Emojis.FAVORITEN
                            ? "Noch keine Favoriten – Emoji lange drücken"
                            : "Noch keine Emojis benutzt – wähle oben eine Kategorie",
                    emojiRaster.centerX(), emojiRaster.centerY(), hint);
            hint.setAlpha(150);
        }
        int ersteReihe = (int) (emojiScroll / emojiZelleH);
        int reihen = (int) Math.ceil(emojiRaster.height() / emojiZelleH) + 1;
        for (int r = ersteReihe; r < ersteReihe + reihen; r++) {
            for (int s = 0; s < EMOJI_SPALTEN; s++) {
                int i = r * EMOJI_SPALTEN + s;
                if (i < 0 || i >= emojiListe.length) continue;
                float x = emojiRaster.left + s * zw;
                float y = emojiRaster.top + r * emojiZelleH - emojiScroll;
                if (i == eGedrueckt) {
                    tmp.set(x + 2 * dp, y + 2 * dp, x + zw - 2 * dp, y + emojiZelleH - 2 * dp);
                    fill.setColor(cTasteDown);
                    c.drawRoundRect(tmp, rad, rad, fill);
                }
                drawCentered(c, emojiListe[i], x + zw / 2f, y + emojiZelleH / 2f, emojiPaint);
                if (emojiKat != Emojis.FAVORITEN && favoriten.contains(emojiListe[i])) {
                    // kleiner Stern = Favorit
                    float hs = hint.getTextSize();
                    c.drawText("★", x + zw - hs * 0.6f, y + hs * 1.0f, hint);
                }
            }
        }
        c.restore();
        // Bildlaufleiste
        float inhalt = emojiInhaltH();
        if (inhalt > emojiRaster.height()) {
            float h = emojiRaster.height() * emojiRaster.height() / inhalt;
            float y = emojiRaster.top + (emojiRaster.height() - h) * emojiScroll / (inhalt - emojiRaster.height());
            tmp.set(emojiRaster.right - 3 * dp, y, emojiRaster.right, y + h);
            c.drawRoundRect(tmp, 2 * dp, 2 * dp, akzentFill);
        }
    }

    private float emojiInhaltH() {
        return (float) Math.ceil(emojiListe.length / (double) EMOJI_SPALTEN) * emojiZelleH;
    }

    private float maxScroll() { return Math.max(0, emojiInhaltH() - emojiRaster.height()); }

    private void iconStil(Paint.Style st, float breite) {
        icon.setStyle(st);
        icon.setStrokeWidth(breite * dp);
        icon.setAlpha(255);
    }

    /** Symbole der Werkzeugleiste und Pfeilreihe (gezeichnet, keine Bilddateien). */
    private void drawWerkzeug(Canvas c, int typ, float cx, float cy, float s) {
        iconStil(Paint.Style.STROKE, 1.8f);
        switch (typ) {
            case K_KOPIEREN: // zwei Blaetter
                tmp.set(cx - s * 0.9f, cy - s * 0.5f, cx + s * 0.4f, cy + s);
                c.drawRoundRect(tmp, s * 0.15f, s * 0.15f, icon);
                path.reset();
                path.moveTo(cx - s * 0.4f, cy - s * 0.85f);
                path.lineTo(cx - s * 0.4f, cy - s);
                path.lineTo(cx + s * 0.9f, cy - s);
                path.lineTo(cx + s * 0.9f, cy + s * 0.5f);
                path.lineTo(cx + s * 0.6f, cy + s * 0.5f);
                c.drawPath(path, icon);
                break;
            case K_EINFUEGEN: // Klemmbrett
                tmp.set(cx - s * 0.8f, cy - s * 0.75f, cx + s * 0.8f, cy + s);
                c.drawRoundRect(tmp, s * 0.15f, s * 0.15f, icon);
                tmp.set(cx - s * 0.4f, cy - s, cx + s * 0.4f, cy - s * 0.55f);
                c.drawRoundRect(tmp, s * 0.1f, s * 0.1f, icon);
                c.drawLine(cx - s * 0.45f, cy, cx + s * 0.45f, cy, icon);
                c.drawLine(cx - s * 0.45f, cy + s * 0.45f, cx + s * 0.45f, cy + s * 0.45f, icon);
                break;
            case K_AUSSCHNEIDEN: // Schere
                c.drawCircle(cx - s * 0.5f, cy + s * 0.65f, s * 0.32f, icon);
                c.drawCircle(cx + s * 0.5f, cy + s * 0.65f, s * 0.32f, icon);
                c.drawLine(cx - s * 0.3f, cy + s * 0.4f, cx + s * 0.6f, cy - s, icon);
                c.drawLine(cx + s * 0.3f, cy + s * 0.4f, cx - s * 0.6f, cy - s, icon);
                break;
            case K_ALLES: { // gestrichelter Rahmen mit A
                icon.setPathEffect(new android.graphics.DashPathEffect(new float[]{s * 0.25f, s * 0.18f}, 0));
                tmp.set(cx - s, cy - s * 0.85f, cx + s, cy + s * 0.85f);
                c.drawRect(tmp, icon);
                icon.setPathEffect(null);
                float old = text.getTextSize();
                text.setTextSize(s * 1.1f);
                drawCentered(c, "A", cx, cy, text);
                text.setTextSize(old);
                break;
            }
            case K_RUECK: // gebogener Pfeil nach links
                tmp.set(cx - s * 0.7f, cy - s * 0.55f, cx + s * 0.9f, cy + s * 0.95f);
                c.drawArc(tmp, 200, 230, false, icon);
                path.reset();
                path.moveTo(cx - s * 0.95f, cy - s * 0.55f);
                path.lineTo(cx - s * 0.6f, cy + s * 0.05f);
                path.lineTo(cx - s * 0.05f, cy - s * 0.35f);
                c.drawPath(path, icon);
                break;
            case K_EINST: { // Zahnrad
                float r1 = s * 0.42f, r2 = s * 0.72f, r3 = s;
                c.drawCircle(cx, cy, r1, icon);
                c.drawCircle(cx, cy, r2, icon);
                icon.setStrokeWidth(s * 0.32f);
                icon.setStrokeCap(Paint.Cap.BUTT);
                for (int i = 0; i < 8; i++) {
                    double a = Math.PI / 4 * i;
                    c.drawLine(cx + (float) Math.cos(a) * r2, cy + (float) Math.sin(a) * r2,
                            cx + (float) Math.cos(a) * r3, cy + (float) Math.sin(a) * r3, icon);
                }
                icon.setStrokeCap(Paint.Cap.ROUND);
                break;
            }
            case K_PFEILREIHE: { // ^ = Pfeilreihe zuklappen, v = aufklappen
                float d = pfeilreihe ? -1 : 1;
                path.reset();
                path.moveTo(cx - s * 0.8f, cy - d * s * 0.35f);
                path.lineTo(cx, cy + d * s * 0.45f);
                path.lineTo(cx + s * 0.8f, cy - d * s * 0.35f);
                c.drawPath(path, icon);
                break;
            }
            case K_TABT: // Pfeil nach rechts mit Strich
                drawPfeil(c, cx - s * 0.2f, cy, s * 0.8f, 0);
                c.drawLine(cx + s * 0.75f, cy - s * 0.6f, cx + s * 0.75f, cy + s * 0.6f, icon);
                break;
            case K_HOCH: drawPfeil(c, cx, cy, s, 3); break;
            case K_RUNTER: drawPfeil(c, cx, cy, s, 1); break;
            case K_LINKS: drawPfeil(c, cx, cy, s, 2); break;
            case K_RECHTS: drawPfeil(c, cx, cy, s, 0); break;
            default:
        }
    }

    /** Pfeil: 0 rechts, 1 runter, 2 links, 3 hoch. */
    private void drawPfeil(Canvas c, float cx, float cy, float s, int richtung) {
        c.save();
        c.rotate(90 * richtung, cx, cy);
        iconStil(Paint.Style.STROKE, 2f);
        c.drawLine(cx - s * 0.8f, cy, cx + s * 0.8f, cy, icon);
        path.reset();
        path.moveTo(cx + s * 0.25f, cy - s * 0.55f);
        path.lineTo(cx + s * 0.8f, cy);
        path.lineTo(cx + s * 0.25f, cy + s * 0.55f);
        c.drawPath(path, icon);
        c.restore();
    }

    private void drawShift(Canvas c, float cx, float cy, float s) {
        path.reset();
        path.moveTo(cx, cy - s);
        path.lineTo(cx + s, cy);
        path.lineTo(cx + s * 0.45f, cy);
        path.lineTo(cx + s * 0.45f, cy + s * 0.8f);
        path.lineTo(cx - s * 0.45f, cy + s * 0.8f);
        path.lineTo(cx - s * 0.45f, cy);
        path.lineTo(cx - s, cy);
        path.close();
        iconStil(shift > 0 ? Paint.Style.FILL_AND_STROKE : Paint.Style.STROKE, 1.6f);
        c.drawPath(path, icon);
        if (shift == 2) {
            iconStil(Paint.Style.STROKE, 2f);
            c.drawLine(cx - s * 0.7f, cy + s * 1.25f, cx + s * 0.7f, cy + s * 1.25f, icon);
        }
    }

    private void drawDel(Canvas c, float cx, float cy, float s) {
        iconStil(Paint.Style.STROKE, 1.6f);
        path.reset();
        path.moveTo(cx - s * 1.5f, cy);
        path.lineTo(cx - s * 0.7f, cy - s * 0.85f);
        path.lineTo(cx + s * 1.4f, cy - s * 0.85f);
        path.lineTo(cx + s * 1.4f, cy + s * 0.85f);
        path.lineTo(cx - s * 0.7f, cy + s * 0.85f);
        path.close();
        c.drawPath(path, icon);
        float xc = cx + s * 0.35f, d = s * 0.4f;
        c.drawLine(xc - d, cy - d, xc + d, cy + d, icon);
        c.drawLine(xc - d, cy + d, xc + d, cy - d, icon);
    }

    private void drawEnter(Canvas c, float cx, float cy, float s) {
        iconStil(Paint.Style.STROKE, 1.8f);
        path.reset();
        path.moveTo(cx + s * 1.1f, cy - s * 0.9f);
        path.lineTo(cx + s * 1.1f, cy + s * 0.3f);
        path.lineTo(cx - s * 1.1f, cy + s * 0.3f);
        c.drawPath(path, icon);
        path.reset();
        path.moveTo(cx - s * 0.5f, cy - s * 0.3f);
        path.lineTo(cx - s * 1.1f, cy + s * 0.3f);
        path.lineTo(cx - s * 0.5f, cy + s * 0.9f);
        c.drawPath(path, icon);
    }

    /** Tastenvorschau wie die alte Tastatur: grosse Taste ueber der gedrueckten, Zeichen doppelt so gross. */
    private void drawVorschau(Canvas c, Key k, float rad) {
        float w = Math.max(k.r.width() * 1.25f, 44 * dp);
        float h = k.r.height() * 1.35f;
        float l = Math.max(2 * dp, Math.min(getWidth() - 2 * dp - w, k.r.centerX() - w / 2f));
        float t = Math.max(0, k.r.top - h - 3 * dp);
        tmp.set(l, t, l + w, t + h);
        fill.setColor(cPopup);
        fill.setAlpha(250);
        c.drawRoundRect(tmp, rad, rad, fill);
        fill.setAlpha(255);
        if (design.leuchten && Build.VERSION.SDK_INT >= 28) {
            glow.setAlpha(200);
            c.drawRoundRect(tmp, rad, rad, glow);
        }
        stroke.setAlpha(255);
        c.drawRoundRect(tmp, rad, rad, stroke);
        float alt = text.getTextSize();
        text.setTextSize(alt * 1.6f);
        drawCentered(c, display(k.label), tmp.centerX(), tmp.centerY(), text);
        text.setTextSize(alt);
    }

    public void setTastenVorschau(boolean an) {
        tastenVorschau = an;
        invalidate();
    }

    private void drawPopup(Canvas c, float rad) {
        fill.setColor(cPopup);
        fill.setAlpha(250);
        c.drawRoundRect(popupRect, rad, rad, fill);
        fill.setAlpha(255);
        stroke.setAlpha(255);
        c.drawRoundRect(popupRect, rad, rad, stroke);
        float inset = 3 * dp;
        for (int i = 0; i < popupAlts.length; i++) {
            float l = popupRect.left + (i % popupSpalten) * popupCellW;
            float o = popupRect.top + (i / popupSpalten) * popupCellH;
            tmp.set(l + inset, o + inset, l + popupCellW - inset, o + popupCellH - inset);
            if (i == popupSel) {
                c.drawRoundRect(tmp, rad * 0.8f, rad * 0.8f, akzentFill);
                Paint dunkel = new Paint(text);
                dunkel.setShader(null);
                dunkel.setColor(cDunkel);
                drawCentered(c, display(popupAlts[i]), tmp.centerX(), tmp.centerY(), dunkel);
            } else {
                drawCentered(c, display(popupAlts[i]), tmp.centerX(), tmp.centerY(), text);
            }
        }
    }

    /** Beschriftung mit Gross-/Kleinschreibung je nach Umschalttaste (nur bei Buchstaben). */
    private String display(String s) {
        if (shift == 0 || s.length() != 1 || !grossAktiv()) return s;
        char ch = s.charAt(0);
        if (!Character.isLetter(ch) || ch == 'µ') return s; // µ bliebe sonst griechisch M
        return s.toUpperCase(Locale.GERMAN);
    }

    // ------------------------------------------------------------------ Beruehrung

    private Key keyAt(float x, float y) {
        Key best = null;
        float bestD = Float.MAX_VALUE;
        for (Key[] row : alle) {
            for (Key k : row) {
                float dx = x < k.r.left ? k.r.left - x : (x > k.r.right ? x - k.r.right : 0);
                float dy = y < k.r.top ? k.r.top - y : (y > k.r.bottom ? y - k.r.bottom : 0);
                float d = dx * dx + dy * dy;
                if (d < bestD) { bestD = d; best = k; }
            }
        }
        return best;
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        int act = e.getActionMasked();
        // Emoji-Leiste und -Raster: eigener Ablauf (scrollen, antippen)
        if (modus == M_EMOJI) {
            if (act == MotionEvent.ACTION_DOWN && (emojiLeiste.contains(e.getX(), e.getY())
                    || emojiRaster.contains(e.getX(), e.getY()))) {
                emojiStart(e);
                return true;
            }
            if (emojiPtr >= 0) {
                emojiWeiter(e);
                return true;
            }
        }
        switch (act) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_POINTER_DOWN: {
                if (popupKey != null) return true; // waehrend Popup keine weiteren Finger
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true); // Vorschau im ScrollView
                // Schnelles Tippen mit zwei Daumen: wartende Tasten jetzt ausloesen
                for (int i = 0; i < ptrs.size(); i++) {
                    Ptr p = ptrs.valueAt(i);
                    if (!p.done) { fire(p.key); p.done = true; }
                }
                handler.removeCallbacks(longPress);
                longPressPtrId = -1;

                int idx = e.getActionIndex();
                int id = e.getPointerId(idx);
                Key k = keyAt(e.getX(idx), e.getY(idx));
                if (k == null) return true;
                Ptr p = new Ptr();
                p.key = k;
                ptrs.put(id, p);
                if (listener != null) listener.onFeedback(k.type);
                boolean pfeil = k.type >= K_HOCH && k.type <= K_RECHTS;
                if (k.type == K_DEL || pfeil) {
                    // Loeschen und Pfeiltasten: sofort ausloesen, beim Halten wiederholen
                    p.done = true;
                    if (listener != null) {
                        if (pfeil) listener.onAktion(k.type); else listener.onDelete();
                    }
                    repeatKey = k;
                    repeatPtrId = id;
                    handler.removeCallbacks(repeat);
                    handler.postDelayed(repeat, REPEAT_START_MS);
                } else if (k.type == K_SHIFT) {
                    p.done = true;
                    tapShift();
                } else if (k.alts != null) {
                    longPressPtrId = id;
                    handler.postDelayed(longPress, LONG_MS);
                }
                invalidate();
                return true;
            }
            case MotionEvent.ACTION_MOVE: {
                if (popupKey != null) {
                    int idx = e.findPointerIndex(popupPtrId);
                    if (idx >= 0) {
                        int sp = (int) Math.floor((e.getX(idx) - popupRect.left) / popupCellW);
                        int re = (int) Math.floor((e.getY(idx) - popupRect.top) / popupCellH);
                        sp = Math.max(0, Math.min(popupSpalten - 1, sp));
                        re = Math.max(0, Math.min(popupReihen - 1, re));
                        int sel = Math.max(0, Math.min(popupAlts.length - 1, re * popupSpalten + sp));
                        if (sel != popupSel) { popupSel = sel; invalidate(); }
                    }
                }
                return true;
            }
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_POINTER_UP: {
                int id = e.getPointerId(e.getActionIndex());
                Ptr p = ptrs.get(id);
                ptrs.remove(id);
                if (id == longPressPtrId) { handler.removeCallbacks(longPress); longPressPtrId = -1; }
                if (id == repeatPtrId) { handler.removeCallbacks(repeat); repeatPtrId = -1; }
                if (popupKey != null && id == popupPtrId) {
                    String s = popupAlts[popupSel];
                    popupKey = null;
                    popupPtrId = -1;
                    if (listener != null) listener.onText(display(s));
                    afterChar();
                } else if (p != null && !p.done) {
                    fire(p.key);
                }
                invalidate();
                return true;
            }
            case MotionEvent.ACTION_CANCEL:
                reset();
                return true;
        }
        return true;
    }

    // ---- Emoji-Beruehrung ----

    private void emojiStart(MotionEvent e) {
        if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
        emojiPtr = e.getPointerId(0);
        eStartX = e.getX();
        eStartY = e.getY();
        eLetzteY = eStartY;
        eScrollt = false;
        eInLeiste = emojiLeiste.contains(eStartX, eStartY);
        scroller.forceFinished(true);
        if (vt != null) vt.recycle();
        vt = VelocityTracker.obtain();
        vt.addMovement(e);
        eGedrueckt = eInLeiste ? -1 : emojiIndex(eStartX, eStartY);
        eLangErledigt = false;
        handler.removeCallbacks(emojiLang);
        if (eGedrueckt >= 0) handler.postDelayed(emojiLang, 450); // lange druecken = Favorit
        invalidate();
    }

    /** Lange gedrueckt: Emoji zu den Favoriten hinzufuegen bzw. entfernen. */
    private void emojiFavorit() {
        if (emojiPtr < 0 || eScrollt || eGedrueckt < 0 || eGedrueckt >= emojiListe.length) return;
        String em = emojiListe[eGedrueckt];
        boolean neu = Emojis.umschalteFavorit(getContext(), em);
        eLangErledigt = true;
        if (listener != null) {
            listener.onFeedback(K_CHAR);
            listener.onHinweis(em + (neu ? " zu den Favoriten hinzugefügt" : " aus den Favoriten entfernt"));
        }
        if (neu) favoriten.add(em); else favoriten.remove(em);
        if (emojiKat == Emojis.FAVORITEN) {
            emojiListe = Emojis.liste(getContext(), emojiKat);
            eGedrueckt = -1;
        }
        invalidate();
    }

    private void schalteEmojiGross() {
        emojiGross = !emojiGross;
        requestLayout();
        invalidate();
    }

    private void emojiWeiter(MotionEvent e) {
        int act = e.getActionMasked();
        int idx = e.findPointerIndex(emojiPtr);
        if (vt != null) vt.addMovement(e);
        switch (act) {
            case MotionEvent.ACTION_MOVE: {
                if (idx < 0 || eInLeiste) return;
                float y = e.getY(idx);
                if (!eScrollt && Math.abs(y - eStartY) > slop) {
                    eScrollt = true;
                    eGedrueckt = -1;
                    handler.removeCallbacks(emojiLang);
                }
                if (eScrollt) {
                    emojiScroll = Math.max(0, Math.min(maxScroll(), emojiScroll - (y - eLetzteY)));
                    invalidate();
                }
                eLetzteY = y;
                return;
            }
            case MotionEvent.ACTION_UP: {
                if (eInLeiste) {
                    int n = Emojis.SYMBOLE.length;
                    int k = (int) ((eStartX - emojiLeiste.left) / (emojiLeiste.width() / (n + 1)));
                    if (k >= 0 && k < n) {
                        emojiKat = k;
                        ladeEmojis();
                        if (listener != null) listener.onFeedback(K_CHAR);
                    } else if (k == n) {
                        schalteEmojiGross();
                        if (listener != null) listener.onFeedback(K_CHAR);
                    }
                } else if (eLangErledigt) {
                    // Favorit wurde umgeschaltet, kein Emoji einfuegen
                } else if (eScrollt) {
                    if (vt != null) {
                        vt.computeCurrentVelocity(1000);
                        scroller.fling(0, Math.round(emojiScroll), 0, Math.round(-vt.getYVelocity()),
                                0, 0, 0, Math.round(maxScroll()));
                    }
                } else {
                    int i = emojiIndex(eStartX, eStartY);
                    if (i >= 0) {
                        String em = emojiListe[i];
                        if (listener != null) { listener.onFeedback(K_CHAR); listener.onText(em); }
                        Emojis.merke(getContext(), em);
                    }
                }
                emojiEnde();
                return;
            }
            case MotionEvent.ACTION_CANCEL:
                emojiEnde();
                return;
            default:
        }
    }

    private void emojiEnde() {
        handler.removeCallbacks(emojiLang);
        emojiPtr = -1;
        eGedrueckt = -1;
        if (vt != null) { vt.recycle(); vt = null; }
        invalidate();
    }

    private int emojiIndex(float x, float y) {
        if (!emojiRaster.contains(x, y)) return -1;
        int s = (int) ((x - emojiRaster.left) / (emojiRaster.width() / EMOJI_SPALTEN));
        int r = (int) ((y - emojiRaster.top + emojiScroll) / emojiZelleH);
        int i = r * EMOJI_SPALTEN + Math.max(0, Math.min(EMOJI_SPALTEN - 1, s));
        return i < emojiListe.length ? i : -1;
    }

    // ---- Popup, Umschalten, Ausloesen ----

    private void openPopup() {
        if (longPressPtrId < 0) return;
        Ptr p = ptrs.get(longPressPtrId);
        if (p == null || p.key.alts == null) return;
        Key k = p.key;
        p.done = true;
        popupKey = k;
        popupPtrId = longPressPtrId;
        longPressPtrId = -1;
        popupAlts = k.alts;
        // Raster wie die alte Tastatur: k.altSpalten Spalten (0 = alles in einer Reihe)
        popupSpalten = k.altSpalten > 0 ? Math.min(k.altSpalten, popupAlts.length) : popupAlts.length;
        popupReihen = (popupAlts.length + popupSpalten - 1) / popupSpalten;
        popupCellW = Math.max(k.r.width(), 30 * dp) + 4 * dp;
        popupCellW = Math.min(popupCellW, (getWidth() - 4 * dp) / popupSpalten);
        popupCellH = k.r.height() + 4 * dp;
        float w = popupCellW * popupSpalten;
        float left = k.r.centerX() - popupCellW / 2f;
        left = Math.max(2 * dp, Math.min(getWidth() - 2 * dp - w, left));
        float h = popupCellH * popupReihen;
        float top = Math.max(0, k.r.top - h - 2 * dp);
        popupRect.set(left, top, left + w, top + h);
        // Vorwahl: Feld der untersten Reihe, das dem Finger am naechsten liegt
        int unten = (popupReihen - 1) * popupSpalten;
        popupSel = unten;
        float best = Float.MAX_VALUE;
        for (int i = unten; i < popupAlts.length; i++) {
            float mx = left + (i % popupSpalten + 0.5f) * popupCellW;
            float d = Math.abs(mx - k.r.centerX());
            if (d < best) { best = d; popupSel = i; }
        }
        if (listener != null) listener.onFeedback(K_CHAR);
        invalidate();
    }

    private void tapShift() {
        long now = SystemClock.uptimeMillis();
        if (shift == 2) {
            shift = 0;
        } else if (shift == 1) {
            shift = (shiftManual && now - lastShiftTap < DOUBLE_TAP_MS) ? 2 : 0;
        } else {
            shift = 1;
        }
        shiftManual = shift != 0;
        lastShiftTap = now;
    }

    private void fire(Key k) {
        switch (k.type) {
            case K_SYM: setModus(M_SYM1); return;
            case K_ABC: setModus(M_ABC); return;
            case K_EMOJI: setModus(M_EMOJI); return;
            case K_ZAHL: setModus(M_ZAHL); return;
            case K_SEITE: setModus(modus >= M_SYM3 ? M_SYM1 : modus + 1); return;
            case K_TAB:
                s3Reiter = k.wert;
                baueSym3();
                invalidate();
                return;
            case K_PFEILREIHE: schaltePfeilreihe(); return;
            case K_KOPIEREN: case K_EINFUEGEN: case K_AUSSCHNEIDEN: case K_ALLES: case K_RUECK: case K_EINST:
            case K_TABT:
                if (listener != null) listener.onAktion(k.type);
                return;
            default:
        }
        if (listener == null) { if (k.type == K_CHAR) afterChar(); return; }
        switch (k.type) {
            case K_CHAR:
                listener.onText(display(k.label));
                afterChar();
                break;
            case K_SPACE:
                listener.onText(" ");
                break;
            case K_ENTER:
                listener.onEnter();
                break;
            default:
                break;
        }
    }

    private void afterChar() {
        if (shift == 1) {
            shift = 0;
            shiftManual = false;
            invalidate();
        }
    }
}
