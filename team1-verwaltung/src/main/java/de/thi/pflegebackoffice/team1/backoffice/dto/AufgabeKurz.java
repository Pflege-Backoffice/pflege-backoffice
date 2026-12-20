/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @irinalozovskaya
 * Hauptautor: KI-generiert (Claude, Anthropic)
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.backoffice.dto;

import java.time.Instant;

/** Eine Benutzeraufgabe in der Liste. */
public record AufgabeKurz(
        String aufgabeId,
        /** Technischer Schluessel im BPMN, z. B. Erfassen oder Ziel. */
        String schluessel,
        String name,
        String bearbeiter,
        String gruppe,
        int prioritaet,
        Instant erstelltAm,
        Instant faelligAm,
        String vorgangId,
        String dokumentId) {
}
// KI-GENERIERT ENDE (Claude, Anthropic)
