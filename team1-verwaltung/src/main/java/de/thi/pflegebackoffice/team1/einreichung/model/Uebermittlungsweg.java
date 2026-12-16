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

/** Wie eine Einreichung an die Gegenstelle geht. */
// EIGENER CODE START (@Johannes-01)
public enum Uebermittlungsweg implements BpmnWert {
    SIMULIERT_JMS,
    MANUELL;
    // EIGENER CODE ENDE (@Johannes-01)

    public static Uebermittlungsweg vonWert(String wert) {
        return BpmnWert.vonWert(Uebermittlungsweg.class, wert);
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
