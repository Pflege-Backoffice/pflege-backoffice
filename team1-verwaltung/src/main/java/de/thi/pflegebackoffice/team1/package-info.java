/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Jackson085
 * Hauptautor: @Jackson085 mit Co-Autor Claude Code (Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
/**
 * Team 1 – Verwaltung und Erstattung: Rechnungen/Belege bis zum bestaetigten Ergebnis; gemeinsame
 * Pflegehaushalts- und Vorgangsakte, Dokumentzuordnung, teamuebergreifende Vorgangsuebersicht.
 * <ul>
 *   <li>{@code akte} – gemeinsame Akte fuer alle Teams (Tabellen {@code akte_*}): Pflegehaushalt,
 *       Person, Vorgang, Prozessinstanz, Dokument, Ergebnis, Ereignisprotokoll, Kennungszaehler.</li>
 *   <li>nur Team 1 (Tabellen {@code t1_*}), je fachlichem Gegenstand ein Paket:
 *       {@code vorgang} (eroeffnen, schliessen, uebergeben), {@code nachweis} (Nachweisbedarf),
 *       {@code anforderung} (Unterlagen beim Kunden anfordern), {@code einreichung} (Einreichung,
 *       Rueckmeldung), {@code abgleich} (Ergebnisabgleich).</li>
 *   <li>{@code eingang}, {@code erkennung}, {@code camel} – Integration ueber Queues und Camel;
 *       {@code prozess} – Deployment, Vorgaben, Aufgaben, Simulation.</li>
 * </ul>
 * Datenmodell und Begruendung: docs/geschaeftsmodell.md. REST-Pfade beginnen mit /api/v1/team1/...
 */
package de.thi.pflegebackoffice.team1;
// KI-GENERIERT ENDE (Claude Code, Anthropic)
