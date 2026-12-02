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

/**
 * Ein anderes Team schickt Team 1 eine Rechnung oder einen Nachweis.
 * Vorgang und Pflegehaushalt stehen nicht hier, sondern im Ereignis drumherum.
 *
 * @param dokumentId     Kennung des Dokuments, z. B. DK-0001
 * @param bezeichnung    z. B. "Liefernachweis"
 * @param bezugVorgangId Vorgang des abgebenden Teams, z. B. VG-T3-0042
 */
public record DokumentUebergabe(
        @NotBlank
        // EIGENER CODE START (@Johannes-01)
        String dokumentId,
        // EIGENER CODE ENDE (@Johannes-01)
        @NotNull
        // EIGENER CODE START (@Johannes-01)
        Herkunft herkunft,
        // EIGENER CODE ENDE (@Johannes-01)
        @NotNull
        // EIGENER CODE START (@Johannes-01)
        Dokumentart dokumentart,
        String bezeichnung,
        String bezugVorgangId,
        String dateiname
        // EIGENER CODE ENDE (@Johannes-01)
) {
}
// KI-GENERIERT ENDE (Claude, Anthropic)
