/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Jackson085
 * Hauptautor: @Jackson085 mit Co-Autor Claude Code (Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.abgleich.dto;

// Erwartetes und tatsaechliches Ergebnis mit Abgleichstatus aus T1_ErgebnisAbgleich
public record AbgleichAnfrage(String erwartetesErgebnis, Long erwarteterBetragCent, String tatsaechlichesErgebnis, Long betragErstattetCent,
                              String abgleichStatus, String abweichungsText) {
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
