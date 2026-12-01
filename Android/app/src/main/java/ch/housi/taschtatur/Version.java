// Taschtatur v0.1.6.3 · Build 19 · 2026-12-02
package ch.housi.taschtatur;

/**
 * Einzige Quelle fuer Version und Build. bauen.ps1 liest diese Datei und
 * traegt die Werte in app/build.gradle und in den APK-Namen ein.
 * Die ersten zwei Zahlen bestimmt Housi, die letzten zwei zaehlt Claude.
 */
public final class Version {
    public static final String VERSION = "0.1.6.3";
    public static final int BUILD = 19;
    public static final String DATUM = "2026-12-02";
    public static final String PHASE = "Pre-Alpha";

    private Version() { }
}
