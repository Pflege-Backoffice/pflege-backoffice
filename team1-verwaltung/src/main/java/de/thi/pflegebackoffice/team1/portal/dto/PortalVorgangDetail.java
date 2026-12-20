/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @irinalozovskaya
 * Hauptautor: KI-generiert (Claude, Anthropic)
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.portal.dto;

import java.util.List;

/**
 * Ein Vorgang mit seinen Dokumenten, dem offenen Nachweis (oder null) und, wenn er abgeschlossen ist,
 * dem Ergebnis (oder null) fuer die Detailseite.
 */
public record PortalVorgangDetail(
        PortalVorgang vorgang,
        List<PortalDokument> dokumente,
        PortalNachweis offenerNachweis,
        PortalErgebnis ergebnis) {
}
// KI-GENERIERT ENDE (Claude, Anthropic)
