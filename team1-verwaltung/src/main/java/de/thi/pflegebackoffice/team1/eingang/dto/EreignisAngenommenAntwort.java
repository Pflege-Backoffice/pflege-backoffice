/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.eingang.dto;

/**
 * Antwort auf ein angenommenes Ereignis (HTTP 202): Es liegt in der Queue {@code team1.eingang}, Camel
 * verarbeitet es asynchron. Den Stand des Dokuments verfolgt der Aufrufer ueber die {@code dokumentId}.
 *
 * @param ereignisId Kennung des Ereignisses (Grundlage der Dublettenerkennung)
 * @param dokumentId betroffenes Dokument, falls angegeben
 */
public record EreignisAngenommenAntwort(String ereignisId, String dokumentId) {
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
