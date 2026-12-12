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

/** Leistungsart einer Rechnung, wie Team 1 sie beim Erfassen auswaehlt (Team-1-Projektannahme). */
// EIGENER CODE START (@Johannes-01)
public enum Leistungsart implements BpmnWert {
    ENTLASTUNGSLEISTUNG("entlastungsleistung"),
    VERHINDERUNGSPFLEGE("verhinderungspflege"),
    PFLEGEHILFSMITTEL("pflegehilfsmittel"),
    SONSTIGE("sonstige");
    // EIGENER CODE ENDE (@Johannes-01)

    private final String wert;

    Leistungsart(String wert) {
        this.wert = wert;
    }

    @Override
    public String wert() {
        return wert;
    }

    public static Leistungsart vonWert(String wert) {
        return BpmnWert.vonWert(Leistungsart.class, wert);
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
