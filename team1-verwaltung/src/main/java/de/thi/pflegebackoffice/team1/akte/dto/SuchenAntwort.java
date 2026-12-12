/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – aus eingang/ nach akte/ verschoben (Fachlichkeit Akte)
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.akte.dto;

/**
 * @param zuordnung eindeutig, bestehend, dublette oder unklar (Werte des Gateways "Zuordnung?")
 */
public record SuchenAntwort(String zuordnung, String pflegehaushaltId, String bestehenderVorgangId,
                            String zuordnungsHinweis, String dublettenHinweis) {
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
