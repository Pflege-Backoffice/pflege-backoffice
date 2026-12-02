/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude, Anthropic)
 * Eigener Code (@Johannes-01): Felder, markiert mit EIGENER CODE
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.shared.fachmodell;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;

/**
 * Wie ein Vorgang ausgegangen ist. Wird mitgeschickt, wenn ein Vorgang geschlossen wird.
 *
 * @param endzustand         wie es ausging, z. B. ERFOLGREICH_ABGESCHLOSSEN oder ABGEBROCHEN
 * @param abschlussgrund     kurzer Code fuer den Grund
 * @param ergebnisText       Text fuer die Kundin/den Kunden
 * @param bezugVorgangId     zugehoeriger Vorgang eines anderen Teams, falls es einen gibt
 * @param abschlussZeitpunkt wann der Vorgang geschlossen wurde
 */
public record Abschlussinformation(
        @NotNull
        // EIGENER CODE START (@Johannes-01)
        Vorgangszustand endzustand,
        String abschlussgrund,
        String ergebnisText,
        String bezugVorgangId,
        // EIGENER CODE ENDE (@Johannes-01)
        @NotNull
        // EIGENER CODE START (@Johannes-01)
        Instant abschlussZeitpunkt
        // EIGENER CODE ENDE (@Johannes-01)
) {
}
// KI-GENERIERT ENDE (Claude, Anthropic)
