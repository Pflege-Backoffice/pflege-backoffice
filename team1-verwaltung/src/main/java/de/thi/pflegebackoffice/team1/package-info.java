/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Jackson085
 * Hauptautor: @Jackson085 mit Co-Autor Claude Code (Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
/**
 * Team 1 – Verwaltung und Erstattung: Rechnungen/Belege bis zum bestaetigten Ergebnis; gemeinsame
 * Pflegehaushalts- und Vorgangsakte, Dokumentzuordnung, teamuebergreifende Vorgangsuebersicht.
 * - {@code akte}: gemeinsame Akte fuer alle Teams (Tabellen akte_*): Pflegehaushalt, Person, Vorgang,
 *   Prozessinstanz, Dokument, Ergebnis, Ereignisprotokoll, Kennungszaehler.
 * - nur Team 1 (Tabellen t1_*), je fachlichem Gegenstand ein Paket: vorgang (eroeffnen, schliessen,
 *   uebergeben), nachweis (Nachweisbedarf), anforderung (Unterlagen beim Kunden anfordern), einreichung
 *   (Einreichung, Rueckmeldung), abgleich (Ergebnisabgleich).
 * - eingang, erkennung, camel: Integration ueber Queues und Camel, REST-Eingang von Team 2/3;
 *   prozess: Deployment, Vorgaben, Aufgaben, Adressen von Team 2/3 (partnerApi).
 * Datenmodell und Begruendung: docs/geschaeftsmodell.md. REST-Pfade beginnen mit /api/v1/team1/...
 */
package de.thi.pflegebackoffice.team1;
// KI-GENERIERT ENDE (Claude Code, Anthropic)
