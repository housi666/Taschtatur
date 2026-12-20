// Taschtatur v0.2.4.0 · Build 30 · 2026-12-20
package ch.housi.taschtatur;

/** Inhalt des Tipps-Fensters (P19: Kategorien, zuerst Allgemein). */
public final class Tipps {

    private Tipps() { }

    public static final String[] KATEGORIEN = {"Allgemein", "Tippen", "Design", "Ton & Vibration", "Einrichten"};

    /** Je Kategorie: Eintraege {Symbol, Titel, Text}. */
    public static final String[][][] EINTRAEGE = {
            { // Allgemein
                    {"✕", "Was du tippst, bleibt hier", "Taschtatur sendet nichts von dem, was du tippst. Internet braucht sie nur, um auf Knopfdruck bei GitHub nach Updates zu suchen."},
                    {"✦", "Ohne Werbung, ohne Konto", "Keine Anzeigen, keine Anmeldung, keine Daten an Dritte."},
                    {"↻", "Updates", "Einstellungen → Update → «Nach Updates suchen». Quelle ist das neueste Release auf github.com/housi666/Taschtatur. Nie automatisch laden oder installieren; vor dem Installieren wird die Prüfsumme (SHA-256) kontrolliert. «Automatisch prüfen» sucht beim Öffnen der App. Deine Einstellungen bleiben."},
                    {"⚠", "Play Protect", "Android fragt einmal, ob Taschtatur Apps installieren darf («Installieren erlauben»). Google Play Protect kennt Taschtatur nicht und warnt beim Update, manchmal sogar «Schädliche App blockiert». Unter «Weitere Details» lässt sich trotzdem installieren."},
                    {"◎", "Mit KI erstellt", "Taschtatur ist von Housi, programmiert mit Claude (KI)."},
                    {"§", "Rechtstexte", "Datenschutz, Nutzung und Schriften (Hypik, Inter) stehen unter Hilfe → Rechtstexte."},
            },
            { // Tippen
                    {"@", "Zusatzzeichen", "Taste lange drücken, Finger zur Seite ziehen, loslassen. Beispiele: q → @, e → € é è, n → ñ, ? → ! ¿ ¡."},
                    {"⇧", "Grossbuchstaben", "Umschalttaste einmal: nächster Buchstabe gross. Zweimal schnell: Feststelltaste (Strich unter dem Pfeil)."},
                    {"Aa", "Satzanfang", "Am Satzanfang schaltet Taschtatur selbst auf gross, wenn das Textfeld das wünscht."},
                    {"⌫", "Löschen", "Antippen löscht ein Zeichen. Löschen-Taste halten löscht Wort für Wort, bis du loslässt."},
                    {"f", "Tastenvorschau", "Beim Tippen erscheint die gedrückte Taste gross über dem Finger. Ein/Aus unter Einstellungen → Design."},
                    {"↵", "Enter", "Die Enter-Taste zeigt, was das Feld macht: Senden, Suchen, Weiter, Fertig oder neue Zeile."},
                    {"123", "Zahlen und Symbole", "«123?» öffnet die Symbolseite 1/3, die Seitentaste blättert zu 2/3 und 3/3 (Reiter Σ ❖ $ Xₙ Ñ Ⓝ). «1234» öffnet den grossen Zahlenblock. «ABC» führt zurück. Zahlen- und Telefonfelder öffnen direkt den Zahlenblock."},
                    {"😊", "Emojis", "Smiley-Taste öffnet die Emojis. Oben die Kategorien, das Raster lässt sich scrollen. Zuletzt benutzte Emojis stehen unter der Uhr."},
                    {"👩", "Frauen und Hautfarben", "Unter 👋 Gesten und 👩 Frauen gibt es jedes Emoji ohne, mit heller und mit mittelheller Hautfarbe nebeneinander."},
                    {"⭐", "Emoji-Favoriten", "Emoji lange drücken: kommt zu den Favoriten (Stern oben in der Leiste). Nochmals lange drücken entfernt es."},
                    {"⌃", "Emojis ganz aufklappen", "Doppelpfeil ganz rechts in der Emoji-Leiste: Die Emoji-Seite wird fast doppelt so hoch. Nochmals antippen klappt sie zu."},
                    {"⚙", "Zahnrad", "Das Zahnrad rechts in der Pfeilreihe öffnet die Einstellungen."},
                    {"→", "Pfeilreihe", "Die Pfeiltasten bewegen die Schreibmarke, gedrückt halten wiederholt. Die ganze Reihe lässt sich unter Einstellungen → Design ein- und ausschalten."},
            },
            { // Design
                    {"◐", "Vorlagen", "Eine Vorlage antippen setzt alle Farben auf einmal. Danach kannst du einzelne Farben weiter anpassen. Die Live-Vorschau zeigt alles sofort, du kannst darauf tippen."},
                    {"+", "Eigene Designs", "Unter Vorlagen ganz rechts «+ Speichern» antippen und einen Namen geben. Das Design erscheint als eigene Vorlage. Gleicher Name überschreibt. Lange drücken löscht es."},
                    {"⇩", "Sichern", "«Sichern» legt alle Einstellungen (Design, eigene Designs, Ton, Vibration, Emoji-Favoriten) als Datei ab, z. B. in Downloads oder Google Drive. «Wiederherstellen» liest sie wieder ein, z. B. auf einem neuen Handy."},
                    {"↕", "Tastaturhöhe", "Unter Design → Tastaturhöhe die Tastatur von 80 bis 130 % grösser oder kleiner stellen. «Tastaturhöhe quer» gilt, wenn das Handy quer liegt (60 bis 130 %), damit mehr vom Text sichtbar bleibt. Die Vorschau zeigt es beim Ziehen."},
                    {"▣", "Akzent, Hintergrund, Tasten", "Akzent = Schrift, Tastenrand und Leuchten. Hintergrund = Fläche hinter den Tasten. Tasten = Farbe der Tastenflächen."},
                    {"≋", "Verläufe", "Akzent und Hintergrund können einfarbig sein oder ein Verlauf aus 2 bis 5 Farben. Unter «Eigener Verlauf» Farben antippen, mit + und − mehr oder weniger Farben."},
                    {"»", "Bewegung", "Langsam, Mittel oder Schnell lässt die Verläufe über die Tastatur fliessen. Wirkt nur bei Verläufen (mehr als eine Farbe) und läuft nur, solange die Tastatur sichtbar ist."},
                    {"#", "Eigene Farbe", "Im Farbfeld ziehen, darunter den Farbton wählen, oder einen Hex-Code eingeben (z. B. #FF2BD6)."},
            },
            { // Ton & Vibration
                    {"♪", "Wie Handy", "Ton kommt nur, wenn unter Töne und Vibration → Systemtöne die Berührungstöne an sind und das Handy nicht auf Lautlos oder Vibrieren steht."},
                    {"≈", "Vibration wie Handy", "Folgt «Vibration bei Berührung» unter Töne und Vibration → Systemvibration. Stärke wie bei Samsung eingestellt."},
                    {"●", "Ein / Aus", "Ein: immer, egal was am Handy eingestellt ist. Aus: nie. Ton und Vibration sind unabhängig."},
            },
            { // Einrichten
                    {"1", "Einschalten", "Einstellungen → Allgemeine Verwaltung → Tastaturliste und Standard → Taschtatur einschalten."},
                    {"2", "Als Standard", "In der App «Als Standard wählen» drücken und Taschtatur antippen."},
                    {"!", "Die Warnung von Android", "Android warnt bei jeder fremden Tastatur, sie könnte Eingaben sammeln. Taschtatur sendet nichts von dem, was du tippst; Internet braucht sie nur für die Update-Prüfung bei GitHub."},
            },
    };
}
