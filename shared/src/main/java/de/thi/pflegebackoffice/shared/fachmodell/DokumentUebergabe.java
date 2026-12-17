/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: @Johannes-01
 * KI-Code (Claude, Anthropic): Javadoc, Validierungsannotationen, markiert mit KI-GENERIERT
 * Geaendert: @Johannes-01 (KI-generiert, Claude Code) – pflegehaushaltId und absenderVorgangId ergaenzt, REST-Rumpf ohne Ereignisrahmen
 */
// EIGENER CODE START (@Johannes-01)
package de.thi.pflegebackoffice.shared.fachmodell;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// KI-GENERIERT START (Claude, Anthropic)
/**
 * Ein anderes Team uebergibt Team 1 eine Rechnung oder einen Nachweis, synchron per
 * {@code POST /api/v1/team1/dokumentuebergaben} (E-010), ohne Ereignisrahmen. Einen Vorgang bei Team 1
 * gibt es bei der ersten Uebergabe meist noch nicht; Team 1 legt ihn erst an, wenn das Dokument eine
 * neue Rechnung ist.
 *
 * @param dokumentId        Kennung des Dokuments, z. B. DK-0001
 * @param pflegehaushaltId  Pflegehaushalt, zu dem das Dokument gehoert, z. B. PH-0001
 * @param herkunft          Absender: TEAM2 oder TEAM3
 * @param bezeichnung       z. B. "Liefernachweis"
 * @param bezugVorgangId    Vorgang bei Team 1, falls der Sender ihn kennt (z. B. ein Nachweis, den
 *                          Team 1 angefordert hat), sonst leer
 * @param absenderVorgangId Vorgang des Senders, z. B. VG-T3-0042 (stand frueher als vorgangId im
 *                          Ereignisrahmen); leer, wenn es keinen gibt
 */
// KI-GENERIERT ENDE (Claude, Anthropic)
public record DokumentUebergabe(
        // KI-GENERIERT START (Claude, Anthropic)
        @NotBlank
        // KI-GENERIERT ENDE (Claude, Anthropic)
        String dokumentId,
        // KI-GENERIERT START (Claude, Anthropic)
        @NotBlank
        // KI-GENERIERT ENDE (Claude, Anthropic)
        String pflegehaushaltId,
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
        String absenderVorgangId,
        String dateiname
) {
}
// EIGENER CODE ENDE (@Johannes-01)
