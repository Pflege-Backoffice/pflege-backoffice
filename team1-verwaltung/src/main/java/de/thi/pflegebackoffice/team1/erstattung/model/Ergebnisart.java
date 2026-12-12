/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude, Anthropic)
 * Eigener Code (@Johannes-01): Klassenstruktur und Enum-Werte, markiert mit EIGENER CODE
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.erstattung.model;

import de.thi.pflegebackoffice.shared.fachmodell.BpmnWert;

/** Art des (erwarteten oder tatsaechlichen) Ergebnisses einer Einreichung. */
// EIGENER CODE START (@Johannes-01)
public enum Ergebnisart implements BpmnWert {
    ERSTATTUNG("erstattung"),
    TEILERSTATTUNG("teilerstattung"),
    ABLEHNUNG("ablehnung"),
    SONSTIGES("sonstiges");
    // EIGENER CODE ENDE (@Johannes-01)

    private final String wert;

    Ergebnisart(String wert) {
        this.wert = wert;
    }

    @Override
    public String wert() {
        return wert;
    }

    public static Ergebnisart vonWert(String wert) {
        return BpmnWert.vonWert(Ergebnisart.class, wert);
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
