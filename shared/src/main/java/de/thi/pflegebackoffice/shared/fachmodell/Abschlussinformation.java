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
 * Der geschlossene Vorgang selbst steht als vorgangId im Ereignis drumherum. Ein Feld fuer das
 * Zielteam gibt es bewusst nicht: Camel leitet die Nachricht anhand von bezugVorgangId weiter
 * (VG-T2-... an Team 2, VG-T3-... an Team 3, siehe Kennungen#teamVon). Ohne bezugVorgangId geht
 * sie nur in die gemeinsame Vorgangsuebersicht. Noch nicht abgestimmt (OP-012).
 *
 * @param endzustand         wie es ausging, z. B. ERFOLGREICH_ABGESCHLOSSEN oder ABGEBROCHEN
 * @param abschlussgrund     kurzer Code fuer den Grund
 * @param ergebnisText       Text fuer die Kundin/den Kunden
 * @param bezugVorgangId     Vorgang des Teams, das den Vorgang ausgeloest hat, z. B. VG-T3-0042;
 *                           leer, wenn er z. B. mit einem Upload der Kundin/des Kunden begann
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
