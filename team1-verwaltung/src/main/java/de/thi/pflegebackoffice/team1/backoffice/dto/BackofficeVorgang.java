/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @irinalozovskaya
 * Hauptautor: KI-generiert (Claude, Anthropic)
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.backoffice.dto;

import java.time.Instant;

/** Ein Vorgang in der Uebersicht des Sachbearbeiters. */
public record BackofficeVorgang(
        String vorgangId,
        String pflegehaushaltId,
        String pflegehaushalt,
        String vorgangsart,
        String zustand,
        String naechsteAktion,
        String naechsteAktionRolle,
        String offeneKundenaufgabe,
        Instant frist,
        Instant eroeffnetAm,
        Instant geschlossenAm,
        String abschlussgrund,
        String hinweis) {
}
// KI-GENERIERT ENDE (Claude, Anthropic)
