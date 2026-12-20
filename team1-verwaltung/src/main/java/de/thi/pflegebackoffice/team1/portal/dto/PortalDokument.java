/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @irinalozovskaya
 * Hauptautor: KI-generiert (Claude, Anthropic)
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.portal.dto;

import java.time.Instant;

/** Ein Dokument eines Vorgangs, wie es der Kunde sieht. */
public record PortalDokument(
        String dokumentId,
        String dokumentart,
        String bezeichnung,
        String dateiname,
        Instant eingangAm) {
}
// KI-GENERIERT ENDE (Claude, Anthropic)
