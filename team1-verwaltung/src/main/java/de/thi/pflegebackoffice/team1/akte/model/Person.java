/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude, Anthropic)
 * Eigener Code (@Johannes-01): Klassenstruktur und Felder, markiert mit EIGENER CODE
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.akte.model;

import de.thi.pflegebackoffice.shared.fachmodell.Personenrolle;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Person im Pflegehaushalt – nur Anzeige und Rolle. Berechtigungen gehoeren Team 2. */
@Entity
@Table(name = "akte_person")
// EIGENER CODE START (@Johannes-01)
public class Person extends AkteEntitaet {
// EIGENER CODE ENDE (@Johannes-01)

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pflegehaushalt_id", nullable = false)
    // EIGENER CODE START (@Johannes-01)
    public Pflegehaushalt pflegehaushalt;
    // EIGENER CODE ENDE (@Johannes-01)

    @Column(nullable = false, length = 200)
    // EIGENER CODE START (@Johannes-01)
    public String anzeigename;
    // EIGENER CODE ENDE (@Johannes-01)

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    // EIGENER CODE START (@Johannes-01)
    public Personenrolle rolle;
    // EIGENER CODE ENDE (@Johannes-01)
}
// KI-GENERIERT ENDE (Claude, Anthropic)
