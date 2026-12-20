// Taschtatur v0.2.4.0 · Build 30 · 2026-12-20
package ch.housi.taschtatur;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.inputmethod.InputMethodInfo;
import android.view.inputmethod.InputMethodManager;
import android.view.View;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Einstellungs-App (Launcher-Symbol): Einrichtungshilfe, Testfeld, Ton/Vibration, Tipps, Support, Changelog. */
public class SettingsActivity extends Activity {

    // Funktionsfarben der Knoepfe (P28): gleiche Aufgabe, gleiche Farbe
    private static final int F_EINRICHTEN = 0xFFFF2BD6;
    private static final int F_STANDARD = 0xFF9040F0;
    private static final int F_TIPPS = 0xFF1BA3A8;
    private static final int F_SUPPORT = 0xFF8A1538;
    private static final int F_CHANGELOG = 0xFF2A6BFF;
    private static final int F_RECHT = 0xFF818CF8;   // Rechtstexte (wie Lyricster s-terms)
    private static final int F_SPEICHERN = 0xFF22B04A; // Speichern = gruen (wie StageMate)
    private static final int F_SICHERN = 0xFF2A6BFF;   // Sichern (Export) = blau
    private static final int F_LADEN_DATEI = 0xFF9040F0; // Wiederherstellen (Import) = violett

    private static final int C_TEXT = 0xFFF2F3F7;
    private static final int C_GEDAEMPFT = 0xFF6B6E7B;

    private float dp;
    private Typeface semi;
    private TextView status;
    private TextView handy;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        dp = getResources().getDisplayMetrics().density;
        try { semi = getResources().getFont(R.font.inter_semibold); } catch (Exception e) { semi = Typeface.DEFAULT_BOLD; }

        ScrollView sv = new ScrollView(this);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        int pad = px(20);
        col.setPadding(pad, pad, pad, pad);
        sv.addView(col);

        // Kopf: Name + Phasen-Abzeichen
        LinearLayout kopf = new LinearLayout(this);
        kopf.setGravity(Gravity.CENTER_VERTICAL);
        // Schriftzug TASCHTATUR (Hypik, Housi) mit Leuchten statt Text
        Schriftzug titel = new Schriftzug(this, GlanzKnopf.AKZENT, 210);
        LinearLayout.LayoutParams tlp0 = new LinearLayout.LayoutParams(-2, -2);
        tlp0.leftMargin = -px(10);
        kopf.addView(titel, tlp0);
        TextView badge = text(Version.PHASE, 12, 0xFF0B0B10, true);
        badge.setBackground(new Glanz(badge, Glanz.VOLL, GlanzKnopf.AKZENT, 20));
        badge.setPadding(px(12), px(5), px(12), px(5));
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-2, -2);
        blp.leftMargin = px(2);
        kopf.addView(badge, blp);
        col.addView(kopf);
        // Erklaerungen stehen im Tipps-Fenster (Entscheid Housi 02.12.2026), hier nur Bedienelemente

        // Einrichten
        abschnitt(col, "Einrichten");
        status = text("", 15, C_TEXT, false);
        status.setLineSpacing(0, 1.3f);
        col.addView(status);
        GlanzKnopf ein = knopf(col, "1. Taschtatur einschalten", F_EINRICHTEN);
        ein.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
        GlanzKnopf std = knopf(col, "2. Als Standard wählen", F_STANDARD);
        std.setOnClickListener(v -> {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.showInputMethodPicker();
        });

        // Ausprobieren
        abschnitt(col, "Ausprobieren");
        EditText test = new EditText(this);
        test.setHint("Hier tippen …");
        test.setHintTextColor(C_GEDAEMPFT);
        test.setTextColor(C_TEXT);
        test.setMinLines(3);
        test.setGravity(Gravity.TOP);
        test.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        test.setBackground(new Glanz(test, Glanz.KARTE, GlanzKnopf.AKZENT, 12));
        test.setPadding(px(14), px(12), px(14), px(12));
        col.addView(test, new LinearLayout.LayoutParams(-1, -2));

        // Design
        abschnitt(col, "Design");
        baueDesign(col);

        // Ton & Vibration
        abschnitt(col, "Ton & Vibration");
        wahl(col, "Tastenton", Prefs.TON, Prefs.ton(this));
        wahl(col, "Vibration", Prefs.VIBRATION, Prefs.vibration(this));
        handy = text("", 13, C_GEDAEMPFT, false);
        handy.setLineSpacing(0, 1.3f);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(-1, -2);
        hlp.topMargin = px(10);
        col.addView(handy, hlp);

        // Sichern und Wiederherstellen (Datei, Android-Dateiauswahl)
        abschnitt(col, "Sichern");
        LinearLayout sreihe = new LinearLayout(this);
        GlanzKnopf sichern = new GlanzKnopf(this, "Sichern", F_SICHERN);
        GlanzKnopf zurueck = new GlanzKnopf(this, "Wiederherstellen", F_LADEN_DATEI);
        LinearLayout.LayoutParams s1 = new LinearLayout.LayoutParams(0, -2, 1f);
        s1.rightMargin = px(8);
        sichern.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        zurueck.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        sreihe.addView(sichern, s1);
        sreihe.addView(zurueck, new LinearLayout.LayoutParams(0, -2, 1f));
        col.addView(sreihe, new LinearLayout.LayoutParams(-1, -2));
        sichern.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                    .setType("application/json").putExtra(Intent.EXTRA_TITLE, Sicherung.DATEINAME);
            startActivityForResult(i, RC_SICHERN);
        });
        zurueck.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                    .setType("*/*");
            startActivityForResult(i, RC_LADEN);
        });

        // Update (P29)
        abschnitt(col, "Update");
        baueUpdate(col);

        // Hilfe
        abschnitt(col, "Hilfe");
        // 2 × 2: Tipps, Support / Changelog, Rechtstexte
        GlanzKnopf tipps = new GlanzKnopf(this, "Tipps", F_TIPPS);
        GlanzKnopf support = new GlanzKnopf(this, "Support", F_SUPPORT);
        GlanzKnopf log = new GlanzKnopf(this, "Changelog", F_CHANGELOG);
        GlanzKnopf recht = new GlanzKnopf(this, "Rechtstexte", F_RECHT);
        GlanzKnopf[][] raster = {{tipps, support}, {log, recht}};
        for (GlanzKnopf[] paar : raster) {
            LinearLayout reihe = new LinearLayout(this);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2);
            rlp.bottomMargin = px(8);
            col.addView(reihe, rlp);
            for (GlanzKnopf k : paar) {
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
                lp.rightMargin = k == paar[1] ? 0 : px(8);
                k.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                reihe.addView(k, lp);
            }
        }
        tipps.setOnClickListener(v -> Fenster.tipps(this));
        support.setOnClickListener(v -> Fenster.support(this));
        log.setOnClickListener(v -> Fenster.changelog(this));
        recht.setOnClickListener(v -> Fenster.rechtstexte(this));

        // Fusszeile (P15)
        TextView fuss = text("Taschtatur · v" + Version.VERSION + " · Build " + Version.BUILD
                + "\nMade by Housi · Coded with Claude", 12, C_GEDAEMPFT, false);
        fuss.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(-1, -2);
        flp.topMargin = px(32);
        col.addView(fuss, flp);

        setContentView(sv);
        if (Updater.AKTION_STATUS.equals(getIntent().getAction())) Updater.get(this).statusAuswerten(this, getIntent());
        else if (Prefs.get(this).getBoolean(K_UPDATE_AUTO, false)) Updater.get(this).pruefen();
    }

    private static final int RC_SICHERN = 41, RC_LADEN = 42;

    /** Rueckkehr aus der Android-Dateiauswahl: Sicherung schreiben bzw. einlesen. */
    @Override
    protected void onActivityResult(int rc, int ergebnis, Intent daten) {
        super.onActivityResult(rc, ergebnis, daten);
        if (ergebnis != RESULT_OK || daten == null || daten.getData() == null) return;
        android.net.Uri uri = daten.getData();
        try {
            if (rc == RC_SICHERN) {
                try (java.io.OutputStream out = getContentResolver().openOutputStream(uri, "wt")) {
                    out.write(Sicherung.alsJson(this).getBytes(java.nio.charset.StandardCharsets.UTF_8));
                }
                android.widget.Toast.makeText(this, "Gesichert", android.widget.Toast.LENGTH_SHORT).show();
            } else if (rc == RC_LADEN) {
                StringBuilder sb = new StringBuilder();
                try (java.io.BufferedReader r = new java.io.BufferedReader(new java.io.InputStreamReader(
                        getContentResolver().openInputStream(uri), java.nio.charset.StandardCharsets.UTF_8))) {
                    String z;
                    while ((z = r.readLine()) != null) sb.append(z).append('\n');
                }
                String text = sb.toString();
                Fenster.frage(this, "Wiederherstellen", "Alle Einstellungen durch die Sicherung ersetzen?",
                        "Wiederherstellen", F_LADEN_DATEI, () -> {
                            try {
                                int n = Sicherung.ausJson(this, text);
                                android.widget.Toast.makeText(this, n + " Einstellungen wiederhergestellt",
                                        android.widget.Toast.LENGTH_SHORT).show();
                                recreate(); // App neu aufbauen, damit alles die neuen Werte zeigt
                            } catch (Exception e) {
                                android.widget.Toast.makeText(this, "Keine gültige Taschtatur-Sicherung",
                                        android.widget.Toast.LENGTH_LONG).show();
                            }
                        });
            }
        } catch (Exception e) {
            android.widget.Toast.makeText(this, "Datei konnte nicht gelesen oder geschrieben werden",
                    android.widget.Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        if (Updater.AKTION_STATUS.equals(i.getAction())) Updater.get(this).statusAuswerten(this, i);
    }

    @Override
    protected void onResume() {
        super.onResume();
        zeigeStatus();
        Updater.get(this).setZuhoerer(u -> zeigeUpdate());
        zeigeUpdate();
    }

    @Override
    protected void onPause() {
        super.onPause();
        Updater.get(this).setZuhoerer(null);
    }

    // ------------------------------------------------------------------ Update (P29)

    private static final String K_UPDATE_AUTO = "update_auto";
    // Funktionsfarben wie Lyricster: pruefen blau, laden pink, abbrechen rot, installieren gruen
    private static final int F_PRUEFEN = 0xFF4D8DFF, F_LADEN = 0xFFFF2D78, F_ABBRECHEN = 0xFFFF4D4D,
            F_INSTALLIEREN = 0xFF2EE66B;
    private TextView updateText;
    private android.widget.ProgressBar updateBalken;
    private LinearLayout updateKnoepfe;

    private void baueUpdate(LinearLayout col) {
        updateText = text("", 14, C_TEXT, false);
        updateText.setLineSpacing(0, 1.25f);
        col.addView(updateText);
        updateBalken = new android.widget.ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        updateBalken.setMax(1000);
        updateBalken.setProgressTintList(android.content.res.ColorStateList.valueOf(GlanzKnopf.AKZENT));
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-1, px(10));
        blp.topMargin = px(8);
        col.addView(updateBalken, blp);
        updateKnoepfe = new LinearLayout(this);
        updateKnoepfe.setOrientation(LinearLayout.VERTICAL);
        col.addView(updateKnoepfe, new LinearLayout.LayoutParams(-1, -2));
        segment(col, "Automatisch prüfen", new String[]{"Aus", "Ein"}, new float[]{1f, 1f},
                new int[]{0, 1}, Prefs.get(this).getBoolean(K_UPDATE_AUTO, false) ? 1 : 0,
                w -> Prefs.get(this).edit().putBoolean(K_UPDATE_AUTO, w == 1).apply());
    }

    private void zeigeUpdate() {
        if (updateText == null) return;
        Updater u = Updater.get(this);
        String t = u.meldung.isEmpty() ? "Installiert: v" + Version.VERSION + " · Build " + Version.BUILD : u.meldung;
        updateText.setText(t);
        boolean laedt = u.phase == Updater.Phase.LAEDT || u.phase == Updater.Phase.PRUEFSUMME;
        updateBalken.setVisibility(laedt ? View.VISIBLE : View.GONE);
        if (u.groesse > 0) updateBalken.setProgress((int) (1000 * u.geladen / u.groesse));
        updateBalken.setIndeterminate(u.phase == Updater.Phase.PRUEFSUMME || u.groesse <= 0);
        if (laedt && u.groesse > 0) {
            updateText.setText(t + "\n" + (u.geladen / 1024) + " von " + (u.groesse / 1024) + " KB");
        }

        updateKnoepfe.removeAllViews();
        switch (u.phase) {
            case LAEDT:
                knopf(updateKnoepfe, "Abbrechen", F_ABBRECHEN).setOnClickListener(v -> u.abbrechen());
                break;
            case PRUEFT:
            case PRUEFSUMME:
                break;
            case VERFUEGBAR:
                knopf(updateKnoepfe, "Herunterladen (v" + u.version + ")", F_LADEN).setOnClickListener(v -> u.laden());
                break;
            case BEREIT:
                if (!u.darfInstallieren()) {
                    updateText.setText(t + "\nZuerst erlauben: Taschtatur darf Apps installieren (nur für Updates).");
                    knopf(updateKnoepfe, "Installieren erlauben", F_INSTALLIEREN).setOnClickListener(v -> u.erlaubnisOeffnen(this));
                } else {
                    knopf(updateKnoepfe, "Installieren", F_INSTALLIEREN).setOnClickListener(v -> u.installieren(this));
                }
                break;
            default:
                knopf(updateKnoepfe, "Nach Updates suchen", F_PRUEFEN).setOnClickListener(v -> u.pruefen());
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) zeigeStatus(); // nach der Tastaturauswahl kommt kein onResume
    }

    private void zeigeStatus() {
        boolean an = false;
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            for (InputMethodInfo i : imm.getEnabledInputMethodList()) {
                if (getPackageName().equals(i.getPackageName())) { an = true; break; }
            }
        }
        String def = Settings.Secure.getString(getContentResolver(), Settings.Secure.DEFAULT_INPUT_METHOD);
        boolean std = def != null && def.startsWith(getPackageName() + "/");
        status.setText((an ? "✓ Eingeschaltet" : "✗ Noch nicht eingeschaltet") + "\n"
                + (std ? "✓ Ist die Standard-Tastatur" : "✗ Noch nicht Standard-Tastatur"));

        // Was ist auf dem Handy eingestellt? (gilt fuer «Wie Handy»)
        boolean toene = Prefs.handyBeruehrungstoene(this);
        boolean lautlos = Prefs.handyLautlos(this);
        boolean vib = Prefs.handyVibration(this);
        handy.setText("Dein Handy jetzt:\n"
                + "• Berührungstöne " + (toene ? "an" : "aus")
                + (lautlos ? " · Handy auf Lautlos/Vibrieren" : "")
                + " → Ton «Wie Handy»: " + (toene && !lautlos ? "an" : "aus") + "\n"
                + "• Vibration bei Berührung " + (vib ? "an" : "aus")
                + " → Vibration «Wie Handy»: " + (vib ? "an" : "aus"));
    }

    // ------------------------------------------------------------------ Bausteine

    private int px(float v) { return Math.round(v * dp); }

    private TextView text(String s, float sp, int farbe, boolean fett) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(farbe);
        if (fett) t.setTypeface(semi);
        return t;
    }

    private void abschnitt(LinearLayout col, String titel) {
        TextView t = text(titel.toUpperCase(), 13, GlanzKnopf.AKZENT, true);
        t.setLetterSpacing(0.08f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = px(26);
        lp.bottomMargin = px(8);
        col.addView(t, lp);
    }

    private GlanzKnopf knopf(LinearLayout col, String s, int farbe) {
        GlanzKnopf k = new GlanzKnopf(this, s, farbe);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = px(10);
        lp.bottomMargin = px(6);
        col.addView(k, lp);
        return k;
    }

    /** Dreifach-Wahl «Wie Handy | Ein | Aus» als Segment-Leiste. */
    private void wahl(LinearLayout col, String titel, String key, int wert) {
        segment(col, titel, new String[]{"Wie Handy", "Ein", "Aus"}, new float[]{1.4f, 1f, 1f},
                new int[]{Prefs.WIE_HANDY, Prefs.EIN, Prefs.AUS}, wert, w -> Prefs.setze(this, key, w));
    }

    interface Wert { void gewaehlt(int w); }

    /** Segment-Leiste: eine Wahl aus mehreren, gewaehlt = glaenzende Pille. */
    private void segment(LinearLayout col, String titel, String[] namen, float[] gewichte, int[] werte, int wert, Wert ziel) {
        col.addView(text(titel, 15, C_TEXT, true));
        LinearLayout leiste = new LinearLayout(this);
        leiste.setBackground(new Glanz(leiste, Glanz.KNOPF, 0xFF4A4D5C, 12));
        leiste.setPadding(px(3), px(3), px(3), px(3));
        TextView[] teile = new TextView[namen.length];
        for (int i = 0; i < namen.length; i++) {
            final int w = werte[i];
            TextView t = text(namen[i], 14, C_TEXT, true);
            t.setGravity(Gravity.CENTER);
            t.setPadding(0, px(9), 0, px(9));
            t.setOnClickListener(v -> {
                ziel.gewaehlt(w);
                markiere(teile, werte, w);
            });
            leiste.addView(t, new LinearLayout.LayoutParams(0, -2, gewichte[i]));
            teile[i] = t;
        }
        markiere(teile, werte, wert);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = px(6);
        lp.bottomMargin = px(12);
        col.addView(leiste, lp);
    }

    private void markiere(TextView[] teile, int[] werte, int wert) {
        for (int i = 0; i < teile.length; i++) {
            boolean an = werte[i] == wert;
            teile[i].setBackground(an ? new Glanz(teile[i], Glanz.VOLL, GlanzKnopf.AKZENT, 9) : null);
            teile[i].setTextColor(an ? 0xFF0B0B10 : 0xFFB8BAC4);
        }
    }

    // ------------------------------------------------------------------ Design

    private static final int C_TEXT2 = 0xFFB8BAC4;
    private Design design;
    private KeyboardView vorschau;
    private LinearLayout designTeil;

    private void baueDesign(LinearLayout col) {
        design = Design.laden(this);
        vorschau = new KeyboardView(this);
        vorschau.setDesign(design.kopie());
        vorschau.setTastenVorschau(Prefs.vorschau(this));
        vorschau.setPfeilreihe(Prefs.get(this).getBoolean(Prefs.PFEILREIHE, true));
        vorschau.setHoehe(Prefs.hoehe(this));
        LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(-1, -2);
        vlp.topMargin = px(8);
        col.addView(vorschau, vlp);
        designTeil = new LinearLayout(this);
        designTeil.setOrientation(LinearLayout.VERTICAL);
        col.addView(designTeil, new LinearLayout.LayoutParams(-1, -2));
        designNeu();
    }

    /** Design-Bedienelemente neu aufbauen (nach jeder Aenderung, damit Markierungen stimmen). */
    private void designNeu() {
        designTeil.removeAllViews();

        // Vorlagen
        TextView vt = text("Vorlagen", 15, C_TEXT, true);
        LinearLayout.LayoutParams vtlp = new LinearLayout.LayoutParams(-1, -2);
        vtlp.topMargin = px(16);
        designTeil.addView(vt, vtlp);
        HorizontalScrollView hs = new HorizontalScrollView(this);
        hs.setHorizontalScrollBarEnabled(false);
        LinearLayout reihe = new LinearLayout(this);
        hs.addView(reihe);
        // Fertige Vorlagen, danach eigene Designs (lange druecken = loeschen), zuletzt «+ Speichern»
        java.util.List<Design.Vorlage> alleVorlagen = new java.util.ArrayList<>(java.util.Arrays.asList(Design.vorlagen()));
        int fertige = alleVorlagen.size();
        alleVorlagen.addAll(Design.eigene(this));
        for (int i = 0; i < alleVorlagen.size(); i++) {
            Design.Vorlage v = alleVorlagen.get(i);
            boolean eigenes = i >= fertige;
            LinearLayout karte = new LinearLayout(this);
            karte.setOrientation(LinearLayout.VERTICAL);
            karte.setGravity(Gravity.CENTER_HORIZONTAL);
            Muster m = new Muster(this, v.design.hintergrund).hoehe(64);
            m.setMiniTastatur(v.design.akzent, v.design.taste);
            m.setGewaehlt(Design.gleich(v.design.akzent, design.akzent)
                    && Design.gleich(v.design.hintergrund, design.hintergrund) && v.design.taste == design.taste);
            m.setOnClickListener(x -> setzeDesign(v.design.kopie()));
            if (eigenes) {
                m.setOnLongClickListener(x -> {
                    Fenster.frage(this, "Design löschen", "«" + v.name + "» löschen?", "Löschen", Fenster.F_LOESCHEN, () -> {
                        Design.eigenesLoeschen(this, v.name);
                        designNeu();
                    });
                    return true;
                });
            }
            karte.addView(m, new LinearLayout.LayoutParams(px(104), px(64)));
            TextView n = text(v.name, 12, eigenes ? GlanzKnopf.AKZENT : C_TEXT2, true);
            n.setGravity(Gravity.CENTER);
            n.setSingleLine(true);
            n.setEllipsize(android.text.TextUtils.TruncateAt.END);
            karte.addView(n, new LinearLayout.LayoutParams(px(104), -2));
            LinearLayout.LayoutParams klp = new LinearLayout.LayoutParams(-2, -2);
            klp.rightMargin = px(10);
            reihe.addView(karte, klp);
        }
        GlanzKnopf plus = new GlanzKnopf(this, "+\nSpeichern", F_SPEICHERN);
        plus.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        plus.setPadding(0, 0, 0, 0);
        plus.setOnClickListener(x -> Fenster.nameEingeben(this, "Design speichern",
                "Mein Design " + (Design.eigene(this).size() + 1), name -> {
                    Design.eigenesSpeichern(this, name, design);
                    designNeu();
                }));
        reihe.addView(plus, new LinearLayout.LayoutParams(px(104), px(64)));
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(-1, -2);
        hlp.topMargin = px(8);
        designTeil.addView(hs, hlp);

        // Einzelne Farben
        farbZeile("Akzent", design.akzent, () ->
                Fenster.verlaufWahl(this, "Akzent", Design.AKZENTE, design.akzent, f -> {
                    design.akzent = f;
                    setzeDesign(design);
                }));
        farbZeile("Hintergrund", design.hintergrund, () ->
                Fenster.verlaufWahl(this, "Hintergrund", Design.HINTERGRUENDE, design.hintergrund, f -> {
                    design.hintergrund = f;
                    setzeDesign(design);
                }));
        farbZeile("Tasten", new int[]{design.taste}, () ->
                Fenster.farbwahl(this, "Tasten", design.taste, c -> {
                    design.taste = c;
                    setzeDesign(design);
                }));

        View abstand = new View(this);
        designTeil.addView(abstand, new LinearLayout.LayoutParams(-1, px(8)));
        baueHoehe(designTeil);
        segment(designTeil, "Pfeilreihe", new String[]{"Ein", "Aus"}, new float[]{1f, 1f},
                new int[]{1, 0}, Prefs.get(this).getBoolean(Prefs.PFEILREIHE, true) ? 1 : 0, w -> {
                    Prefs.get(this).edit().putBoolean(Prefs.PFEILREIHE, w == 1).apply();
                    vorschau.setPfeilreihe(w == 1);
                });
        segment(designTeil, "Gedrückte Taste gross anzeigen", new String[]{"Ein", "Aus"}, new float[]{1f, 1f},
                new int[]{1, 0}, Prefs.vorschau(this) ? 1 : 0, w -> {
                    Prefs.get(this).edit().putBoolean(Prefs.VORSCHAU, w == 1).apply();
                    vorschau.setTastenVorschau(w == 1);
                });
        segment(designTeil, "Leuchten", new String[]{"Ein", "Aus"}, new float[]{1f, 1f},
                new int[]{1, 0}, design.leuchten ? 1 : 0, w -> {
                    design.leuchten = w == 1;
                    speichereDesign();
                });
        segment(designTeil, "Bewegung der Verläufe", new String[]{"Aus", "Langsam", "Mittel", "Schnell"},
                new float[]{1f, 1.25f, 1.05f, 1.15f},
                new int[]{Design.BEW_AUS, Design.BEW_LANGSAM, Design.BEW_MITTEL, Design.BEW_SCHNELL},
                design.bewegung, w -> {
                    design.bewegung = w;
                    speichereDesign();
                });
    }

    /** Tastaturhoehe hoch und quer per Schieberegler, Vorschau aendert sich sofort. */
    private void baueHoehe(LinearLayout col) {
        hoeheRegler(col, "Tastaturhöhe", Prefs.HOEHE, Prefs.MIN_HOCH, Prefs.hoehe(this), false);
        hoeheRegler(col, "Tastaturhöhe quer", Prefs.HOEHE_QUER, Prefs.MIN_QUER, Prefs.hoeheQuer(this), true);
    }

    /** Ein Regler von min bis 130 % in 5er-Schritten. Quer: Vorschau nur waehrend des Ziehens. */
    private void hoeheRegler(LinearLayout col, String titel, String schluessel, int min, int aktuell, boolean quer) {
        LinearLayout kopf = new LinearLayout(this);
        kopf.setGravity(Gravity.CENTER_VERTICAL);
        kopf.addView(text(titel, 15, C_TEXT, true), new LinearLayout.LayoutParams(0, -2, 1f));
        TextView wert = text(aktuell + " %", 15, GlanzKnopf.AKZENT, true);
        kopf.addView(wert);
        col.addView(kopf);
        android.widget.SeekBar regler = new android.widget.SeekBar(this);
        regler.setMax((Prefs.MAX_HOEHE - min) / 5);
        regler.setProgress((aktuell - min) / 5);
        android.content.res.ColorStateList pink = android.content.res.ColorStateList.valueOf(GlanzKnopf.AKZENT);
        regler.setProgressTintList(pink);
        regler.setThumbTintList(pink);
        regler.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(android.widget.SeekBar s, int p, boolean vomFinger) {
                int prozent = min + p * 5;
                wert.setText(prozent + " %");
                Prefs.get(SettingsActivity.this).edit().putInt(schluessel, prozent).apply();
                vorschau.setHoehe(prozent);
            }
            @Override public void onStartTrackingTouch(android.widget.SeekBar s) { }
            @Override public void onStopTrackingTouch(android.widget.SeekBar s) {
                if (quer) vorschau.setHoehe(Prefs.hoehe(SettingsActivity.this)); // Vorschau ist hochkant
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = px(6);
        lp.bottomMargin = px(14);
        col.addView(regler, lp);
    }

    private void farbZeile(String titel, int[] farben, Runnable klick) {
        LinearLayout z = new LinearLayout(this);
        z.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout txt = new LinearLayout(this);
        txt.setOrientation(LinearLayout.VERTICAL);
        txt.addView(text(titel, 15, C_TEXT, true));
        z.addView(txt, new LinearLayout.LayoutParams(0, -2, 1f));
        Muster m = new Muster(this, farben).hoehe(40);
        m.setOnClickListener(x -> klick.run());
        z.addView(m, new LinearLayout.LayoutParams(px(150), px(40)));
        z.setOnClickListener(x -> klick.run());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = px(14);
        designTeil.addView(z, lp);
    }

    private void setzeDesign(Design d) {
        design = d;
        speichereDesign();
        designNeu();
    }

    private void speichereDesign() {
        design.speichern(this);
        vorschau.setDesign(design.kopie());
    }
}
