// Taschtatur v0.2.2.0 · Build 28 · 2026-12-20
package ch.housi.taschtatur;

/**
 * Inhalt des Rechtstexte-Fensters (Regelwerk P19; Quellenhinweis Hypik nach P59, Abschnitt «Schriften»;
 * Hinweis auf KI nach P12). Eintraege {Symbol, Titel, Text} wie im Tipps-Fenster.
 */
public final class Rechtstexte {

    private Rechtstexte() { }

    public static final String[] KATEGORIEN = {"Datenschutz", "Nutzung", "Schriften"};

    public static final String[][][] EINTRAEGE = {
            { // Datenschutz
                    {"✕", "Was du tippst",
                            "Taschtatur speichert und sendet nichts von dem, was du tippst. Es gibt keine Analyse, "
                                    + "keine Werbung und kein Konto."},
                    {"▣", "Was auf dem Handy bleibt",
                            "Deine Einstellungen (Design, Ton, Vibration, Höhe), deine Emoji-Favoriten und die zuletzt "
                                    + "benutzten Emojis werden nur auf deinem Handy gespeichert. Beim Deinstallieren werden sie gelöscht."},
                    {"↻", "Internet nur für Updates",
                            "Bei der Update-Prüfung fragt Taschtatur GitHub nach der neuesten Version "
                                    + "(api.github.com, Download von github.com). Dabei sieht GitHub wie bei jeder Internetverbindung "
                                    + "deine IP-Adresse und die Version von Taschtatur. Es gilt der Datenschutz von GitHub. "
                                    + "Geprüft wird nur auf Knopfdruck oder, wenn eingeschaltet, beim Öffnen der App."},
                    {"⚙", "Berechtigungen",
                            "Nur Vibration (Tastenvibration) und Internet (nur Update-Prüfung). Taschtatur installiert nichts selbst: "
                                    + "Updates lädt der Browser, Android installiert sie."},
                    {"@", "Kontakt",
                            "Fragen zum Datenschutz: Housi auf Instagram oder TikTok, @housi_666."},
            },
            { // Nutzung
                    {"✦", "Kostenlos",
                            "Taschtatur ist kostenlos, ohne Werbung und ohne Konto."},
                    {"!", "Ohne Gewähr",
                            "Taschtatur ist in Entwicklung (Phase siehe Abzeichen in der App). Fehler sind möglich. "
                                    + "Die Nutzung erfolgt auf eigene Verantwortung."},
                    {"◎", "Mit KI erstellt",
                            "Taschtatur ist von Housi und wurde mit Claude (KI von Anthropic) programmiert."},
                    {"</>", "Quellcode",
                            "Der Quellcode ist öffentlich einsehbar: github.com/housi666/Taschtatur."},
            },
            { // Schriften
                    {"Aa", "Logo-Schrift",
                            "Logo-Schrift: Hypik von Matt Cole Wilson, https://mattcolewilson.com/resources"},
                    {"Aa", "Text",
                            "Inter (rsms.me/inter), SIL Open Font License 1.1."},
                    {"😊", "Emojis",
                            "Die Emojis werden mit der Emoji-Schrift deines Handys dargestellt."},
            },
    };
}
