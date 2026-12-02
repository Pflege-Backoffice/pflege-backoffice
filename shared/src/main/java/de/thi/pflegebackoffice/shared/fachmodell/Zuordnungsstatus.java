/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude, Anthropic)
 * Eigener Code (@Johannes-01): Enum-Werte, markiert mit EIGENER CODE
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.shared.fachmodell;

/** Wurde ein Dokument einem Vorgang zugeordnet? OFFEN heisst: noch nicht entschieden. */
public enum Zuordnungsstatus implements BpmnWert {
    // EIGENER CODE START (@Johannes-01)
    OFFEN,
    ZUGEORDNET,
    BESTEHENDER_VORGANG,
    VERWORFEN,
    NICHT_ZUORDENBAR;
    // EIGENER CODE ENDE (@Johannes-01)

    public static Zuordnungsstatus vonWert(String wert) {
        return BpmnWert.vonWert(Zuordnungsstatus.class, wert);
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
