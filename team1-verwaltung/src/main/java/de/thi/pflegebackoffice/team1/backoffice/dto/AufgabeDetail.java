/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @irinalozovskaya
 * Hauptautor: KI-generiert (Claude, Anthropic)
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.backoffice.dto;

import java.util.List;

/** Eine Aufgabe mit Formular und (falls vorhanden) zugehoerigem Vorgang. */
public record AufgabeDetail(AufgabeKurz aufgabe, List<AufgabeFeld> felder, BackofficeVorgang vorgang) {
}
// KI-GENERIERT ENDE (Claude, Anthropic)
