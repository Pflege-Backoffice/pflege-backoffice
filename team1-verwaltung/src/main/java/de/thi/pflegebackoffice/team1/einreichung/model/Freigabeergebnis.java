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

/** Entscheidung der Kundin/des Kunden ueber eine Einreichung. Werte liefert Team 2 – bitte bestaetigen (OP-009). */
// EIGENER CODE START (@Johannes-01)
public enum Freigabeergebnis implements BpmnWert {
    FREIGEGEBEN("freigegeben"),
    AENDERUNG("aenderung"),
    ABGELEHNT("abgelehnt"),
    NICHT_BERECHTIGT("nicht_berechtigt"),
    KEINE_ENTSCHEIDUNG("keine_entscheidung");
    // EIGENER CODE ENDE (@Johannes-01)

    private final String wert;

    Freigabeergebnis(String wert) {
        this.wert = wert;
    }

    @Override
    public String wert() {
        return wert;
    }

    public static Freigabeergebnis vonWert(String wert) {
        return BpmnWert.vonWert(Freigabeergebnis.class, wert);
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
