/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude, Anthropic)
 * Eigener Code (@Johannes-01): Felder, markiert mit EIGENER CODE
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.shared.fachmodell;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

/**
 * Eine Zeile in der Vorgangsuebersicht, die alle Teams sehen.
 * Team 2 und 3 schicken uns ihren aktuellen Stand per Ereignis.
 */
public record VorgangsuebersichtEintrag(
        @NotBlank
        // EIGENER CODE START (@Johannes-01)
        String vorgangId,
        // EIGENER CODE ENDE (@Johannes-01)
        @NotBlank
        // EIGENER CODE START (@Johannes-01)
        String pflegehaushaltId,
        // EIGENER CODE ENDE (@Johannes-01)
        @NotNull
        // EIGENER CODE START (@Johannes-01)
        Prozessbereich prozessbereich,
        String vorgangsart,
        // EIGENER CODE ENDE (@Johannes-01)
        @NotNull
        // EIGENER CODE START (@Johannes-01)
        Vorgangszustand zustand,
        String naechsteAktion,
        String naechsteAktionRolle,
        Instant frist,
        String ergebnisText,
        // EIGENER CODE ENDE (@Johannes-01)
        @NotNull
        // EIGENER CODE START (@Johannes-01)
        Instant aktualisiertAm
        // EIGENER CODE ENDE (@Johannes-01)
) {
}
// KI-GENERIERT ENDE (Claude, Anthropic)
