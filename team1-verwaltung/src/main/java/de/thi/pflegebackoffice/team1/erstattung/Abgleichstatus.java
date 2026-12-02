/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude, Anthropic)
 * Eigener Code (@Johannes-01): Enum-Werte, markiert mit EIGENER CODE
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.erstattung;

import de.thi.pflegebackoffice.shared.fachmodell.BpmnWert;

/** Vergleich erwartetes vs. tatsaechliches Ergebnis. */
public enum Abgleichstatus implements BpmnWert {
    // EIGENER CODE START (@Johannes-01)
    ENTSPRICHT,
    ABWEICHUNG,
    NEGATIV,
    KEIN_ERGEBNIS;
    // EIGENER CODE ENDE (@Johannes-01)

    public static Abgleichstatus vonWert(String wert) {
        return BpmnWert.vonWert(Abgleichstatus.class, wert);
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
