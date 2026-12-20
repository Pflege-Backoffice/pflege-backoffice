/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @irinalozovskaya
 * Hauptautor: KI-generiert (Claude, Anthropic)
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.backoffice.dto;

import java.util.List;

/** Ein Feld des Aufgabenformulars (aus dem BPMN-Formular der Engine). */
public record AufgabeFeld(
        String id,
        String bezeichnung,
        /** string, long, boolean oder enum. */
        String typ,
        boolean pflicht,
        boolean nurLesen,
        Object wert,
        /** Nur bei enum: erlaubte Werte. */
        List<AufgabeAuswahl> auswahl) {
}
// KI-GENERIERT ENDE (Claude, Anthropic)
