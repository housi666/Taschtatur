// Taschtatur v0.2.1.0 · Build 26 · 2026-12-05
package ch.housi.taschtatur;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Eigene Fenster im Taschtatur-Design: Tipps, Changelog, Support. */
public final class Fenster {

    static final int C_PANEL = 0xFF15161C;
    static final int C_KARTE = 0xFF1D1E26;
    static final int C_RAND = 0xFF2A2B35;
    static final int C_TEXT = 0xFFF2F3F7;
    static final int C_TEXT2 = 0xFFB8BAC4;
    static final int C_GEDAEMPFT = 0xFF6B6E7B;
    static final int AKZENT = GlanzKnopf.AKZENT;

    // Typ-Farben im Changelog
    static final int T_NEU = 0xFF22B04A;
    static final int T_BESSER = 0xFF2A6BFF;
    static final int T_FIX = 0xFFE8A33D;
    static final int T_INTERN = 0xFF6B6E7B;

    private final Activity a;
    private final float dp;
    private final Typeface semi;
    private final Dialog dialog;
    private final LinearLayout inhalt;
    private LinearLayout panel;

    private Fenster(Activity a, String titel, String untertitel) {
        this(a, titel, untertitel, true);
    }

    private Fenster(Activity a, String titel, String untertitel, boolean mitSchliessen) {
        this.a = a;
        dp = a.getResources().getDisplayMetrics().density;
        Typeface t;
        try { t = a.getResources().getFont(R.font.inter_semibold); } catch (Exception e) { t = Typeface.DEFAULT_BOLD; }
        semi = t;

        dialog = new Dialog(a);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        panel = new LinearLayout(a);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackground(new Glanz(panel, Glanz.KARTE, AKZENT, 22));
        panel.setPadding(px(20), px(20), px(20), px(16));

        // Kopf: Titel mit Leuchten, darunter Untertitel und Akzentlinie
        TextView tt = text(titel, 24, AKZENT, true);
        tt.setShadowLayer(px(10), 0, 0, AKZENT);
        tt.setPadding(px(20), px(14), px(20), px(14)); // Platz fuer das Leuchten
        LinearLayout.LayoutParams ttlp = new LinearLayout.LayoutParams(-2, -2);
        ttlp.leftMargin = -px(20);
        ttlp.topMargin = -px(14);
        ttlp.bottomMargin = -px(10);
        panel.addView(tt, ttlp);
        if (untertitel != null) panel.addView(text(untertitel, 13, C_GEDAEMPFT, false));
        View linie = new View(a);
        GradientDrawable lg = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{AKZENT, 0x00FF2BD6});
        linie.setBackground(lg);
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(-1, px(2));
        llp.topMargin = px(12);
        llp.bottomMargin = px(12);
        panel.addView(linie, llp);

        // Inhalt scrollbar, Hoehe begrenzt
        final int maxH = Math.round(a.getResources().getDisplayMetrics().heightPixels * 0.62f);
        ScrollView sv = new ScrollView(a) {
            @Override
            protected void onMeasure(int w, int h) {
                super.onMeasure(w, MeasureSpec.makeMeasureSpec(maxH, MeasureSpec.AT_MOST));
            }
        };
        sv.setVerticalScrollBarEnabled(false);
        inhalt = new LinearLayout(a);
        inhalt.setOrientation(LinearLayout.VERTICAL);
        sv.addView(inhalt);
        panel.addView(sv, new LinearLayout.LayoutParams(-1, -2));

        if (mitSchliessen) {
            GlanzKnopf zu = new GlanzKnopf(a, "Schliessen", F_ABBRECHEN);
            zu.setOnClickListener(v -> dialog.dismiss());
            LinearLayout.LayoutParams zlp = new LinearLayout.LayoutParams(-1, -2);
            zlp.topMargin = px(14);
            panel.addView(zu, zlp);
        }

        dialog.setContentView(panel);
        Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setLayout(a.getResources().getDisplayMetrics().widthPixels - px(32), ViewGroup.LayoutParams.WRAP_CONTENT);
            w.setDimAmount(0.75f);
        }
    }

    private void zeige() { dialog.show(); }

    // Funktionsfarben der Fenster-Knoepfe (wie StageMate: Abbrechen grau, Uebernehmen gruen)
    static final int F_ABBRECHEN = 0xFF4A4D5C;
    static final int F_UEBERNEHMEN = 0xFF22B04A;

    /** Knopfleiste unten: Abbrechen | Uebernehmen. */
    private void abbrechenUebernehmen(Runnable uebernehmen) {
        abbrechenUnd("Übernehmen", F_UEBERNEHMEN, uebernehmen);
    }

    static final int F_LOESCHEN = 0xFFFF4D4D;

    /** Knopfleiste unten: Abbrechen | eigener Knopf (Text und Funktionsfarbe). */
    private void abbrechenUnd(String text, int farbe, Runnable aktion) {
        LinearLayout reihe = new LinearLayout(a);
        GlanzKnopf ab = new GlanzKnopf(a, "Abbrechen", F_ABBRECHEN);
        ab.setOnClickListener(v -> dialog.dismiss());
        GlanzKnopf ok = new GlanzKnopf(a, text, farbe);
        ok.setOnClickListener(v -> { aktion.run(); dialog.dismiss(); });
        LinearLayout.LayoutParams l1 = new LinearLayout.LayoutParams(0, -2, 1f);
        l1.rightMargin = px(8);
        reihe.addView(ab, l1);
        reihe.addView(ok, new LinearLayout.LayoutParams(0, -2, 1f));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = px(14);
        panel.addView(reihe, lp);
    }

    private TextView zwischentitel(String s) {
        TextView t = text(s.toUpperCase(), 12, AKZENT, true);
        t.setLetterSpacing(0.08f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = px(16);
        lp.bottomMargin = px(8);
        t.setLayoutParams(lp);
        return t;
    }

    // ------------------------------------------------------------------ Name eingeben, Rueckfrage

    public interface TextZiel { void text(String s); }

    /** Name eingeben (z. B. fuer ein eigenes Design). Leerer Name wird nicht uebernommen. */
    public static void nameEingeben(Activity a, String titel, String vorschlag, TextZiel ziel) {
        Fenster f = new Fenster(a, titel, null, false);
        final android.widget.EditText feld = new android.widget.EditText(a);
        feld.setText(vorschlag);
        feld.setSelectAllOnFocus(true);
        feld.setSingleLine(true);
        feld.setTextColor(C_TEXT);
        feld.setHintTextColor(C_GEDAEMPFT);
        feld.setHint("Name");
        feld.setTypeface(f.semi);
        feld.setBackground(new Glanz(feld, Glanz.KARTE, AKZENT, 10));
        feld.setPadding(f.px(14), f.px(12), f.px(14), f.px(12));
        feld.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        f.inhalt.addView(feld, new LinearLayout.LayoutParams(-1, -2));
        f.abbrechenUnd("Speichern", F_UEBERNEHMEN, () -> {
            String s = feld.getText().toString().trim();
            if (!s.isEmpty()) ziel.text(s);
        });
        f.zeige();
        feld.requestFocus();
    }

    /** Rueckfrage mit eigenem Knopf (z. B. «Löschen» in Rot). */
    public static void frage(Activity a, String titel, String text, String knopf, int farbe, Runnable ja) {
        Fenster f = new Fenster(a, titel, null, false);
        TextView t = f.text(text, 15, C_TEXT2, false);
        t.setLineSpacing(0, 1.2f);
        f.inhalt.addView(t);
        f.abbrechenUnd(knopf, farbe, ja);
        f.zeige();
    }

    // ------------------------------------------------------------------ Farbwahl

    /** Eine Farbe waehlen: Farbfeld, Farbton-Leiste, Hex-Eingabe, Schnellwahl. */
    public static void farbwahl(Activity a, String titel, int start, FarbFeld.Ziel ziel) {
        Fenster f = new Fenster(a, titel, "Ziehen, antippen oder Hex-Code eingeben", false);
        f.farbwahlAufbauen(start, ziel);
        f.zeige();
    }

    private void farbwahlAufbauen(int start, FarbFeld.Ziel ziel) {
        final int[] wahl = {start};
        FarbFeld feld = new FarbFeld(a);
        feld.setFarbe(start);
        inhalt.addView(feld, new LinearLayout.LayoutParams(-1, -2));

        // Vorschau + Hex
        LinearLayout reihe = new LinearLayout(a);
        reihe.setGravity(Gravity.CENTER_VERTICAL);
        final Muster vorschau = new Muster(a, new int[]{start}).hoehe(44);
        reihe.addView(vorschau, new LinearLayout.LayoutParams(px(72), px(44)));
        final android.widget.EditText hex = new android.widget.EditText(a);
        hex.setText(Design.hex(start));
        hex.setTextColor(C_TEXT);
        hex.setSingleLine(true);
        hex.setTypeface(semi);
        hex.setBackground(new Glanz(hex, Glanz.KARTE, AKZENT, 10));
        hex.setPadding(px(12), px(10), px(12), px(10));
        hex.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
                | android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(0, -2, 1f);
        hlp.leftMargin = px(12);
        reihe.addView(hex, hlp);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2);
        rlp.topMargin = px(14);
        inhalt.addView(reihe, rlp);

        final boolean[] still = {false};
        feld.setZiel(c -> {
            wahl[0] = c;
            vorschau.setFarben(new int[]{c});
            still[0] = true;
            hex.setText(Design.hex(c));
            still[0] = false;
        });
        hex.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int af) { }
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) { }
            @Override public void afterTextChanged(android.text.Editable s) {
                if (still[0]) return;
                String t = s.toString().trim();
                if (!t.startsWith("#")) t = "#" + t;
                if (t.length() != 7) return;
                try {
                    int c = Color.parseColor(t);
                    wahl[0] = c;
                    vorschau.setFarben(new int[]{c});
                    feld.setFarbe(c);
                } catch (Exception ignored) { }
            }
        });

        // Schnellwahl
        inhalt.addView(zwischentitel("Schnellwahl"));
        LinearLayout zeile = null;
        int proZeile = 8;
        for (int i = 0; i < Design.SCHNELLWAHL.length; i++) {
            if (i % proZeile == 0) {
                zeile = new LinearLayout(a);
                LinearLayout.LayoutParams zlp = new LinearLayout.LayoutParams(-1, -2);
                zlp.bottomMargin = px(6);
                inhalt.addView(zeile, zlp);
            }
            final int c = Design.SCHNELLWAHL[i];
            Muster m = new Muster(a, new int[]{c}).hoehe(34).radius(17);
            m.setOnClickListener(v -> {
                wahl[0] = c;
                feld.setFarbe(c);
                vorschau.setFarben(new int[]{c});
                still[0] = true;
                hex.setText(Design.hex(c));
                still[0] = false;
            });
            LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(0, px(34), 1f);
            mlp.rightMargin = px(4);
            zeile.addView(m, mlp);
        }
        // letzte Zeile auffuellen, damit die Kreise gleich gross bleiben
        int rest = (proZeile - Design.SCHNELLWAHL.length % proZeile) % proZeile;
        for (int i = 0; i < rest; i++) {
            View leer = new View(a);
            LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(0, px(34), 1f);
            mlp.rightMargin = px(4);
            zeile.addView(leer, mlp);
        }

        abbrechenUebernehmen(() -> ziel.farbe(wahl[0]));
    }

    // ------------------------------------------------------------------ Verlaufswahl

    public interface VerlaufZiel { void verlauf(int[] farben); }

    /** Farbe oder Verlauf waehlen: fertige Verlaeufe, eigene Farbe oder eigener Verlauf (2–5 Farben). */
    public static void verlaufWahl(Activity a, String titel, Design.Verlauf[] liste, int[] aktuell, VerlaufZiel ziel) {
        Fenster f = new Fenster(a, titel, "Antippen zum Übernehmen", false);
        f.verlaufAufbauen(liste, aktuell, ziel);
        f.zeige();
    }

    private void verlaufAufbauen(Design.Verlauf[] liste, int[] aktuell, VerlaufZiel ziel) {
        inhalt.addView(zwischentitel("Fertige Farben und Verläufe"));
        for (Design.Verlauf v : liste) {
            LinearLayout reihe = new LinearLayout(a);
            reihe.setGravity(Gravity.CENTER_VERTICAL);
            Muster m = new Muster(a, v.farben).hoehe(40);
            m.setGewaehlt(Design.gleich(v.farben, aktuell));
            m.setOnClickListener(x -> { ziel.verlauf(v.farben.clone()); dialog.dismiss(); });
            reihe.addView(m, new LinearLayout.LayoutParams(0, px(40), 1f));
            TextView n = text(v.name, 14, C_TEXT2, true);
            LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(px(130), -2);
            nlp.leftMargin = px(12);
            reihe.addView(n, nlp);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2);
            rlp.bottomMargin = px(8);
            inhalt.addView(reihe, rlp);
        }

        // Eigener Verlauf: Farben antippen zum Aendern, + / − fuer mehr oder weniger Farben
        inhalt.addView(zwischentitel("Eigene Farbe oder eigener Verlauf"));
        final java.util.ArrayList<Integer> stops = new java.util.ArrayList<>();
        for (int c : aktuell) stops.add(c);
        final Muster vorschau = new Muster(a, aktuell.clone()).hoehe(44);
        inhalt.addView(vorschau, new LinearLayout.LayoutParams(-1, px(44)));
        final LinearLayout punkte = new LinearLayout(a);
        punkte.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(-1, -2);
        plp.topMargin = px(10);
        inhalt.addView(punkte, plp);
        final Runnable[] neu = new Runnable[1];
        neu[0] = () -> {
            punkte.removeAllViews();
            int[] f = new int[stops.size()];
            for (int i = 0; i < f.length; i++) f[i] = stops.get(i);
            vorschau.setFarben(f);
            for (int i = 0; i < stops.size(); i++) {
                final int idx = i;
                Muster m = new Muster(a, new int[]{stops.get(i)}).hoehe(40).radius(20);
                m.setOnClickListener(x -> farbwahl(a, "Farbe " + (idx + 1), stops.get(idx), c -> {
                    stops.set(idx, c);
                    neu[0].run();
                }));
                LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(px(40), px(40));
                mlp.rightMargin = px(8);
                punkte.addView(m, mlp);
            }
            if (stops.size() > 1) {
                GlanzKnopf weg = new GlanzKnopf(a, "−", 0xFFFF4D4D);
                weg.setPadding(0, 0, 0, 0);
                weg.setOnClickListener(x -> { stops.remove(stops.size() - 1); neu[0].run(); });
                LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(px(44), px(40));
                wlp.rightMargin = px(8);
                punkte.addView(weg, wlp);
            }
            if (stops.size() < 5) {
                GlanzKnopf dazu = new GlanzKnopf(a, "+", F_UEBERNEHMEN);
                dazu.setPadding(0, 0, 0, 0);
                dazu.setOnClickListener(x -> {
                    int letzte = stops.get(stops.size() - 1);
                    float[] hsv = new float[3];
                    Color.colorToHSV(letzte, hsv);
                    hsv[0] = (hsv[0] + 50) % 360; // naechste Farbe: Farbton weiterdrehen
                    stops.add(Color.HSVToColor(hsv));
                    neu[0].run();
                });
                punkte.addView(dazu, new LinearLayout.LayoutParams(px(44), px(40)));
            }
        };
        neu[0].run();
        TextView hinweis = text("Eine Farbe = einfarbig. Farbe antippen zum Ändern.", 12, C_GEDAEMPFT, false);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(-1, -2);
        hlp.topMargin = px(8);
        inhalt.addView(hinweis, hlp);

        abbrechenUebernehmen(() -> {
            int[] f = new int[stops.size()];
            for (int i = 0; i < f.length; i++) f[i] = stops.get(i);
            ziel.verlauf(f);
        });
    }

    // ------------------------------------------------------------------ Tipps

    public static void rechtstexte(Activity a) {
        Fenster f = new Fenster(a, "Rechtstexte", "Datenschutz, Nutzung und Schriften");
        f.tippsAufbauen(Rechtstexte.KATEGORIEN, Rechtstexte.EINTRAEGE);
        f.zeige();
    }

    public static void tipps(Activity a) {
        Fenster f = new Fenster(a, "Tipps", "So holst du alles aus Taschtatur heraus");
        f.tippsAufbauen(Tipps.KATEGORIEN, Tipps.EINTRAEGE);
        f.zeige();
    }

    /** Kategorien als Chips oben, Eintraege als Karten {Symbol, Titel, Text} (Tipps und Rechtstexte). */
    private void tippsAufbauen(String[] kategorien, String[][][] eintraege) {
        HorizontalScrollView hs = new HorizontalScrollView(a);
        hs.setHorizontalScrollBarEnabled(false);
        LinearLayout chips = new LinearLayout(a);
        hs.addView(chips);
        final LinearLayout liste = new LinearLayout(a);
        liste.setOrientation(LinearLayout.VERTICAL);
        final TextView[] cs = new TextView[kategorien.length];
        for (int i = 0; i < cs.length; i++) {
            final int k = i;
            TextView c = text(kategorien[i], 13, C_TEXT, true);
            c.setPadding(px(14), px(7), px(14), px(7));
            c.setOnClickListener(v -> zeigeKategorie(eintraege[k], k, cs, liste));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
            lp.rightMargin = px(8);
            chips.addView(c, lp);
            cs[i] = c;
        }
        inhalt.addView(hs);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = px(10);
        inhalt.addView(liste, lp);
        zeigeKategorie(eintraege[0], 0, cs, liste);
    }

    private void zeigeKategorie(String[][] eintraege, int k, TextView[] chips, LinearLayout liste) {
        for (int i = 0; i < chips.length; i++) {
            boolean an = i == k;
            chips[i].setBackground(an ? new Glanz(chips[i], Glanz.VOLL, AKZENT, 20)
                    : new Glanz(chips[i], Glanz.KNOPF, 0xFF4A4D5C, 20));
            chips[i].setTextColor(an ? 0xFF0B0B10 : C_TEXT2);
        }
        liste.removeAllViews();
        for (String[] e : eintraege) {
            LinearLayout karte = new LinearLayout(a);
            karte.setBackground(new Glanz(karte, Glanz.KARTE, AKZENT, 14));
            karte.setPadding(px(12), px(15), px(14), px(12));
            karte.setGravity(Gravity.CENTER_VERTICAL);

            // Symbol als kleine Taste im Tastatur-Look
            TextView sym = text(e[0], e[0].length() > 1 ? 14 : 18, AKZENT, true);
            sym.setGravity(Gravity.CENTER);
            sym.setBackground(rund(0xFF17171F, 9, AKZENT));
            sym.setShadowLayer(px(4), 0, 0, AKZENT);
            karte.addView(sym, new LinearLayout.LayoutParams(px(40), px(40)));

            LinearLayout txt = new LinearLayout(a);
            txt.setOrientation(LinearLayout.VERTICAL);
            txt.addView(text(e[1], 15, C_TEXT, true));
            TextView b = text(e[2], 13.5f, C_TEXT2, false);
            b.setLineSpacing(0, 1.2f);
            txt.addView(b);
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, -2, 1f);
            tlp.leftMargin = px(12);
            karte.addView(txt, tlp);

            LinearLayout.LayoutParams klp = new LinearLayout.LayoutParams(-1, -2);
            klp.bottomMargin = px(8);
            liste.addView(karte, klp);
        }
    }

    // ------------------------------------------------------------------ Changelog

    public static void changelog(Activity a) {
        Fenster f = new Fenster(a, "Changelog", "Was ist neu in Taschtatur");
        f.changelogAufbauen();
        f.zeige();
    }

    private void changelogAufbauen() {
        // Legende
        LinearLayout leg = new LinearLayout(a);
        for (String t : new String[]{"neu", "besser", "fix", "intern"}) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
            lp.rightMargin = px(6);
            leg.addView(typChip(t), lp);
        }
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(-1, -2);
        llp.bottomMargin = px(12);
        inhalt.addView(leg, llp);

        for (int n = 0; n < Changelog.EINTRAEGE.length; n++) {
            String[] e = Changelog.EINTRAEGE[n];
            boolean aktuell = n == 0;
            LinearLayout karte = new LinearLayout(a);
            karte.setOrientation(LinearLayout.VERTICAL);
            karte.setBackground(new Glanz(karte, Glanz.KARTE, aktuell ? AKZENT : 0xFF6B6E7B, 16));
            karte.setPadding(px(14), px(15), px(14), px(12));

            LinearLayout kopf = new LinearLayout(a);
            kopf.setGravity(Gravity.CENTER_VERTICAL);
            TextView v = text("v" + e[0], 19, aktuell ? AKZENT : C_TEXT, true);
            if (aktuell) v.setShadowLayer(px(6), 0, 0, AKZENT);
            kopf.addView(v, new LinearLayout.LayoutParams(0, -2, 1f));
            if (aktuell) {
                TextView akt = text("AKTUELL", 10, 0xFF0B0B10, true);
                akt.setBackground(new Glanz(akt, Glanz.VOLL, AKZENT, 6));
                akt.setPadding(px(7), px(2), px(7), px(2));
                akt.setLetterSpacing(0.08f);
                LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(-2, -2);
                alp.rightMargin = px(6);
                kopf.addView(akt, alp);
            }
            TextView ph = text(e[3], 11, AKZENT, true);
            ph.setBackground(new Glanz(ph, Glanz.KNOPF, AKZENT, 20));
            ph.setPadding(px(8), px(2), px(8), px(2));
            kopf.addView(ph);
            karte.addView(kopf);
            karte.addView(text("Build " + e[1] + " · " + e[2], 12, C_GEDAEMPFT, false));

            for (int i = 4; i < e.length; i++) {
                String[] z = e[i].split("\\|", 2);
                LinearLayout reihe = new LinearLayout(a);
                reihe.setGravity(Gravity.TOP);
                TextView chip = typChip(z[0]);
                reihe.addView(chip, new LinearLayout.LayoutParams(px(58), -2));
                TextView t = text(z[1], 13.5f, C_TEXT2, false);
                t.setLineSpacing(0, 1.2f);
                LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, -2, 1f);
                tlp.leftMargin = px(10);
                reihe.addView(t, tlp);
                LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2);
                rlp.topMargin = px(i == 4 ? 10 : 6);
                karte.addView(reihe, rlp);
            }

            LinearLayout.LayoutParams klp = new LinearLayout.LayoutParams(-1, -2);
            klp.bottomMargin = px(10);
            inhalt.addView(karte, klp);
        }
    }

    private TextView typChip(String typ) {
        int f;
        switch (typ) {
            case "neu": f = T_NEU; break;
            case "besser": f = T_BESSER; break;
            case "fix": f = T_FIX; break;
            default: f = T_INTERN;
        }
        TextView c = text(typ.toUpperCase(), 10, f, true);
        c.setGravity(Gravity.CENTER);
        c.setLetterSpacing(0.06f);
        c.setBackground(rund((f & 0x00FFFFFF) | 0x26000000, 6, (f & 0x00FFFFFF) | 0x88000000));
        c.setPadding(px(6), px(3), px(6), px(3));
        return c;
    }

    // ------------------------------------------------------------------ Support

    public static void support(Activity a) {
        Fenster f = new Fenster(a, "Support", "Fragen, Fehler, Wünsche");
        f.supportAufbauen();
        f.zeige();
    }

    private void supportAufbauen() {
        TextView t = text("Housi ist auf Instagram und TikTok als @housi_666 zu finden. "
                + "Schreib dort, wenn etwas nicht klappt oder dir eine Taste fehlt.", 14, C_TEXT2, false);
        t.setLineSpacing(0, 1.2f);
        inhalt.addView(t);
        GlanzKnopf ig = new GlanzKnopf(a, "Instagram · @housi_666", 0xFF8A1538);
        ig.setOnClickListener(v -> oeffne("https://www.instagram.com/housi_666"));
        GlanzKnopf tk = new GlanzKnopf(a, "TikTok · @housi_666", 0xFF8A1538);
        tk.setOnClickListener(v -> oeffne("https://www.tiktok.com/@housi_666"));
        for (GlanzKnopf k : new GlanzKnopf[]{ig, tk}) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.topMargin = px(10);
            inhalt.addView(k, lp);
        }
    }

    private void oeffne(String url) {
        try {
            a.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception ignored) { }
    }

    // ------------------------------------------------------------------ Bausteine

    private int px(float v) { return Math.round(v * dp); }

    private GradientDrawable rund(int farbe, float radiusDp, int rand) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(farbe);
        g.setCornerRadius(radiusDp * dp);
        g.setStroke(Math.max(1, px(1)), rand);
        return g;
    }

    private TextView text(String s, float sp, int farbe, boolean fett) {
        TextView t = new TextView(a);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(farbe);
        if (fett) t.setTypeface(semi);
        return t;
    }
}
