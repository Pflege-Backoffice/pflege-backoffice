/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: @Johannes-01
 * KI-Code (Claude, Anthropic): Javadoc, Methode vonWert, markiert mit KI-GENERIERT
 */
// EIGENER CODE START (@Johannes-01)
package de.thi.pflegebackoffice.shared.fachmodell;

// KI-GENERIERT START (Claude, Anthropic)
/** Welche Rolle eine Person im Pflegehaushalt hat. */
// KI-GENERIERT ENDE (Claude, Anthropic)
public enum Personenrolle implements BpmnWert {
    PFLEGEBEDUERFTIGE_PERSON,
    PFLEGEPERSON,
    WEITERE_UNTERSTUETZUNG;

    // KI-GENERIERT START (Claude, Anthropic)
    public static Personenrolle vonWert(String wert) {
        return BpmnWert.vonWert(Personenrolle.class, wert);
    }
    // KI-GENERIERT ENDE (Claude, Anthropic)
}
// EIGENER CODE ENDE (@Johannes-01)
