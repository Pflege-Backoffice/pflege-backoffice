/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude, Anthropic)
 * Eigener Code (@Johannes-01): Felder, markiert mit EIGENER CODE
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.akte;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.time.LocalDate;

/** Was im Dokument steht (Absender, Datum, Betrag, ...), erkannt oder von Hand eingetragen. */
@Embeddable
public class Dokumentdaten {

    @Column(length = 200)
    // EIGENER CODE START (@Johannes-01)
    public String absender;

    public LocalDate dokumentdatum;
    // EIGENER CODE ENDE (@Johannes-01)

    /** Betrag in Cent */
    // EIGENER CODE START (@Johannes-01)
    public Long betragCent;
    // EIGENER CODE ENDE (@Johannes-01)

    /** wie im Formular, z. B. "01.11.2026-15.11.2026" */
    @Column(length = 100)
    // EIGENER CODE START (@Johannes-01)
    public String zeitraum;
    // EIGENER CODE ENDE (@Johannes-01)

    @Column(length = 200)
    // EIGENER CODE START (@Johannes-01)
    public String bezugsperson;
    // EIGENER CODE ENDE (@Johannes-01)

    /** Team-1-Projektannahme: BPMN-Wert der Leistungsart, z. B. "verhinderungspflege" */
    @Column(length = 40)
    // EIGENER CODE START (@Johannes-01)
    public String leistungsart;
    // EIGENER CODE ENDE (@Johannes-01)
}
// KI-GENERIERT ENDE (Claude, Anthropic)
