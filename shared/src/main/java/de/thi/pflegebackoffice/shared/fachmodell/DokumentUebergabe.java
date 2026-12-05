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

// KI-GENERIERT START (Claude, Anthropic)
/**
 * Ein anderes Team schickt Team 1 eine Rechnung oder einen Nachweis.
 * Vorgang und Pflegehaushalt stehen nicht hier, sondern im Ereignis drumherum.
 *
 * @param dokumentId     Kennung des Dokuments, z. B. DK-0001
 * @param bezeichnung    z. B. "Liefernachweis"
 * @param bezugVorgangId Vorgang des abgebenden Teams, z. B. VG-T3-0042
 */
// KI-GENERIERT ENDE (Claude, Anthropic)
public record DokumentUebergabe(
        // KI-GENERIERT START (Claude, Anthropic)
        @NotBlank
        // KI-GENERIERT ENDE (Claude, Anthropic)
        String dokumentId,
        // KI-GENERIERT START (Claude, Anthropic)
        @NotNull
        // KI-GENERIERT ENDE (Claude, Anthropic)
        Herkunft herkunft,
        // KI-GENERIERT START (Claude, Anthropic)
        @NotNull
        // KI-GENERIERT ENDE (Claude, Anthropic)
        Dokumentart dokumentart,
        String bezeichnung,
        String bezugVorgangId,
        String dateiname
) {
}
// EIGENER CODE ENDE (@Johannes-01)
