/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @irinalozovskaya
 * Hauptautor: KI-generiert (Claude, Anthropic)
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.portal.dto;

import java.time.Instant;

/**
 * Wie ein Vorgang ausgegangen ist, in der Sprache des Kunden.
 * ergebnisart (ERSTATTUNG, TEILERSTATTUNG, ABLEHNUNG, SONSTIGES) und die Betraege sind null, wenn kein Ergebnis
 * der Gegenstelle vorliegt (z. B. bei Abbruch).
 */
public record PortalErgebnis(
        String endzustand,
        String ergebnisart,
        Long betragErstattetCent,
        Long erwarteterBetragCent,
        String text,
        String abweichungsText,
        Instant festgestelltAm) {
}
// KI-GENERIERT ENDE (Claude, Anthropic)
