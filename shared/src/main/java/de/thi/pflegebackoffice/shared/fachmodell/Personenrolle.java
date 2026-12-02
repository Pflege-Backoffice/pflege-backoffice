/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude, Anthropic)
 * Eigener Code (@Johannes-01): Enum-Werte, markiert mit EIGENER CODE
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.shared.fachmodell;

/** Welche Rolle eine Person im Pflegehaushalt hat. */
public enum Personenrolle implements BpmnWert {
    // EIGENER CODE START (@Johannes-01)
    PFLEGEBEDUERFTIGE_PERSON,
    PFLEGEPERSON,
    WEITERE_UNTERSTUETZUNG;
    // EIGENER CODE ENDE (@Johannes-01)

    public static Personenrolle vonWert(String wert) {
        return BpmnWert.vonWert(Personenrolle.class, wert);
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
