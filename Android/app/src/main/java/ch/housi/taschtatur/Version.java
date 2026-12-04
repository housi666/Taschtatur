// Taschtatur v0.2.1.0 · Build 26 · 2026-12-05
package ch.housi.taschtatur;

/**
 * Einzige Quelle fuer Version und Build. bauen.ps1 liest diese Datei und
 * traegt die Werte in app/build.gradle und in den APK-Namen ein.
 * Die ersten zwei Zahlen bestimmt Housi, die letzten zwei zaehlt Claude.
 */
public final class Version {
    public static final String VERSION = "0.2.1.0";
    public static final int BUILD = 26;
    public static final String DATUM = "2026-12-05";
    public static final String PHASE = "Alpha";

    private Version() { }
}
