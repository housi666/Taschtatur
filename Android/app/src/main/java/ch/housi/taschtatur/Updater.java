// Taschtatur v0.2.2.0 · Build 28 · 2026-12-20
package ch.housi.taschtatur;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Update-Funktion nach Regelwerk P29:
 *  - Quelle: neuestes GitHub-Release von housi666/Taschtatur
 *  - Version und Build aus dem Dateinamen Taschtatur_vX.Y.Z.R_BuildN.apk
 *  - Pruefen nur auf Knopfdruck (oder automatisch beim Oeffnen der App, Standard aus)
 *  - Herunterladen und Installieren macht der Browser bzw. Android selbst (Entscheid Housi 20.12.2026):
 *    Taschtatur braucht so keine Berechtigung «Apps installieren». Eine Tastatur, die selbst Apps
 *    installiert, hat Google Play Protect als schaedlich blockiert.
 * Gleicher Paketname und gleicher Signaturschluessel: die Einstellungen bleiben erhalten.
 */
public final class Updater {

    public static final String REPO = "housi666/Taschtatur";

    public enum Phase { RUHE, PRUEFT, AKTUELL, VERFUEGBAR, FEHLER }

    public interface Zuhoerer { void geaendert(Updater u); }

    private static Updater instanz;

    public static Updater get(Context c) {
        if (instanz == null) instanz = new Updater();
        return instanz;
    }

    private final Handler main = new Handler(Looper.getMainLooper());
    private Zuhoerer zuhoerer;

    public Phase phase = Phase.RUHE;
    public String meldung = "";
    public String version = "";   // z. B. "0.2.2.0 · Build 28"
    private String url;

    private Updater() { }

    public void setZuhoerer(Zuhoerer z) { zuhoerer = z; }

    private void setze(Phase p, String m) {
        main.post(() -> {
            phase = p;
            meldung = m;
            if (zuhoerer != null) zuhoerer.geaendert(this);
        });
    }

    // ------------------------------------------------------------------ Pruefen

    public void pruefen() {
        if (phase == Phase.PRUEFT) return;
        phase = Phase.PRUEFT;
        setze(Phase.PRUEFT, "Suche nach Updates …");
        new Thread(() -> {
            try {
                HttpURLConnection con = (HttpURLConnection) new URL(
                        "https://api.github.com/repos/" + REPO + "/releases/latest").openConnection();
                con.setRequestProperty("Accept", "application/vnd.github+json");
                con.setRequestProperty("User-Agent", "Taschtatur/" + Version.VERSION);
                con.setConnectTimeout(10000);
                con.setReadTimeout(15000);
                int code = con.getResponseCode();
                if (code == 404) { setze(Phase.FEHLER, "Noch kein Release auf GitHub"); return; }
                if (code != 200) { setze(Phase.FEHLER, "GitHub antwortet mit Fehler " + code); return; }
                JSONObject rel = new JSONObject(lies(con.getInputStream()));
                JSONArray assets = rel.optJSONArray("assets");
                Pattern muster = Pattern.compile("^Taschtatur_v([\\d.]+)_Build(\\d+)\\.apk$", Pattern.CASE_INSENSITIVE);
                JSONObject treffer = null;
                Matcher m = null;
                for (int i = 0; assets != null && i < assets.length(); i++) {
                    JSONObject a = assets.getJSONObject(i);
                    Matcher mm = muster.matcher(a.optString("name"));
                    if (mm.matches()) { treffer = a; m = mm; break; }
                }
                if (treffer == null) { setze(Phase.FEHLER, "Das neueste Release enthält keine Taschtatur-APK"); return; }
                String v = m.group(1);
                int b = Integer.parseInt(m.group(2));
                int c = vergleiche(v, Version.VERSION);
                if (c < 0 || (c == 0 && b <= Version.BUILD)) {
                    setze(Phase.AKTUELL, "Du hast die neueste Version (v" + Version.VERSION + " · Build " + Version.BUILD + ")");
                    return;
                }
                url = treffer.getString("browser_download_url");
                version = v + " · Build " + b;
                setze(Phase.VERFUEGBAR, "Neue Version verfügbar: v" + version);
            } catch (java.net.UnknownHostException | java.net.SocketTimeoutException e) {
                setze(Phase.FEHLER, "Keine Verbindung zu GitHub");
            } catch (Exception e) {
                setze(Phase.FEHLER, "Update-Prüfung fehlgeschlagen: " + e.getClass().getSimpleName());
            }
        }).start();
    }

    /** "0.1.6.0" mit "0.1.10.0" vergleichen, Zahl fuer Zahl. */
    static int vergleiche(String a, String b) {
        String[] x = a.split("\\."), y = b.split("\\.");
        for (int i = 0; i < Math.max(x.length, y.length); i++) {
            int p = i < x.length ? Integer.parseInt(x[i]) : 0, q = i < y.length ? Integer.parseInt(y[i]) : 0;
            if (p != q) return p < q ? -1 : 1;
        }
        return 0;
    }

    private static String lies(InputStream in) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        in.close();
        return out.toString("UTF-8");
    }

    // ------------------------------------------------------------------ Herunterladen

    /** Oeffnet den APK-Link von GitHub im Browser. Der Browser laedt, Android installiert. */
    public void imBrowserLaden(Activity a) {
        if (phase != Phase.VERFUEGBAR || url == null) return;
        try {
            a.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
            setze(Phase.VERFUEGBAR, "Download im Browser gestartet: v" + version
                    + ". Danach die Datei antippen und installieren.");
        } catch (Exception e) {
            setze(Phase.FEHLER, "Kein Browser gefunden");
        }
    }
}
