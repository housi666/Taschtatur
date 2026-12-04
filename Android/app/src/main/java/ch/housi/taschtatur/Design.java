// Taschtatur v0.2.1.0 · Build 26 · 2026-12-05
package ch.housi.taschtatur;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;

/**
 * Aussehen der Tastatur: Akzent (Schrift, Tastenrand, Leuchten) und Hintergrund je als Farbe oder Verlauf,
 * Tastenfarbe, Leuchten, Bewegung (fliessender Verlauf). Wird in den Einstellungen gespeichert.
 */
public final class Design {

    public static final int BEW_AUS = 0, BEW_LANGSAM = 1, BEW_MITTEL = 2, BEW_SCHNELL = 3;
    /** Dauer eines Durchlaufs je Bewegungsstufe (ms). */
    public static final long[] BEW_MS = {0, 14000, 7000, 3500};

    public int[] akzent;
    public int[] hintergrund;
    public int taste;
    public boolean leuchten;
    public int bewegung;

    public Design(int[] akzent, int[] hintergrund, int taste, boolean leuchten, int bewegung) {
        this.akzent = akzent;
        this.hintergrund = hintergrund;
        this.taste = taste;
        this.leuchten = leuchten;
        this.bewegung = bewegung;
    }

    public Design kopie() {
        return new Design(akzent.clone(), hintergrund.clone(), taste, leuchten, bewegung);
    }

    // ------------------------------------------------------------------ Verlaeufe

    /** Benannter Verlauf (eine Farbe = einfarbig). */
    public static final class Verlauf {
        public final String name;
        public final int[] farben;
        Verlauf(String name, int... farben) { this.name = name; this.farben = farben; }
    }

    /** Fuer Akzent: hell und leuchtend. Regenbogen = Housis Verlauf der MainPage. */
    public static final Verlauf[] AKZENTE = {
            new Verlauf("Neon-Pink", 0xFFFF2BD6),
            new Verlauf("Synthwave", 0xFFFF2BD6, 0xFF9040F0, 0xFF4DD4FF),
            new Verlauf("Regenbogen", 0xFFE8A33D, 0xFFFFD23A, 0xFF4DD4FF, 0xFF2A6BFF, 0xFFD01FD0),
            new Verlauf("Sonnenuntergang", 0xFFFF4D4D, 0xFFFF8A3D, 0xFFFFD23A),
            new Verlauf("Ozean", 0xFF1BA3A8, 0xFF4DD4FF, 0xFF2A6BFF),
            new Verlauf("Aurora", 0xFF2EE66B, 0xFF1BA3A8, 0xFF9040F0),
            new Verlauf("Lava", 0xFFFF2D78, 0xFFFF4D4D, 0xFFE8A33D),
            new Verlauf("Gift", 0xFF2EE66B, 0xFFD4FF3D),
            new Verlauf("Eis", 0xFFFFFFFF, 0xFF4DD4FF),
            new Verlauf("Carbon", 0xFF9AA0B4, 0xFFE8E9EE),
    };

    /** Fuer den Hintergrund: dunkel, damit die Schrift lesbar bleibt. */
    public static final Verlauf[] HINTERGRUENDE = {
            new Verlauf("Nacht", 0xFF0B0B10),
            new Verlauf("Carbon", 0xFF15161C, 0xFF23252E),
            new Verlauf("Mitternacht", 0xFF0B0B10, 0xFF1A0B2E),
            new Verlauf("Purpur", 0xFF1A0B1E, 0xFF2A0B3A, 0xFF0B0B10),
            new Verlauf("Tiefsee", 0xFF05121A, 0xFF0B2A3A),
            new Verlauf("Wald", 0xFF07140D, 0xFF0E2A1A),
            new Verlauf("Glut", 0xFF1A0808, 0xFF2A1208),
            new Verlauf("Regenbogen dunkel", 0xFF2A1D0B, 0xFF0B222A, 0xFF0B142A, 0xFF240A24),
    };

    /** Schnellwahl im Farbfeld: Funktions- und Akzentfarben aus dem Regelwerk, dazu Grautoene. */
    public static final int[] SCHNELLWAHL = {
            0xFFFF2BD6, 0xFFD01FD0, 0xFF9040F0, 0xFF4B3FD0, 0xFF2A6BFF, 0xFF4DD4FF, 0xFF1BA3A8, 0xFF22B04A,
            0xFF2EE66B, 0xFFFFD23A, 0xFFE8A33D, 0xFFFF8A3D, 0xFFFF2D78, 0xFFFF4D4D, 0xFF8A1538, 0xFFFFFFFF,
            0xFFE8E9EE, 0xFF9AA0B4, 0xFF6B6E7B, 0xFF2A2B35, 0xFF17171F, 0xFF0B0B10, 0xFF000000,
    };

    // ------------------------------------------------------------------ Vorlagen

    public static final class Vorlage {
        public final String name;
        public final Design design;
        Vorlage(String name, Design d) { this.name = name; this.design = d; }
    }

    public static Vorlage[] vorlagen() {
        return new Vorlage[]{
                new Vorlage("Neon-Pink", new Design(f(0xFFFF2BD6), f(0xFF0B0B10), 0xFF17171F, true, BEW_AUS)),
                new Vorlage("Carbon", new Design(f(0xFF9AA0B4, 0xFFE8E9EE), f(0xFF15161C, 0xFF23252E), 0xFF1F2027, false, BEW_AUS)),
                new Vorlage("Synthwave", new Design(f(0xFFFF2BD6, 0xFF9040F0, 0xFF4DD4FF), f(0xFF1A0B1E, 0xFF2A0B3A, 0xFF0B0B10), 0xFF1A1424, true, BEW_LANGSAM)),
                new Vorlage("Regenbogen", new Design(f(0xFFE8A33D, 0xFFFFD23A, 0xFF4DD4FF, 0xFF2A6BFF, 0xFFD01FD0), f(0xFF0B0B10), 0xFF17171F, true, BEW_MITTEL)),
                new Vorlage("Ozean", new Design(f(0xFF1BA3A8, 0xFF4DD4FF, 0xFF2A6BFF), f(0xFF05121A, 0xFF0B2A3A), 0xFF0E1C26, true, BEW_LANGSAM)),
                new Vorlage("Aurora", new Design(f(0xFF2EE66B, 0xFF1BA3A8, 0xFF9040F0), f(0xFF0B0B10, 0xFF1A0B2E), 0xFF141420, true, BEW_LANGSAM)),
                new Vorlage("Lava", new Design(f(0xFFFF2D78, 0xFFFF4D4D, 0xFFE8A33D), f(0xFF1A0808, 0xFF2A1208), 0xFF201212, true, BEW_MITTEL)),
        };
    }

    private static int[] f(int... c) { return c; }

    public static Design standard() { return vorlagen()[0].design.kopie(); }

    // ------------------------------------------------------------------ Speichern

    private static final String K_AKZENT = "design_akzent";
    private static final String K_HINTERGRUND = "design_hintergrund";
    private static final String K_TASTE = "design_taste";
    private static final String K_LEUCHTEN = "design_leuchten";
    private static final String K_BEWEGUNG = "design_bewegung";

    public static Design laden(Context c) {
        SharedPreferences p = Prefs.get(c);
        Design s = standard();
        return new Design(
                lese(p.getString(K_AKZENT, null), s.akzent),
                lese(p.getString(K_HINTERGRUND, null), s.hintergrund),
                p.getInt(K_TASTE, s.taste),
                p.getBoolean(K_LEUCHTEN, s.leuchten),
                p.getInt(K_BEWEGUNG, s.bewegung));
    }

    public void speichern(Context c) {
        Prefs.get(c).edit()
                .putString(K_AKZENT, schreibe(akzent))
                .putString(K_HINTERGRUND, schreibe(hintergrund))
                .putInt(K_TASTE, taste)
                .putBoolean(K_LEUCHTEN, leuchten)
                .putInt(K_BEWEGUNG, bewegung)
                .apply();
    }

    // ------------------------------------------------------------------ Eigene Designs (Wunsch Housi 05.12.2026)

    private static final String K_EIGENE = "design_eigene";

    /** Eigene, unter einem Namen gespeicherte Designs (JSON-Liste in den Einstellungen). */
    public static java.util.List<Vorlage> eigene(Context c) {
        java.util.List<Vorlage> l = new java.util.ArrayList<>();
        try {
            org.json.JSONArray a = new org.json.JSONArray(Prefs.get(c).getString(K_EIGENE, "[]"));
            Design s = standard();
            for (int i = 0; i < a.length(); i++) {
                org.json.JSONObject o = a.getJSONObject(i);
                l.add(new Vorlage(o.getString("name"), new Design(
                        lese(o.optString("akzent"), s.akzent), lese(o.optString("hintergrund"), s.hintergrund),
                        o.optInt("taste", s.taste), o.optBoolean("leuchten", true), o.optInt("bewegung", 0))));
            }
        } catch (Exception ignored) { }
        return l;
    }

    private static void eigeneSchreiben(Context c, java.util.List<Vorlage> l) {
        org.json.JSONArray a = new org.json.JSONArray();
        try {
            for (Vorlage v : l) {
                org.json.JSONObject o = new org.json.JSONObject();
                o.put("name", v.name);
                o.put("akzent", schreibe(v.design.akzent));
                o.put("hintergrund", schreibe(v.design.hintergrund));
                o.put("taste", v.design.taste);
                o.put("leuchten", v.design.leuchten);
                o.put("bewegung", v.design.bewegung);
                a.put(o);
            }
        } catch (Exception ignored) { }
        Prefs.get(c).edit().putString(K_EIGENE, a.toString()).apply();
    }

    /** Unter diesem Namen speichern; gleicher Name (ohne Gross/Klein) wird ueberschrieben. */
    public static void eigenesSpeichern(Context c, String name, Design d) {
        java.util.List<Vorlage> l = eigene(c);
        for (int i = l.size() - 1; i >= 0; i--) if (l.get(i).name.equalsIgnoreCase(name)) l.remove(i);
        l.add(new Vorlage(name, d.kopie()));
        eigeneSchreiben(c, l);
    }

    public static void eigenesLoeschen(Context c, String name) {
        java.util.List<Vorlage> l = eigene(c);
        for (int i = l.size() - 1; i >= 0; i--) if (l.get(i).name.equals(name)) l.remove(i);
        eigeneSchreiben(c, l);
    }

    public static String hex(int c) { return String.format("#%06X", c & 0xFFFFFF); }

    static String schreibe(int[] f) {
        StringBuilder sb = new StringBuilder();
        for (int c : f) { if (sb.length() > 0) sb.append(','); sb.append(hex(c)); }
        return sb.toString();
    }

    static int[] lese(String s, int[] ersatz) {
        if (s == null || s.isEmpty()) return ersatz;
        try {
            String[] t = s.split(",");
            int[] f = new int[t.length];
            for (int i = 0; i < t.length; i++) f[i] = Color.parseColor(t[i].trim());
            return f;
        } catch (Exception e) {
            return ersatz;
        }
    }

    /** Gleiche Farben? (zum Markieren der gewaehlten Vorlage) */
    public static boolean gleich(int[] a, int[] b) {
        if (a.length != b.length) return false;
        for (int i = 0; i < a.length; i++) if ((a[i] | 0xFF000000) != (b[i] | 0xFF000000)) return false;
        return true;
    }

    /** Durchschnittsfarbe eines Verlaufs (z. B. fuer Popups). */
    public static int mittel(int[] f) {
        int r = 0, g = 0, b = 0;
        for (int c : f) { r += Color.red(c); g += Color.green(c); b += Color.blue(c); }
        return Color.rgb(r / f.length, g / f.length, b / f.length);
    }
}
