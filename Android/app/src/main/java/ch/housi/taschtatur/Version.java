// Taschtatur v0.1.6.0 · Build 16 · 2026-12-01
package ch.housi.taschtatur;

/**
 * Einzige Quelle fuer Version und Build. bauen.ps1 liest diese Datei und
 * traegt die Werte in app/build.gradle und in den APK-Namen ein.
 * Die ersten zwei Zahlen bestimmt Housi, die letzten zwei zaehlt Claude.
 */
public final class Version {
    public static final String VERSION = "0.1.6.0";
    public static final int BUILD = 16;
    public static final String DATUM = "2026-12-01";
    public static final String PHASE = "Pre-Alpha";

    private Version() { }
}
