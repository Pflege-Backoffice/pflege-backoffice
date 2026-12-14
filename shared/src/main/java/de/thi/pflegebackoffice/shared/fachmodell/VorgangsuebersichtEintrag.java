/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: @Johannes-01
 * KI-Code (Claude, Anthropic): Javadoc, Validierungsannotationen, markiert mit KI-GENERIERT
 */
// EIGENER CODE START (@Johannes-01)
package de.thi.pflegebackoffice.shared.fachmodell;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

// KI-GENERIERT START (Claude, Anthropic)
/**
 * Eine Zeile in der Vorgangsuebersicht, die alle Teams sehen.
 * Team 2 und 3 schicken uns ihren aktuellen Stand per Ereignis.
 */
// KI-GENERIERT ENDE (Claude, Anthropic)
public record VorgangsuebersichtEintrag(
        // KI-GENERIERT START (Claude, Anthropic)
        @NotBlank
        // KI-GENERIERT ENDE (Claude, Anthropic)
        String vorgangId,
        // KI-GENERIERT START (Claude, Anthropic)
        @NotBlank
        // KI-GENERIERT ENDE (Claude, Anthropic)
        String pflegehaushaltId,
        // KI-GENERIERT START (Claude, Anthropic)
        @NotNull
        // KI-GENERIERT ENDE (Claude, Anthropic)
        Prozessbereich prozessbereich,
        String vorgangsart,
        // KI-GENERIERT START (Claude, Anthropic)
        @NotNull
        // KI-GENERIERT ENDE (Claude, Anthropic)
        Vorgangszustand zustand,
        String naechsteAktion,
        String naechsteAktionRolle,
        Instant frist,
        String ergebnisText,
        // KI-GENERIERT START (Claude, Anthropic)
        @NotNull
        // KI-GENERIERT ENDE (Claude, Anthropic)
        Instant aktualisiertAm
) {
}
// EIGENER CODE ENDE (@Johannes-01)
