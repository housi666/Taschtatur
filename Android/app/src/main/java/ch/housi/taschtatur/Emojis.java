// Taschtatur v0.2.0.1 · Build 24 · 2026-12-04
package ch.housi.taschtatur;

import android.content.Context;

import java.util.ArrayList;
import java.util.List;

/**
 * Eigene Emoji-Liste (Entscheid F9: keine Bibliothek). Dargestellt mit der Emoji-Schrift des Handys.
 * Je Kategorie: Symbol fuer die Leiste und die Emojis, durch Leerzeichen getrennt.
 */
public final class Emojis {

    private Emojis() { }

    public static final String[] SYMBOLE = {"⭐", "🕘", "😀", "👋", "👩", "❤️", "🐶", "🍔", "🚗", "⚽", "💡", "✅", "🏁"};
    public static final String[] NAMEN = {"Favoriten", "Zuletzt", "Smileys", "Gesten", "Frauen", "Herzen", "Tiere", "Essen",
            "Reisen", "Aktivität", "Objekte", "Symbole", "Flaggen"};

    // Hautfarben: hell und mittelhell (Fitzpatrick 1–2 und 3), Wunsch Housi 03.12.2026
    private static final String HELL = "🏻", MITTELHELL = "🏼";
    private static final String ZWJ = "‍", FRAU = "♀️";

    /** Haende und Koerper mit Hautfarbe: jeweils ohne, hell, mittelhell nebeneinander. */
    private static final String HAENDE = "👋 🤚 🖐️ ✋ 🖖 👌 🤌 🤏 ✌️ 🤞 🤟 🤘 🤙 👈 👉 👆 🖕 👇 ☝️ 👍 👎 ✊ 👊 🤛 🤜 👏 🙌 "
            + "👐 🤲 🙏 ✍️ 💅 🤳 💪 🦵 🦶 👂 👃";
    private static final String OHNE_HAUT = "🤝 🦾 🧠 👀 👁️ 👅 👄 💋";
    private static final String MENSCHEN = "👶 🧒 👦 👧 🧑 👨 👩 🧓 👴 👵 🤴 👸 🧑‍💻 🧑‍🎤 🧑‍🍳 🧑‍🔧 🧑‍🚒 👮 🕵️ 💂 👷 "
            + "🦸 🦹 🧙 🧚 🧛 🧜 🧝 💃 🕺 🧘 🏃 🚶";
    private static final String MENSCHEN_OHNE_HAUT = "🧞 🧟 👯";

    /** Weibliche Varianten: Person + ♀ (mit Hautfarbe), Berufe mit 👩, weitere Frauen. */
    private static final String FRAU_PERSON = "🙋 🙅 🙆 🤷 🤦 💁 🙇 🙎 🙍 💆 💇 👮 💂 👷 🕵️ 🦸 🦹 🧙 🧚 🧛 🧜 🧝 "
            + "🏃 🚶 🧘 🏊 🚴 🚵 🏄 🤸 🏋️ 🧗 🤽 🚣 🏌️ ⛹️ 🤾 🤹 👱 🤵 👰";
    private static final String FRAU_BERUF = "💻 🎤 🍳 🔧 🚒 ⚕️ 🏫 🎓 🌾 🔬 🎨 ✈️ 🚀 ⚖️ 🏭 💼 🍼 🦰 🦱 🦳 🦲";
    private static final String FRAU_EINZELN = "👩 👧 👵 👸 🤰 🤱 💃 🧕";
    private static final String FRAU_OHNE_HAUT = "🧞‍♀️ 🧟‍♀️ 👯‍♀️ 👭 👩‍❤️‍👨 👩‍❤️‍👩 👩‍❤️‍💋‍👨 👩‍❤️‍💋‍👩 👩‍👧 👩‍👦 👩‍👧‍👦 👩‍👩‍👧";

    private static String ohneVs(String s) { return s.replace("️", ""); }

    /** Emoji ohne Hautfarbe, dann hell und mittelhell (bei ZWJ-Folgen kommt die Farbe vor den Rest). */
    private static void mitHaut(List<String> l, String basis, String rest) {
        l.add(basis + rest);
        String b = ohneVs(basis);
        l.add(b + HELL + rest);
        l.add(b + MITTELHELL + rest);
    }

    private static String[] gesten() {
        List<String> l = new ArrayList<>();
        for (String h : HAENDE.split(" ")) mitHaut(l, h, "");
        for (String h : OHNE_HAUT.split(" ")) l.add(h);
        for (String m : MENSCHEN.split(" ")) {
            int z = m.indexOf(ZWJ);
            if (z > 0) mitHaut(l, m.substring(0, z), m.substring(z)); else mitHaut(l, m, "");
        }
        for (String m : MENSCHEN_OHNE_HAUT.split(" ")) l.add(m);
        return l.toArray(new String[0]);
    }

    private static String[] frauen() {
        List<String> l = new ArrayList<>();
        for (String f : FRAU_EINZELN.split(" ")) mitHaut(l, f, "");
        for (String p : FRAU_PERSON.split(" ")) mitHaut(l, p, ZWJ + FRAU);
        for (String b : FRAU_BERUF.split(" ")) mitHaut(l, "👩", ZWJ + b);
        for (String f : FRAU_OHNE_HAUT.split(" ")) l.add(f);
        return l.toArray(new String[0]);
    }

    private static final String[] LISTEN = {
            "", // Favoriten: aus den Einstellungen (zuerst, Wunsch Housi 04.12.2026)
            "", // Zuletzt: aus den Einstellungen
            // Smileys
            "😀 😃 😄 😁 😆 😅 🤣 😂 🙂 🙃 😉 😊 😇 🥰 😍 🤩 😘 😗 😚 😙 😋 😛 😜 🤪 😝 🤑 🤗 🤭 🤫 🤔 "
                    + "🤐 🤨 😐 😑 😶 😏 😒 🙄 😬 🤥 😌 😔 😪 🤤 😴 😷 🤒 🤕 🤢 🤮 🤧 🥵 🥶 🥴 😵 🤯 🤠 🥳 😎 🤓 "
                    + "🧐 😕 😟 🙁 😮 😯 😲 😳 🥺 😦 😧 😨 😰 😥 😢 😭 😱 😖 😣 😞 😓 😩 😫 🥱 😤 😡 😠 🤬 😈 👿 "
                    + "💀 ☠️ 💩 🤡 👹 👺 👻 👽 👾 🤖 😺 😸 😹 😻 😼 😽 🙀 😿 😾 🙈 🙉 🙊",
            "@GESTEN", // Gesten und Menschen, mit Hautfarben (berechnet)
            "@FRAUEN", // Frauen, mit Hautfarben (berechnet)
            // Herzen und Gefuehle
            "❤️ 🧡 💛 💚 💙 💜 🖤 🤍 🤎 💔 ❣️ 💕 💞 💓 💗 💖 💘 💝 💟 ❤️‍🔥 ❤️‍🩹 💌 💋 💯 💢 💥 💫 💦 💨 🕳️ "
                    + "💬 🗨️ 💭 💤 🔥 ✨ 🌟 ⭐ 🎉 🎊",
            // Tiere und Natur
            "🐶 🐱 🐭 🐹 🐰 🦊 🐻 🐼 🐨 🐯 🦁 🐮 🐷 🐸 🐵 🐔 🐧 🐦 🐤 🦆 🦅 🦉 🦇 🐺 🐗 🐴 🦄 🐝 🐛 🦋 "
                    + "🐌 🐞 🐜 🕷️ 🦂 🐢 🐍 🦎 🐙 🦑 🦐 🦀 🐡 🐠 🐟 🐬 🐳 🐋 🦈 🐊 🐅 🐆 🦓 🦍 🐘 🦛 🦏 🐪 🦒 🦘 "
                    + "🐄 🐎 🐖 🐏 🐑 🐐 🦌 🐕 🐈 🐓 🦃 🦚 🦜 🦢 🐇 🦝 🦔 🌵 🎄 🌲 🌳 🌴 🌱 🌿 ☘️ 🍀 🍁 🍂 🍃 🌷 "
                    + "🌹 🥀 🌺 🌸 🌼 🌻 🌞 🌝 🌚 🌙 ⭐ 🌈 ☀️ ⛅ ☁️ 🌧️ ⛈️ 🌩️ ❄️ ☃️ ⛄ 🌊 💧 🌍",
            // Essen und Trinken
            "🍏 🍎 🍐 🍊 🍋 🍌 🍉 🍇 🍓 🫐 🍈 🍒 🍑 🥭 🍍 🥥 🥝 🍅 🍆 🥑 🥦 🥬 🥒 🌶️ 🌽 🥕 🧄 🧅 🥔 🍠 "
                    + "🥐 🥯 🍞 🥖 🥨 🧀 🥚 🍳 🧈 🥞 🧇 🥓 🥩 🍗 🍖 🌭 🍔 🍟 🍕 🥪 🌮 🌯 🥗 🍝 🍜 🍲 🍛 🍣 🍱 🥟 "
                    + "🍤 🍙 🍚 🍘 🍥 🍢 🍡 🍧 🍨 🍦 🥧 🧁 🍰 🎂 🍮 🍭 🍬 🍫 🍿 🍩 🍪 🥛 ☕ 🍵 🧃 🥤 🍺 🍻 🥂 🍷 "
                    + "🥃 🍸 🍹 🍾 🧊 🥄 🍴 🍽️",
            // Reisen und Orte
            "🚗 🚕 🚙 🚌 🚎 🏎️ 🚓 🚑 🚒 🚐 🛻 🚚 🚛 🚜 🛵 🏍️ 🚲 🛴 🚨 🚔 🚍 🚘 🚖 🚡 🚠 🚟 🚃 🚋 🚞 🚝 "
                    + "🚄 🚅 🚈 🚂 🚆 🚇 🚊 🚉 ✈️ 🛫 🛬 🛩️ 💺 🚁 🚀 🛸 ⛵ 🚤 🛥️ 🛳️ ⛴️ 🚢 ⚓ ⛽ 🚧 🚦 🚥 🗺️ 🗿 🗽 "
                    + "🏰 🏯 🏟️ 🎡 🎢 🎠 ⛲ ⛱️ 🏖️ 🏝️ 🏜️ 🌋 ⛰️ 🏔️ 🗻 🏕️ ⛺ 🏠 🏡 🏘️ 🏢 🏬 🏣 🏥 🏦 🏨 🏪 🏫 ⛪ 🕌",
            // Aktivitaeten
            "⚽ 🏀 🏈 ⚾ 🥎 🎾 🏐 🏉 🥏 🎱 🏓 🏸 🏒 🏑 🥍 🏏 ⛳ 🏹 🎣 🥊 🥋 🎽 🛹 🛼 ⛸️ 🥌 🎿 ⛷️ 🏂 🏋️ "
                    + "🤸 ⛹️ 🤺 🤾 🏌️ 🏇 🧗 🚴 🚵 🏊 🤽 🚣 🏄 🏆 🥇 🥈 🥉 🏅 🎖️ 🎗️ 🎫 🎟️ 🎪 🎭 🎨 🎬 🎤 🎧 🎼 🎹 "
                    + "🥁 🎷 🎺 🎸 🪕 🎻 🎲 ♟️ 🎯 🎳 🎮 🕹️ 🎰 🧩",
            // Objekte
            "💡 🔦 🕯️ 📱 💻 ⌨️ 🖥️ 🖨️ 🖱️ 💽 💾 💿 📀 📷 📸 📹 🎥 📞 ☎️ 📺 📻 🎙️ ⏰ ⏱️ ⌛ ⏳ 📡 🔋 🔌 💸 "
                    + "💵 💶 💷 💰 💳 💎 ⚖️ 🔧 🔨 ⚒️ 🛠️ ⛏️ 🔩 ⚙️ 🧲 🔫 💣 🔪 🗡️ ⚔️ 🛡️ 🔮 📿 💈 🔭 🔬 💊 💉 🩹 🌡️ "
                    + "🧹 🧺 🧻 🚽 🚿 🛁 🔑 🗝️ 🚪 🛋️ 🛏️ 🧸 🎁 🎈 🎀 🪄 ✉️ 📩 📦 🏷️ 📜 📄 📅 📆 📇 📈 📉 📊 📋 📌 "
                    + "📍 📎 📏 📐 ✂️ 🗑️ 🔒 🔓 🔏 🔐 📒 📕 📗 📘 📙 📚 📖 🔖 🔗 ✏️ 🖊️ 🖋️ 🖌️ 🖍️ 📝 🔍 🔎",
            // Symbole
            "✅ ☑️ ✔️ ❌ ❎ ➕ ➖ ➗ ✖️ ♾️ ‼️ ⁉️ ❓ ❔ ❕ ❗ 〰️ ⚠️ 🚸 ⛔ 🚫 🚳 🚭 🚯 🚱 🚷 📵 🔞 ☢️ ☣️ "
                    + "⬆️ ↗️ ➡️ ↘️ ⬇️ ↙️ ⬅️ ↖️ ↕️ ↔️ ↩️ ↪️ ⤴️ ⤵️ 🔃 🔄 🔙 🔚 🔛 🔜 🔝 🆗 🆕 🆓 🆒 🆙 🆘 ℹ️ Ⓜ️ 🅿️ "
                    + "🔴 🟠 🟡 🟢 🔵 🟣 🟤 ⚫ ⚪ 🟥 🟧 🟨 🟩 🟦 🟪 🟫 ⬛ ⬜ 🔶 🔷 🔸 🔹 🔺 🔻 💠 🔘 🔳 🔲 ♻️ ⚜️ "
                    + "🔱 📛 🔰 ⭕ ©️ ®️ ™️ #️⃣ *️⃣ 0️⃣ 1️⃣ 2️⃣ 3️⃣ 4️⃣ 5️⃣ 6️⃣ 7️⃣ 8️⃣ 9️⃣ 🔟 🎵 🎶 💲 💱 ♈ ♉ ♊ ♋ ♌ ♍ "
                    + "♎ ♏ ♐ ♑ ♒ ♓ ⛎ 🔀 🔁 🔂 ▶️ ⏸️ ⏹️ ⏺️ ⏭️ ⏮️ ⏩ ⏪ 🔅 🔆 📶 📳 📴 🔇 🔈 🔉 🔊 🔔 🔕 📣",
            // Flaggen (Schweiz zuerst)
            "🇨🇭 🇱🇮 🇩🇪 🇦🇹 🇮🇹 🇫🇷 🇪🇺 🇬🇧 🇮🇪 🇪🇸 🇵🇹 🇳🇱 🇧🇪 🇱🇺 🇩🇰 🇸🇪 🇳🇴 🇫🇮 🇮🇸 🇵🇱 🇨🇿 🇸🇰 🇭🇺 🇸🇮 🇭🇷 🇧🇦 🇷🇸 🇽🇰 🇦🇱 🇲🇰 "
                    + "🇬🇷 🇹🇷 🇺🇦 🇷🇴 🇧🇬 🇺🇸 🇨🇦 🇲🇽 🇧🇷 🇦🇷 🇨🇱 🇨🇴 🇯🇵 🇰🇷 🇨🇳 🇮🇳 🇹🇭 🇻🇳 🇦🇺 🇳🇿 🇿🇦 🇪🇬 🇲🇦 🇳🇬 🇮🇱 🇸🇦 🇦🇪 🏳️ 🏴 "
                    + "🏁 🚩 🏳️‍🌈 🏴‍☠️",
    };

    public static final int FAVORITEN = 0, ZULETZT = 1, SMILEYS = 2;
    private static final String K_FAVORITEN = "emoji_favoriten";
    private static final int MAX_ZULETZT = 32;
    private static final String K_ZULETZT = "emoji_zuletzt";

    public static String[] liste(Context c, int kategorie) {
        if (kategorie == ZULETZT) return zuletzt(c);
        if (kategorie == FAVORITEN) return favoriten(c);
        if ("@GESTEN".equals(LISTEN[kategorie])) return gesten();
        if ("@FRAUEN".equals(LISTEN[kategorie])) return frauen();
        return LISTEN[kategorie].split(" ");
    }

    public static String[] zuletzt(Context c) {
        String s = Prefs.get(c).getString(K_ZULETZT, "");
        return s.isEmpty() ? new String[0] : s.split(" ");
    }

    /** Emoji als zuletzt benutzt merken (vorne, ohne Doppelte, hoechstens 32). */
    public static void merke(Context c, String emoji) {
        List<String> l = new ArrayList<>();
        l.add(emoji);
        for (String e : zuletzt(c)) {
            if (!e.equals(emoji) && l.size() < MAX_ZULETZT) l.add(e);
        }
        Prefs.get(c).edit().putString(K_ZULETZT, String.join(" ", l)).apply();
    }

    public static String[] favoriten(Context c) {
        String s = Prefs.get(c).getString(K_FAVORITEN, "");
        return s.isEmpty() ? new String[0] : s.split(" ");
    }

    /** Favorit hinzufuegen (vorne) bzw. entfernen. Gibt true zurueck, wenn das Emoji jetzt Favorit ist. */
    public static boolean umschalteFavorit(Context c, String emoji) {
        List<String> l = new ArrayList<>();
        boolean war = false;
        for (String e : favoriten(c)) {
            if (e.equals(emoji)) war = true; else l.add(e);
        }
        if (!war) l.add(0, emoji);
        Prefs.get(c).edit().putString(K_FAVORITEN, String.join(" ", l)).apply();
        return !war;
    }
}
