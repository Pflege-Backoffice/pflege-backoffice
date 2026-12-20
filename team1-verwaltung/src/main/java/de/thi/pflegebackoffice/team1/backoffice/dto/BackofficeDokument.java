/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @irinalozovskaya
 * Hauptautor: KI-generiert (Claude, Anthropic)
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.backoffice.dto;

import java.time.Instant;

/** Ein Dokument eines Vorgangs. */
public record BackofficeDokument(
        String dokumentId,
        String dokumentart,
        String absender,
        String bezeichnung,
        String zuordnungsstatus,
        Instant eingangAm) {
}
// KI-GENERIERT ENDE (Claude, Anthropic)
