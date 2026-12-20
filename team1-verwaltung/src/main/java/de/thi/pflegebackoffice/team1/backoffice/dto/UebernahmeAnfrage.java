/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @irinalozovskaya
 * Hauptautor: KI-generiert (Claude, Anthropic)
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.backoffice.dto;

import jakarta.validation.constraints.NotBlank;

/** Wer die Aufgabe uebernimmt (bis zur Anmeldung ein frei gewaehlter Name). */
public record UebernahmeAnfrage(@NotBlank String bearbeiter) {
}
// KI-GENERIERT ENDE (Claude, Anthropic)
