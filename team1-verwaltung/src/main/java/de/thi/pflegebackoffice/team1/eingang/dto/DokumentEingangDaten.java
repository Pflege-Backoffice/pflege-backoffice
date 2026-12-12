/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: Hendran Rajvela Manimaran
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 * Geaendert: @Johannes-01 (KI-generiert, Claude Code) – Feld dateiname
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.eingang.dto;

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
 * @param dateiname  Name der hochgeladenen Datei (optional)
 */
public record DokumentEingangDaten(
        @Schema(description = "Kennung des eingegangenen Dokuments", example = "DK-0001")
        // KI-GENERIERT START (Claude Code, Anthropic) – @Johannes-01: Muster der Dokumentkennung
        @Pattern(regexp = "DK-\\d{4,}")
        // KI-GENERIERT ENDE (Claude Code, Anthropic)
        @NotBlank @Size(max = 100) String dokumentId,
        @Schema(description = "Eingangsweg des Dokuments; ohne Angabe gilt Upload",
                example = "Upload", enumeration = {"Upload", "Erfassung"})
        @Pattern(regexp = "Upload|Erfassung") String herkunft,
        // KI-GENERIERT START (Claude Code, Anthropic) – @Johannes-01
        @Schema(description = "Name der hochgeladenen Datei", example = "rechnung-november.pdf")
        @Size(max = 255) String dateiname
        // KI-GENERIERT ENDE (Claude Code, Anthropic)
) {
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
