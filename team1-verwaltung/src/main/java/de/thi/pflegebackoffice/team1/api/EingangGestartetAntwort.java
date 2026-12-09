/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.api;

/**
 * Antwort auf einen angenommenen Dokumenteingang (HTTP 201).
 *
 * @param prozessinstanzId Engine-ID der Instanz von T1_Dokumenteingang
 */
public record EingangGestartetAntwort(
        String dokumentId,
        String prozessinstanzId,
        String pflegehaushaltId,
        String herkunft) {
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
