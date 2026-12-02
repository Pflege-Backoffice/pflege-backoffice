/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude, Anthropic)
 * Eigener Code (@Johannes-01): Enum-Werte, markiert mit EIGENER CODE
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.erstattung;

import de.thi.pflegebackoffice.shared.fachmodell.BpmnWert;

/** Stand eines fehlenden Nachweises. */
public enum Nachweisstatus implements BpmnWert {
    // EIGENER CODE START (@Johannes-01)
    OFFEN,
    ANGEFORDERT,
    VORHANDEN,
    NICHT_BESCHAFFBAR;
    // EIGENER CODE ENDE (@Johannes-01)

    public static Nachweisstatus vonWert(String wert) {
        return BpmnWert.vonWert(Nachweisstatus.class, wert);
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
