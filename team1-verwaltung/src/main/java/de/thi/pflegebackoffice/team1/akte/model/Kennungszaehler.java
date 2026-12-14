/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude, Anthropic)
 * Eigener Code (@Johannes-01): Klassenstruktur und Felder, markiert mit EIGENER CODE
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.akte.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/** Merkt sich die letzte vergebene Nummer je Praefix (VG-T1, DK, PH). Nur ueber KennungsService benutzen. */
@Entity
@Table(name = "akte_kennungszaehler")
// EIGENER CODE START (@Johannes-01)
public class Kennungszaehler extends AkteEntitaet {
// EIGENER CODE ENDE (@Johannes-01)

    @Column(nullable = false, unique = true, length = 20)
    // EIGENER CODE START (@Johannes-01)
    public String praefix;
    // EIGENER CODE ENDE (@Johannes-01)

    @Column(nullable = false)
    // EIGENER CODE START (@Johannes-01)
    public long letzterWert;
    // EIGENER CODE ENDE (@Johannes-01)
}
// KI-GENERIERT ENDE (Claude, Anthropic)
