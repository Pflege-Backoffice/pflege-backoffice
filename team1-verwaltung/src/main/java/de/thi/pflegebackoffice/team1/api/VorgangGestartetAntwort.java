/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: Hendran Rajvela Manimaran
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.api;

/**
 * Antwort auf einen erfolgreich angenommenen Dokumenteingang (HTTP 201).
 */
public record VorgangGestartetAntwort(
        String vorgangId,
        String pflegehaushaltId,
        String dokumentId,
        String herkunft) {
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
