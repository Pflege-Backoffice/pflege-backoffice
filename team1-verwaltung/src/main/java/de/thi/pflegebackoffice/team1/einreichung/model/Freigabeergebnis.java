/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude, Anthropic)
 * Eigener Code (@Johannes-01): Klassenstruktur und Enum-Werte, markiert mit EIGENER CODE
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.einreichung.model;

import de.thi.pflegebackoffice.shared.fachmodell.BpmnWert;

/** Entscheidung der Kundin/des Kunden ueber eine Einreichung. Werte liefert Team 2. */
// EIGENER CODE START (@Johannes-01)
public enum Freigabeergebnis implements BpmnWert {
    FREIGEGEBEN,
    AENDERUNG,
    ABGELEHNT,
    NICHT_BERECHTIGT,
    KEINE_ENTSCHEIDUNG;
    // EIGENER CODE ENDE (@Johannes-01)

    public static Freigabeergebnis vonWert(String wert) {
        return BpmnWert.vonWert(Freigabeergebnis.class, wert);
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
