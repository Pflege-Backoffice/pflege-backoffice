/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – aus eingang/EingangRessource herausgeloest
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.prozess.dto;

/** "An Pruefstelle eskalieren": Gruppe und Prioritaet einer offenen Benutzeraufgabe aendern. */
public record EskalationAnfrage(String prozessinstanzId, String aufgabe, String gruppe, Integer prioritaet) {
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
