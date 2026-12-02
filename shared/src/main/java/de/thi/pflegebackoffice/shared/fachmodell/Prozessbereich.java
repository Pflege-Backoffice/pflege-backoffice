/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude, Anthropic)
 * Eigener Code (@Johannes-01): Enum-Werte, markiert mit EIGENER CODE
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.shared.fachmodell;

/** Welches Team einen Vorgang bearbeitet. */
public enum Prozessbereich implements BpmnWert {
    // EIGENER CODE START (@Johannes-01)
    TEAM1_ERSTATTUNG,
    TEAM2_MATERIAL,
    TEAM3_ABWESENHEIT;
    // EIGENER CODE ENDE (@Johannes-01)

    public static Prozessbereich vonWert(String wert) {
        return BpmnWert.vonWert(Prozessbereich.class, wert);
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
