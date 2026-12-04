// Taschtatur v0.2.1.0 · Build 26 · 2026-12-05
package ch.housi.taschtatur;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.util.Iterator;
import java.util.Map;

/**
 * Sichern und Wiederherstellen (Wunsch Housi 05.12.2026): alle Einstellungen von Taschtatur
 * (Design, eigene Designs, Ton, Vibration, Höhe, Pfeilreihe, Emoji-Favoriten und Zuletzt) als JSON-Datei.
 * Die Datei legt der Nutzer selbst ab (Android-Dateiauswahl), dafür braucht es keine Berechtigung.
 */
public final class Sicherung {

    private Sicherung() { }

    public static final String DATEINAME = "Taschtatur_Sicherung.json";

    /** Alle Einstellungen als JSON-Text, jeder Wert mit seinem Typ. */
    public static String alsJson(Context c) throws Exception {
        JSONObject werte = new JSONObject();
        for (Map.Entry<String, ?> e : Prefs.get(c).getAll().entrySet()) {
            Object w = e.getValue();
            JSONObject o = new JSONObject();
            if (w instanceof Boolean) o.put("typ", "b");
            else if (w instanceof Integer) o.put("typ", "i");
            else if (w instanceof Long) o.put("typ", "l");
            else if (w instanceof Float) o.put("typ", "f");
            else if (w instanceof String) o.put("typ", "s");
            else continue;
            o.put("wert", w);
            werte.put(e.getKey(), o);
        }
        JSONObject alles = new JSONObject();
        alles.put("app", "Taschtatur");
        alles.put("version", Version.VERSION);
        alles.put("build", Version.BUILD);
        alles.put("einstellungen", werte);
        return alles.toString(2);
    }

    /** Liest eine Sicherung ein und ersetzt alle Einstellungen. Gibt die Anzahl Werte zurueck. */
    public static int ausJson(Context c, String text) throws Exception {
        JSONObject alles = new JSONObject(text);
        if (!"Taschtatur".equals(alles.optString("app"))) throw new IllegalArgumentException("Keine Taschtatur-Sicherung");
        JSONObject werte = alles.getJSONObject("einstellungen");
        SharedPreferences.Editor ed = Prefs.get(c).edit().clear();
        int n = 0;
        for (Iterator<String> it = werte.keys(); it.hasNext(); ) {
            String k = it.next();
            JSONObject o = werte.getJSONObject(k);
            switch (o.optString("typ")) {
                case "b": ed.putBoolean(k, o.getBoolean("wert")); break;
                case "i": ed.putInt(k, o.getInt("wert")); break;
                case "l": ed.putLong(k, o.getLong("wert")); break;
                case "f": ed.putFloat(k, (float) o.getDouble("wert")); break;
                case "s": ed.putString(k, o.getString("wert")); break;
                default: continue;
            }
            n++;
        }
        ed.apply();
        return n;
    }
}
