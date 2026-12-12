/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: @Johannes-01
 * KI-Code (Claude, Anthropic): Javadoc, Methode vonWert, markiert mit KI-GENERIERT
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 */
// EIGENER CODE START (@Johannes-01)
package de.thi.pflegebackoffice.team1.erstattung.model;

import de.thi.pflegebackoffice.shared.fachmodell.BpmnWert;

// KI-GENERIERT START (Claude, Anthropic)
/** Woher ein Nachweis kam. */
// KI-GENERIERT ENDE (Claude, Anthropic)
public enum Nachweisquelle implements BpmnWert {
    BEIGEFUEGT,
    AKTE,
    NACHGEREICHT;

    // KI-GENERIERT START (Claude, Anthropic)
    public static Nachweisquelle vonWert(String wert) {
        return BpmnWert.vonWert(Nachweisquelle.class, wert);
    }
    // KI-GENERIERT ENDE (Claude, Anthropic)
}
// EIGENER CODE ENDE (@Johannes-01)
