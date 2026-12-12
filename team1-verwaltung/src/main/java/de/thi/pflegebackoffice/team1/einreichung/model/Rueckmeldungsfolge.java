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
/**
 * Was aus einer Rueckmeldung folgt. NACHREICHEN: Die Kasse fragt nach oder fordert Unterlagen an,
 * Team 1 reicht nach erneuter Freigabe in der naechsten Runde nach.
 */
// KI-GENERIERT ENDE (Claude, Anthropic)
public enum Rueckmeldungsfolge implements BpmnWert {
    ERGEBNIS,
    NACHREICHEN,
    UEBERGEBEN;

    // KI-GENERIERT START (Claude, Anthropic)
    public static Rueckmeldungsfolge vonWert(String wert) {
        return BpmnWert.vonWert(Rueckmeldungsfolge.class, wert);
    }
    // KI-GENERIERT ENDE (Claude, Anthropic)
}
// EIGENER CODE ENDE (@Johannes-01)
