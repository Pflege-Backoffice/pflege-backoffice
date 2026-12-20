/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @irinalozovskaya
 * Hauptautor: KI-generiert (Claude, Anthropic)
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.portal.dto;

import java.time.Instant;

/** Ein Vorgang in der Uebersicht des Kundenportals. */
public record PortalVorgang(
        String vorgangId,
        String vorgangsart,
        String zustand,
        String naechsteAktion,
        String offeneKundenaufgabe,
        Instant frist,
        Instant eroeffnetAm,
        Instant geschlossenAm) {
}
// KI-GENERIERT ENDE (Claude, Anthropic)
