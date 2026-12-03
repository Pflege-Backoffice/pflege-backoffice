/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: @Johannes-01
 * KI-Code (Claude, Anthropic): Javadoc, JPA-Annotationen, markiert mit KI-GENERIERT
 */
// EIGENER CODE START (@Johannes-01)
package de.thi.pflegebackoffice.team1.akte;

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
    /** Team-1-Projektannahme: BPMN-Wert der Leistungsart, z. B. "verhinderungspflege" */
    @Column(length = 40)
    // KI-GENERIERT ENDE (Claude, Anthropic)
    public String leistungsart;
}
// EIGENER CODE ENDE (@Johannes-01)
