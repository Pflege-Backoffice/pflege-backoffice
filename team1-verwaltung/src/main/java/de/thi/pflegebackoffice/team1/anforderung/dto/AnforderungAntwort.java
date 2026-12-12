/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – aus eingang/ nach akte/ verschoben (Fachlichkeit Akte)
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Fachlichkeit aus den DPE-Modellen ergaenzt
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.anforderung.dto;

/**
 * @param anforderungZweck Zweck fuer die Kundin oder den Kunden (Standardtext, wenn keiner angegeben war)
 * @param anforderungFrist Frist der Anforderung (ISO-8601-Dauer)
 */
public record AnforderungAntwort(String anforderungId, String zustand, String anforderungZweck,
                                 String anforderungFrist, String anforderungEndFrist) {
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
