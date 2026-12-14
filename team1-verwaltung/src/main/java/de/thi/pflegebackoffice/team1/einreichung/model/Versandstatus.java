/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: @Johannes-01
 * KI-Code (Claude, Anthropic): Javadoc, Methode vonWert, markiert mit KI-GENERIERT
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 */
// EIGENER CODE START (@Johannes-01)
package de.thi.pflegebackoffice.team1.einreichung.model;

import de.thi.pflegebackoffice.shared.fachmodell.BpmnWert;

// KI-GENERIERT START (Claude, Anthropic)
/** Versandstand einer Einreichung, auch fuer ihre Ruecknahme. */
// KI-GENERIERT ENDE (Claude, Anthropic)
public enum Versandstatus implements BpmnWert {
    NICHT_VERSANDT,
    VERSANDT,
    FEHLGESCHLAGEN;

    // KI-GENERIERT START (Claude, Anthropic)
    public static Versandstatus vonWert(String wert) {
        return BpmnWert.vonWert(Versandstatus.class, wert);
    }
    // KI-GENERIERT ENDE (Claude, Anthropic)
}
// EIGENER CODE ENDE (@Johannes-01)
