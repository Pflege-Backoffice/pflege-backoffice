/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude, Anthropic)
 * Eigener Code (@Johannes-01): Klassenstruktur und Enum-Werte, markiert mit EIGENER CODE
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.shared.fachmodell;

/** Woher ein Dokument kommt: hochgeladen, von Hand erfasst oder von Team 2/3 geschickt. */
// EIGENER CODE START (@Johannes-01)
public enum Herkunft implements BpmnWert {
    UPLOAD("Upload"),
    ERFASSUNG("Erfassung"),
    TEAM2("Team2"),
    TEAM3("Team3");
    // EIGENER CODE ENDE (@Johannes-01)

    private final String wert;

    Herkunft(String wert) {
        this.wert = wert;
    }

    @Override
    public String wert() {
        return wert;
    }

    public static Herkunft vonWert(String wert) {
        return BpmnWert.vonWert(Herkunft.class, wert);
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
