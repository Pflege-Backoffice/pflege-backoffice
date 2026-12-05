/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: @Johannes-01
 * KI-Code (Claude, Anthropic): Javadoc, Validierungsannotationen, markiert mit KI-GENERIERT
 */
// EIGENER CODE START (@Johannes-01)
package de.thi.pflegebackoffice.shared.fachmodell;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;

// KI-GENERIERT START (Claude, Anthropic)
/**
 * Wie ein Vorgang ausgegangen ist. Wird mitgeschickt, wenn ein Vorgang geschlossen wird.
 *
 * @param endzustand         wie es ausging, z. B. ERFOLGREICH_ABGESCHLOSSEN oder ABGEBROCHEN
 * @param abschlussgrund     kurzer Code fuer den Grund
 * @param ergebnisText       Text fuer die Kundin/den Kunden
 * @param bezugVorgangId     zugehoeriger Vorgang eines anderen Teams, falls es einen gibt
 * @param abschlussZeitpunkt wann der Vorgang geschlossen wurde
 */
// KI-GENERIERT ENDE (Claude, Anthropic)
public record Abschlussinformation(
        // KI-GENERIERT START (Claude, Anthropic)
        @NotNull
        // KI-GENERIERT ENDE (Claude, Anthropic)
        Vorgangszustand endzustand,
        String abschlussgrund,
        String ergebnisText,
        String bezugVorgangId,
        // KI-GENERIERT START (Claude, Anthropic)
        @NotNull
        // KI-GENERIERT ENDE (Claude, Anthropic)
        Instant abschlussZeitpunkt
) {
}
// EIGENER CODE ENDE (@Johannes-01)
