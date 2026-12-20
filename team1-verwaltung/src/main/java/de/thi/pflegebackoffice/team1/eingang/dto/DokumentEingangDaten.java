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
 * Fehlt die herkunft, setzt der Prozess UPLOAD.
 */
public record DokumentEingangDaten(
        @Schema(description = "Kennung des eingegangenen Dokuments", example = "DK-0001")
        // KI-GENERIERT START (Claude Code, Anthropic) – @Johannes-01: Muster der Dokumentkennung
        @Pattern(regexp = "DK-\\d{4,}")
        // KI-GENERIERT ENDE (Claude Code, Anthropic)
        @NotBlank @Size(max = 100) String dokumentId,
        @Schema(description = "Eingangsweg des Dokuments; ohne Angabe gilt UPLOAD",
                example = "UPLOAD", enumeration = {"UPLOAD", "ERFASSUNG"})
        @Pattern(regexp = "UPLOAD|ERFASSUNG") String herkunft,
        // KI-GENERIERT START (Claude Code, Anthropic) – @Johannes-01
        @Schema(description = "Name der hochgeladenen Datei", example = "rechnung-november.pdf")
        @Size(max = 255) String dateiname,
        // Verantwortlich: @irinalozovskaya
        @Schema(description = "Vorgang, zu dem das Dokument gehoert (z. B. nachgereichter Nachweis); darf fehlen",
                example = "VG-T1-0001")
        @Pattern(regexp = "VG-T1-\\d{4,}") String bezugVorgangId
        // KI-GENERIERT ENDE (Claude Code, Anthropic)
) {
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
