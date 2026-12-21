/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @hendranrm
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.abgleich.dto;

import de.thi.pflegebackoffice.shared.fachmodell.Vorgangszustand;
import de.thi.pflegebackoffice.team1.abgleich.model.Abgleichstatus;
import de.thi.pflegebackoffice.team1.abgleich.model.Ergebnisart;

import java.time.Instant;

// Abschlussansicht (Teamauftrag 1, Abschnitt 8): erwartetes und tatsaechliches Ergebnis eines Vorgangs
public record Abschlussansicht(
        String vorgangId,
        Vorgangszustand zustand,
        Ergebnisart erwartetesErgebnis,
        Long erwarteterBetragCent,
        Ergebnisart tatsaechlichesErgebnis,
        Long betragErstattetCent,
        Abgleichstatus abgleichStatus,
        String abweichungsText,
        String ergebnisText,
        Instant geschlossenAm) {
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
