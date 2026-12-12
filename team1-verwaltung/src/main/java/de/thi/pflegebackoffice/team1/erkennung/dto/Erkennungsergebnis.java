/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Jackson085
 * Hauptautor: @Jackson085 mit Co-Autor Claude Code (Anthropic)
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.erkennung.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Queue team1.erkennungsergebnis (E-T1-020). Dokumentdaten nur bei VORSCHLAG. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record Erkennungsergebnis(String dokumentId, String erkennungStatus, String absender, String datum,
                                 Long betragCent, String zeitraum, String dokumentart, String bezugsperson,
                                 String leistungsart, Boolean nachweisBeigefuegt, String erkennungHinweis) {

    public static Erkennungsergebnis ohneDaten(String dokumentId, String erkennungStatus, String hinweis) {
        return new Erkennungsergebnis(dokumentId, erkennungStatus, null, null, null, null, null, null, null,
                null, hinweis);
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
