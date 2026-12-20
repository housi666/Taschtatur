// Taschtatur v0.2.3.0 · Build 29 · 2026-12-20
package ch.housi.taschtatur;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.provider.Settings;

/** Einstellungen der Tastatur. Bleiben bei Updates erhalten (gleicher Paketname, gleiche Signatur). */
public final class Prefs {
    public static final String DATEI = "taschtatur";
    public static final String TON = "ton_modus";
    public static final String VIBRATION = "vibration_modus";
    public static final String PFEILREIHE = "pfeilreihe";
    public static final String VORSCHAU = "tastenvorschau";
    public static final String HOEHE = "tastaturhoehe";

    public static final String HOEHE_QUER = "tastaturhoehe_quer";
    public static final int MIN_HOCH = 80, MIN_QUER = 60, MAX_HOEHE = 130;

    /** Tastaturhoehe hochkant in Prozent, 80–130, Standard 100. */
    public static int hoehe(Context c) { return get(c).getInt(HOEHE, 100); }

    /** Tastaturhoehe im Querformat in Prozent, 60–130, Standard 80 (Wunsch Housi 20.12.2026). */
    public static int hoeheQuer(Context c) { return get(c).getInt(HOEHE_QUER, 80); }

    public static boolean vorschau(Context c) { return get(c).getBoolean(VORSCHAU, true); }

    /** Modus fuer Ton und Vibration. */
    public static final int WIE_HANDY = 0, EIN = 1, AUS = 2;

    // bis v0.1.1.0: Ein/Aus als boolean
    private static final String ALT_TON = "ton";
    private static final String ALT_VIBRATION = "vibration";

    private Prefs() { }

    public static SharedPreferences get(Context c) {
        return c.getSharedPreferences(DATEI, Context.MODE_PRIVATE);
    }

    public static int ton(Context c) { return modus(c, TON, ALT_TON); }

    public static int vibration(Context c) { return modus(c, VIBRATION, ALT_VIBRATION); }

    public static void setze(Context c, String key, int modus) {
        get(c).edit().putInt(key, modus).apply();
    }

    private static int modus(Context c, String key, String alt) {
        SharedPreferences p = get(c);
        if (p.contains(key)) return p.getInt(key, WIE_HANDY);
        // Uebernahme aus v0.1.1.0: bewusst ausgeschaltet bleibt aus, sonst neu "Wie Handy"
        if (p.contains(alt) && !p.getBoolean(alt, true)) return AUS;
        return WIE_HANDY;
    }

    // ---- Was ist auf dem Handy eingestellt? ----

    /** Einstellungen → Töne und Vibration → Systemtöne: Berührungstöne. */
    public static boolean handyBeruehrungstoene(Context c) {
        return Settings.System.getInt(c.getContentResolver(), Settings.System.SOUND_EFFECTS_ENABLED, 1) != 0;
    }

    /** Handy auf Lautlos oder Vibrieren gestellt? */
    public static boolean handyLautlos(Context c) {
        AudioManager a = (AudioManager) c.getSystemService(Context.AUDIO_SERVICE);
        return a != null && a.getRingerMode() != AudioManager.RINGER_MODE_NORMAL;
    }

    /** Einstellungen → Töne und Vibration → Systemvibration: Vibration bei Berührung. */
    public static boolean handyVibration(Context c) {
        return Settings.System.getInt(c.getContentResolver(), Settings.System.HAPTIC_FEEDBACK_ENABLED, 1) != 0;
    }
}
