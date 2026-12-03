/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude, Anthropic)
 * Eigener Code (@Johannes-01): Klassenstruktur und Enum-Werte, markiert mit EIGENER CODE
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.erstattung;

import de.thi.pflegebackoffice.shared.fachmodell.BpmnWert;

/** Leistungsart einer Rechnung (Team-1-Projektannahme, BPMN-Formular). */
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
