/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – aus eingang/ nach akte/ verschoben (Fachlichkeit Akte)
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Fachlichkeit aus den DPE-Modellen ergaenzt
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.anforderung.dto;

/** T1_InformationAnfordern, "Anforderung ... erzeugen". */
public record AnforderungAnfrage(String vorgangId, String pflegehaushaltId, String dokumentId,
                                 String fehlendeInfo, String anforderungZweck, String anforderungFrist,
                                 Integer maxInfoErinnerungen) {
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
