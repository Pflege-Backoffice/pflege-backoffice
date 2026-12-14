/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.eingang.dto;

/**
 * Antwort auf ein angenommenes Ereignis (HTTP 202); verarbeitet wird es asynchron ueber die Queue
 * team1.eingang. Den Stand verfolgt der Aufrufer ueber die dokumentId.
 *
 * @param ereignisId Grundlage der Erkennung doppelt zugestellter Ereignisse
 */
public record EreignisAngenommenAntwort(String ereignisId, String dokumentId) {
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
