/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – aus eingang/ nach akte/ verschoben (Fachlichkeit Akte)
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.akte.dto;

/** T1_DokumentZuordnen, "Kandidaten und Dubletten in der Akte suchen": erkannte Daten + Hinweise. */
public record SuchenAnfrage(String pflegehaushaltId, String bezugVorgangId, String bestehenderVorgangId,
                            String dokumentart, Boolean lesbar, String erkennungStatus, String absender,
                            String datum, Long betragCent, String zeitraum, String bezugsperson,
                            String leistungsart, Boolean nachweisBeigefuegt) {
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
