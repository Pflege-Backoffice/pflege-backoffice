/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: @Johannes-01
 * KI-Code (Claude, Anthropic): Javadoc, Methode vonWert, markiert mit KI-GENERIERT
 */
// EIGENER CODE START (@Johannes-01)
package de.thi.pflegebackoffice.shared.fachmodell;

// KI-GENERIERT START (Claude, Anthropic)
/**
 * Wurde ein Dokument einem Vorgang zugeordnet? OFFEN heisst: noch nicht entschieden.
 * UEBERGEBEN: Der Dokumenteingang hat das Dokument an die Klaerungsstelle gegeben
 * (z. B. nicht lesbar, Dokumentart unklar, Eingangsfrist), der Grund steht in abschlussgrund.
 */
// KI-GENERIERT ENDE (Claude, Anthropic)
public enum Zuordnungsstatus implements BpmnWert {
    OFFEN,
    ZUGEORDNET,
    BESTEHENDER_VORGANG,
    VERWORFEN,
    NICHT_ZUORDENBAR,
    UEBERGEBEN;

    // KI-GENERIERT START (Claude, Anthropic)
    public static Zuordnungsstatus vonWert(String wert) {
        return BpmnWert.vonWert(Zuordnungsstatus.class, wert);
    }
    // KI-GENERIERT ENDE (Claude, Anthropic)
}
// EIGENER CODE ENDE (@Johannes-01)
