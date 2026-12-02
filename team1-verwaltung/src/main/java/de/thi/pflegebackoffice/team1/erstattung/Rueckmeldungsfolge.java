/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude, Anthropic)
 * Eigener Code (@Johannes-01): Enum-Werte, markiert mit EIGENER CODE
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.erstattung;

import de.thi.pflegebackoffice.shared.fachmodell.BpmnWert;

/** Was aus einer Rueckmeldung folgt. */
public enum Rueckmeldungsfolge implements BpmnWert {
    // EIGENER CODE START (@Johannes-01)
    ERGEBNIS,
    RUECKFRAGE,
    UEBERGEBEN;
    // EIGENER CODE ENDE (@Johannes-01)

    public static Rueckmeldungsfolge vonWert(String wert) {
        return BpmnWert.vonWert(Rueckmeldungsfolge.class, wert);
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
