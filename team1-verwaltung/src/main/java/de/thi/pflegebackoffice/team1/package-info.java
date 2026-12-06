/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: <NAME>
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
/**
 * Team 1 – Verwaltung und Erstattung: Rechnungen/Belege bis zum bestaetigten Ergebnis; gemeinsame
 * Pflegehaushalts- und Vorgangsakte, Dokumentzuordnung, teamuebergreifende Vorgangsuebersicht.
 * <ul>
 *   <li>{@code akte} – gemeinsame Akte fuer alle Teams (Tabellen {@code akte_*}): Pflegehaushalt,
 *       Person, Vorgang, Prozessinstanz, Dokument, Ergebnis, Ereignisprotokoll, Kennungszaehler.</li>
 *   <li>{@code erstattung} – nur Team 1 (Tabellen {@code t1_*}): Nachweisbedarf, Einreichung,
 *       Rueckmeldung, Ergebnisabgleich.</li>
 * </ul>
 * Datenmodell und Begruendung: docs/geschaeftsmodell.md. REST-Pfade beginnen mit /api/v1/team1/...
 */
package de.thi.pflegebackoffice.team1;
// KI-GENERIERT ENDE (Claude Code, Anthropic)
