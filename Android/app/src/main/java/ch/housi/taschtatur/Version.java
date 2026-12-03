// Taschtatur v0.1.8.0 · Build 22 · 2026-12-03
package ch.housi.taschtatur;

/**
 * Einzige Quelle fuer Version und Build. bauen.ps1 liest diese Datei und
 * traegt die Werte in app/build.gradle und in den APK-Namen ein.
 * Die ersten zwei Zahlen bestimmt Housi, die letzten zwei zaehlt Claude.
 */
public final class Version {
    public static final String VERSION = "0.1.8.0";
    public static final int BUILD = 22;
    public static final String DATUM = "2026-12-03";
    public static final String PHASE = "Pre-Alpha";

    private Version() { }
}
