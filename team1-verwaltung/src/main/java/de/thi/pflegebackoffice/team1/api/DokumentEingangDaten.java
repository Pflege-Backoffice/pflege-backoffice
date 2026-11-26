/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: Hendran Rajvela Manimaran
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Nutzdaten der Nachricht DokumentEingegangen (Upload im Kundenportal oder Erfassung im Posteingang).
 * Aufbau nach Vorlage HelloStartDaten.
 *
 * @param dokumentId Kennung des eingegangenen Dokuments (Pflichtfeld)
 * @param herkunft   Upload oder Erfassung; fehlt der Wert, setzt der Prozess "Upload"
 */
public record DokumentEingangDaten(
        @Schema(description = "Kennung des eingegangenen Dokuments", example = "DK-0001")
        @NotBlank @Size(max = 100) String dokumentId,
        @Schema(description = "Eingangsweg des Dokuments; ohne Angabe gilt Upload",
                example = "Upload", enumeration = {"Upload", "Erfassung"})
        @Pattern(regexp = "Upload|Erfassung") String herkunft) {
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
