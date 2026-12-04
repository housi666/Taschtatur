// Taschtatur v0.2.0.2 · Build 25 · 2026-12-04
package ch.housi.taschtatur;

/**
 * Einzige Quelle fuer Version und Build. bauen.ps1 liest diese Datei und
 * traegt die Werte in app/build.gradle und in den APK-Namen ein.
 * Die ersten zwei Zahlen bestimmt Housi, die letzten zwei zaehlt Claude.
 */
public final class Version {
    public static final String VERSION = "0.2.0.2";
    public static final int BUILD = 25;
    public static final String DATUM = "2026-12-04";
    public static final String PHASE = "Alpha";

    private Version() { }
}
