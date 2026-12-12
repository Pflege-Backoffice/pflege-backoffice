/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Jackson085
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.erstattung.dto;

/** Versandstatus von Team 3 (VERSANDT oder FEHLGESCHLAGEN); ruecknahme = Ruecknahme statt Einreichung. */
public record VersandAnfrage(String versandStatus, String nachrichtId, boolean ruecknahme) {
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
