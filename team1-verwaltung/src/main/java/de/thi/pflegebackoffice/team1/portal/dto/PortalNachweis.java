/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @irinalozovskaya
 * Hauptautor: KI-generiert (Claude, Anthropic)
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.portal.dto;

import java.time.Instant;

/**
 * Ein Nachweis, den der Kunde noch nachreichen soll. eingereichtDokumentId ist gesetzt, wenn der Kunde
 * schon ein Dokument dazu hochgeladen hat, das noch geprueft wird; sonst null.
 */
public record PortalNachweis(
        String bezeichnung,
        String zweck,
        String status,
        Instant frist,
        String eingereichtDokumentId) {
}
// KI-GENERIERT ENDE (Claude, Anthropic)
