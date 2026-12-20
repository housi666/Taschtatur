// Taschtatur v0.2.4.0 · Build 30 · 2026-12-20
package ch.housi.taschtatur;

import android.app.Activity;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInstaller;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Update-Funktion nach Regelwerk P29 (wie Lyricster):
 *  - Quelle: neuestes GitHub-Release von housi666/Taschtatur
 *  - Version und Build aus dem Dateinamen Taschtatur_vX.Y.Z.R_BuildN.apk
 *  - Pruefen nur auf Knopfdruck (oder automatisch beim Oeffnen der App, Standard aus)
 *  - Nie automatisch herunterladen oder installieren
 *  - Download mit Fortschritt und Abbruch, danach SHA-256-Pruefung gegen die von GitHub gemeldete Summe;
 *    installieren erst nach gepruefter Summe (Android fragt dann selbst noch einmal nach)
 * Installieren direkt in der App (Entscheid Housi 20.12.2026): der Umweg ueber den Browser (v0.2.2.0–v0.2.3.0)
 * brachte nur mehr Klicks, die Pruefung von Play Protect kommt so oder so.
 * Gleicher Paketname und gleicher Signaturschluessel: die Einstellungen bleiben erhalten.
 */
public final class Updater {

    public static final String REPO = "housi666/Taschtatur";
    public static final String AKTION_STATUS = "ch.housi.taschtatur.UPDATE_STATUS";

    public enum Phase { RUHE, PRUEFT, AKTUELL, VERFUEGBAR, LAEDT, PRUEFSUMME, BEREIT, INSTALLIERT, FEHLER }

    public interface Zuhoerer { void geaendert(Updater u); }

    private static Updater instanz;

    public static Updater get(Context c) {
        if (instanz == null) instanz = new Updater(c.getApplicationContext());
        return instanz;
    }

    private final Context ctx;
    private final Handler main = new Handler(Looper.getMainLooper());
    private Zuhoerer zuhoerer;

    public Phase phase = Phase.RUHE;
    public String meldung = "";
    public String version = "";   // z. B. "0.1.7.0 · Build 17"
    public long groesse, geladen;
    private String url, name, sha256;
    private File datei;
    private volatile boolean abbrechen;

    private Updater(Context c) { ctx = c; }

    public void setZuhoerer(Zuhoerer z) { zuhoerer = z; }

    private void setze(Phase p, String m) {
        main.post(() -> {
            phase = p;
            meldung = m;
            if (zuhoerer != null) zuhoerer.geaendert(this);
        });
    }

    private void fortschritt(long g) {
        main.post(() -> {
            geladen = g;
            if (zuhoerer != null) zuhoerer.geaendert(this);
        });
    }

    public boolean beschaeftigt() {
        return phase == Phase.PRUEFT || phase == Phase.LAEDT || phase == Phase.PRUEFSUMME;
    }

    // ------------------------------------------------------------------ Pruefen

    public void pruefen() {
        if (beschaeftigt()) return;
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
                String dg = treffer.optString("digest", "");
                url = treffer.getString("browser_download_url");
                name = treffer.getString("name");
                groesse = treffer.optLong("size", 0);
                sha256 = dg.startsWith("sha256:") ? dg.substring(7).toLowerCase() : "";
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

    // ------------------------------------------------------------------ Laden und pruefen

    public void laden() {
        if (phase != Phase.VERFUEGBAR) return;
        if (sha256.isEmpty()) {
            setze(Phase.FEHLER, "GitHub meldet keine Prüfsumme für die APK, Download abgebrochen");
            return;
        }
        abbrechen = false;
        geladen = 0;
        phase = Phase.LAEDT;
        setze(Phase.LAEDT, "Lade v" + version + " …");
        new Thread(() -> {
            File ordner = new File(ctx.getCacheDir(), "update");
            ordner.mkdirs();
            for (File alt : ordner.listFiles()) alt.delete();
            File teil = new File(ordner, name + ".part");
            try {
                HttpURLConnection con = (HttpURLConnection) new URL(url).openConnection();
                con.setRequestProperty("User-Agent", "Taschtatur/" + Version.VERSION);
                con.setConnectTimeout(10000);
                con.setReadTimeout(20000);
                if (con.getResponseCode() != 200) { setze(Phase.FEHLER, "Download fehlgeschlagen (" + con.getResponseCode() + ")"); return; }
                if (groesse <= 0) groesse = con.getContentLengthLong();
                MessageDigest md = MessageDigest.getInstance("SHA-256");
                try (InputStream in = con.getInputStream(); OutputStream out = new FileOutputStream(teil)) {
                    byte[] buf = new byte[16384];
                    long g = 0, zuletzt = 0;
                    int n;
                    while ((n = in.read(buf)) > 0) {
                        if (abbrechen) {
                            teil.delete();
                            setze(Phase.VERFUEGBAR, "Download abgebrochen. Neue Version verfügbar: v" + version);
                            return;
                        }
                        out.write(buf, 0, n);
                        md.update(buf, 0, n);
                        g += n;
                        if (g - zuletzt > 32768) { zuletzt = g; fortschritt(g); }
                    }
                    fortschritt(g);
                }
                setze(Phase.PRUEFSUMME, "Prüfe die Prüfsumme (SHA-256) …");
                String ist = hex(md.digest());
                if (!ist.equalsIgnoreCase(sha256)) {
                    teil.delete();
                    setze(Phase.FEHLER, "Prüfsumme stimmt nicht – Datei verworfen, nichts installiert");
                    return;
                }
                File fertig = new File(ordner, name);
                if (!teil.renameTo(fertig)) { setze(Phase.FEHLER, "Datei konnte nicht gespeichert werden"); return; }
                datei = fertig;
                setze(Phase.BEREIT, "v" + version + " geladen und geprüft. Bereit zum Installieren.");
            } catch (Exception e) {
                teil.delete();
                setze(Phase.FEHLER, "Download fehlgeschlagen: " + e.getClass().getSimpleName());
            }
        }).start();
    }

    public void abbrechen() { abbrechen = true; }

    private static String hex(byte[] b) {
        StringBuilder sb = new StringBuilder();
        for (byte x : b) sb.append(String.format("%02x", x));
        return sb.toString();
    }

    // ------------------------------------------------------------------ Installieren

    /** Darf Taschtatur Apps installieren? (Android: «Unbekannte Apps installieren») */
    public boolean darfInstallieren() {
        return Build.VERSION.SDK_INT < 26 || ctx.getPackageManager().canRequestPackageInstalls();
    }

    public void erlaubnisOeffnen(Activity a) {
        a.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:" + ctx.getPackageName())));
    }

    /** Installiert die gepruefte APK ueber den PackageInstaller (Android fragt zur Bestaetigung). */
    public void installieren(Activity a) {
        if (phase != Phase.BEREIT || datei == null || !datei.exists()) return;
        try {
            PackageInstaller pi = ctx.getPackageManager().getPackageInstaller();
            PackageInstaller.SessionParams p = new PackageInstaller.SessionParams(
                    PackageInstaller.SessionParams.MODE_FULL_INSTALL);
            p.setAppPackageName(ctx.getPackageName());
            int id = pi.createSession(p);
            try (PackageInstaller.Session s = pi.openSession(id)) {
                try (InputStream in = new FileInputStream(datei);
                     OutputStream out = s.openWrite("taschtatur.apk", 0, datei.length())) {
                    byte[] buf = new byte[65536];
                    int n;
                    while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                    s.fsync(out);
                }
                Intent rueck = new Intent(a, SettingsActivity.class).setAction(AKTION_STATUS);
                int flags = PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 31 ? PendingIntent.FLAG_MUTABLE : 0);
                PendingIntent pend = PendingIntent.getActivity(a, 7, rueck, flags);
                s.commit(pend.getIntentSender());
            }
            setze(Phase.BEREIT, "Installation gestartet – bitte bei Android bestätigen.");
        } catch (Exception e) {
            setze(Phase.FEHLER, "Installation fehlgeschlagen: " + e.getClass().getSimpleName());
        }
    }

    /** Rueckmeldung des PackageInstallers (kommt als Intent an die Einstellungs-App). */
    public void statusAuswerten(Activity a, Intent i) {
        int st = i.getIntExtra(PackageInstaller.EXTRA_STATUS, -999);
        if (st == PackageInstaller.STATUS_PENDING_USER_ACTION) {
            Intent bestaetigen = i.getParcelableExtra(Intent.EXTRA_INTENT);
            if (bestaetigen != null) a.startActivity(bestaetigen);
        } else if (st == PackageInstaller.STATUS_SUCCESS) {
            setze(Phase.INSTALLIERT, "Update installiert.");
        } else if (st != -999) {
            String m = i.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE);
            setze(Phase.FEHLER, "Installation abgebrochen" + (m != null ? ": " + m : ""));
        }
    }
}
