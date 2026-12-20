/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @irinalozovskaya
 * Hauptautor: KI-generiert (Claude, Anthropic)
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.backoffice.dto;

import java.util.List;

/** Vorgang mit Dokumenten, Nachweisen und offenen Aufgaben. */
public record BackofficeVorgangDetail(
        BackofficeVorgang vorgang,
        List<BackofficeDokument> dokumente,
        List<BackofficeNachweis> nachweise,
        List<AufgabeKurz> aufgaben) {
}
// KI-GENERIERT ENDE (Claude, Anthropic)
