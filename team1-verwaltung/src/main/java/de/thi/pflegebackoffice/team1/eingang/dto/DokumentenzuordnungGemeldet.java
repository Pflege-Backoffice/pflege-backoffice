/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – aus EingangNachrichten als eigene Datei
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.eingang.dto;

/**
 * Nutzdaten von DOKUMENTENZUORDNUNG_GEMELDET (Vorschlag, OP-011).
 *
 * @param vorgangId Team-1-Vorgang, dem das Dokument angehaengt wurde, sonst {@code null}
 */
public record DokumentenzuordnungGemeldet(String dokumentId, String herkunft, String eingangErgebnis,
                                          String zuordnungsstatus, String abschlussgrund,
                                          String bezugVorgangId, String vorgangId, String uebergebenAn) {
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
