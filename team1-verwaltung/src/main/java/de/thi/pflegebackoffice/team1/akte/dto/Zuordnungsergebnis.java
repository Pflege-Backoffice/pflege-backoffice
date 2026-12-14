/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Jackson085
 * Hauptautor: @Jackson085 mit Co-Autor Claude Code (Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.akte.dto;

import com.fasterxml.jackson.annotation.JsonValue;

/** Ergebnis der Akte-Suche; im JSON klein geschrieben, so wie das Gateway "Zuordnung?" es prueft. */
public enum Zuordnungsergebnis {
    EINDEUTIG, BESTEHEND, DUBLETTE, UNKLAR;

    @JsonValue
    public String wert() {
        return name().toLowerCase();
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
