/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.eingang.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Nutzdaten von UNTERLAGEN_NICHT_VORHANDEN: Der Kunde meldet, dass er angeforderte Unterlagen nicht hat.
 * Welche Anforderung gemeint ist, sagt {@code dokumentId} (neue Kopie im Dokumenteingang) oder
 * {@code bezugVorgangId} (Anforderung in einem Vorgang).
 */
public record UnterlagenNichtVorhandenDaten(
        @Schema(description = "Dokument, zu dem eine neue Kopie angefordert wurde", example = "DK-0001")
        @Pattern(regexp = "DK-\\d{4,}") String dokumentId,
        @Schema(description = "Vorgang, in dem Unterlagen angefordert wurden", example = "VG-T1-0001")
        @Size(max = 100) String bezugVorgangId,
        @Schema(description = "Begruendung des Kunden (Freitext)", example = "Original nicht mehr vorhanden")
        @Size(max = 1000) String grund) {

    @JsonIgnore
    @AssertTrue(message = "dokumentId oder bezugVorgangId ist Pflicht")
    public boolean isAnforderungBenannt() {
        return (dokumentId != null && !dokumentId.isBlank()) || (bezugVorgangId != null && !bezugVorgangId.isBlank());
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
