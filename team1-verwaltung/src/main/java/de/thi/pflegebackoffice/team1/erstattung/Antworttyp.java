/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude, Anthropic)
 * Eigener Code (@Johannes-01): Enum-Werte, markiert mit EIGENER CODE
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.erstattung;

import de.thi.pflegebackoffice.shared.fachmodell.BpmnWert;

/** Art der Antwort der Gegenstelle. Werte liefert Team 3 – bitte bestaetigen (OP-009). */
public enum Antworttyp implements BpmnWert {
    // EIGENER CODE START (@Johannes-01)
    BESTAETIGUNG,
    TEILRESULTAT,
    ABLEHNUNG,
    RUECKFRAGE,
    NACHFORDERUNG,
    KEINE_ANTWORT,
    UNBEKANNT;
    // EIGENER CODE ENDE (@Johannes-01)

    public static Antworttyp vonWert(String wert) {
        return BpmnWert.vonWert(Antworttyp.class, wert);
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
