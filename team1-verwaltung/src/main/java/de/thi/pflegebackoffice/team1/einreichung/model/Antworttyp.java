/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: @Johannes-01
 * KI-Code (Claude, Anthropic): Javadoc, Methode vonWert, markiert mit KI-GENERIERT
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 */
// EIGENER CODE START (@Johannes-01)
package de.thi.pflegebackoffice.team1.einreichung.model;

import de.thi.pflegebackoffice.shared.fachmodell.BpmnWert;

// KI-GENERIERT START (Claude, Anthropic)
/** Art der Antwort der Gegenstelle. Werte liefert Team 3 – bitte bestaetigen (OP-009). */
// KI-GENERIERT ENDE (Claude, Anthropic)
public enum Antworttyp implements BpmnWert {
    BESTAETIGUNG,
    TEILRESULTAT,
    ABLEHNUNG,
    RUECKFRAGE,
    NACHFORDERUNG,
    KEINE_ANTWORT,
    UNBEKANNT;

    // KI-GENERIERT START (Claude, Anthropic)
    public static Antworttyp vonWert(String wert) {
        return BpmnWert.vonWert(Antworttyp.class, wert);
    }
    // KI-GENERIERT ENDE (Claude, Anthropic)
}
// EIGENER CODE ENDE (@Johannes-01)
