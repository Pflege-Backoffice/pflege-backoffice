/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1;

import de.thi.pflegebackoffice.shared.nachricht.Ereignis;

import java.util.Map;

/**
 * Werte aus BPMN-Variablen, REST-Anfragen und Nachrichten kommen untypisiert an, oft als leerer Text
 * statt null. Diese Helfer behandeln beides einheitlich als "nicht gesetzt".
 */
public final class Texte {

    private Texte() {
    }

    public static boolean leer(String s) {
        return s == null || s.isBlank();
    }

    public static String oderLeer(String s) {
        return s == null ? "" : s;
    }

    /** Feld aus einer Nachricht als Text, null wenn es fehlt oder leer ist. */
    public static String text(Map<?, ?> nachricht, String feld) {
        return alsText(nachricht == null ? null : nachricht.get(feld));
    }

    /** Wie {@link #text(Map, String)}, fuer die Nutzdaten eines Ereignisses. */
    public static String text(Ereignis<?> ereignis, String feld) {
        return alsText(ereignis.nutzdatenFeld(feld));
    }

    private static String alsText(Object wert) {
        return wert == null || wert.toString().isBlank() ? null : wert.toString();
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
