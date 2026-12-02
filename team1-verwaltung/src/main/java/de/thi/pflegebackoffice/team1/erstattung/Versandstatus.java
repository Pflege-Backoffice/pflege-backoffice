/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude, Anthropic)
 * Eigener Code (@Johannes-01): Enum-Werte, markiert mit EIGENER CODE
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.erstattung;

import de.thi.pflegebackoffice.shared.fachmodell.BpmnWert;

/** Versandstand einer Einreichung. */
public enum Versandstatus implements BpmnWert {
    // EIGENER CODE START (@Johannes-01)
    NICHT_VERSANDT,
    VERSANDT;
    // EIGENER CODE ENDE (@Johannes-01)

    public static Versandstatus vonWert(String wert) {
        return BpmnWert.vonWert(Versandstatus.class, wert);
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
