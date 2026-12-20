/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @irinalozovskaya
 * Hauptautor: KI-generiert (Claude, Anthropic)
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.backoffice.dto;

import java.time.Instant;

/** Ein Nachweisbedarf eines Vorgangs. */
public record BackofficeNachweis(
        String bezeichnung,
        String zweck,
        String status,
        String quelle,
        String grund,
        String nachweisDokumentId,
        Instant frist) {
}
// KI-GENERIERT ENDE (Claude, Anthropic)
