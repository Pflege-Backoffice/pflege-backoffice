/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Jackson085
 * Hauptautor: @Jackson085 mit Co-Autor Claude Code (Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.nachweis.dto;

/** "Nachweis in der Akte pruefen": benoetigter Nachweis laut T1_Nachweisbedarf (Leistungsart, Bezeichnung, Zweck). */
public record NachweisPruefenAnfrage(String leistungsart, String bezeichnung, String zweck, boolean weitereAnforderungErlaubt) {
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
