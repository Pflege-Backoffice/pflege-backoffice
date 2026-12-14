/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – aus eingang/ nach akte/ verschoben (Fachlichkeit Akte)
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Akte-Suche neu: Haushalt vor Dublette, Prozessbezug, Enum
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.akte.dto;

/** Ergebnis der Akte-Suche; nicht passende Felder sind leer. */
public record SuchenAntwort(Zuordnungsergebnis zuordnung, String pflegehaushaltId, String bestehenderVorgangId,
                            String zuordnungsHinweis, String dublettenHinweis) {
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
