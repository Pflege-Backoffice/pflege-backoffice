/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude, Anthropic)
 * Eigener Code (@Johannes-01): Klassenstruktur und Enum-Werte, markiert mit EIGENER CODE
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.shared.fachmodell;

/** Ist das Dokument eine Rechnung oder ein Nachweis? */
// EIGENER CODE START (@Johannes-01)
public enum Dokumentart implements BpmnWert {
    RECHNUNG("rechnung"),
    NACHWEIS("nachweis");
    // EIGENER CODE ENDE (@Johannes-01)

    private final String wert;

    Dokumentart(String wert) {
        this.wert = wert;
    }

    @Override
    public String wert() {
        return wert;
    }

    public static Dokumentart vonWert(String wert) {
        return BpmnWert.vonWert(Dokumentart.class, wert);
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
