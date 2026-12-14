/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: @Johannes-01
 * KI-Code (Claude, Anthropic): Javadoc, JPA-Annotationen, markiert mit KI-GENERIERT
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 */
// EIGENER CODE START (@Johannes-01)
package de.thi.pflegebackoffice.team1.akte.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.time.LocalDate;

// KI-GENERIERT START (Claude, Anthropic)
/** Was im Dokument steht (Absender, Datum, Betrag, ...), erkannt oder von Hand eingetragen. */
@Embeddable
// KI-GENERIERT ENDE (Claude, Anthropic)
public class Dokumentdaten {

    // KI-GENERIERT START (Claude, Anthropic)
    @Column(length = 200)
    // KI-GENERIERT ENDE (Claude, Anthropic)
    public String absender;

    // KI-GENERIERT START (Claude, Anthropic)
    /** Datum, das auf dem Dokument steht, z. B. Rechnungsdatum (in den Team-1-Prozessen: datum) */
    // KI-GENERIERT ENDE (Claude, Anthropic)
    public LocalDate dokumentdatum;

    // KI-GENERIERT START (Claude, Anthropic)
    /** Betrag in Cent */
    // KI-GENERIERT ENDE (Claude, Anthropic)
    public Long betragCent;

    // KI-GENERIERT START (Claude, Anthropic)
    /** wie im Formular, z. B. "01.11.2026-15.11.2026" */
    @Column(length = 100)
    // KI-GENERIERT ENDE (Claude, Anthropic)
    public String zeitraum;

    // KI-GENERIERT START (Claude, Anthropic)
    @Column(length = 200)
    // KI-GENERIERT ENDE (Claude, Anthropic)
    public String bezugsperson;

    // KI-GENERIERT START (Claude, Anthropic)
    /** Team-1-Projektannahme: Leistungsart als Konstantenname, z. B. "VERHINDERUNGSPFLEGE" */
    @Column(length = 40)
    // KI-GENERIERT ENDE (Claude, Anthropic)
    public String leistungsart;

    // KI-GENERIERT START (Claude, Anthropic)
    /** Liegt der Rechnung der Nachweis gleich bei? null = noch nicht erfasst */
    // KI-GENERIERT ENDE (Claude, Anthropic)
    public Boolean nachweisBeigefuegt;
}
// EIGENER CODE ENDE (@Johannes-01)
