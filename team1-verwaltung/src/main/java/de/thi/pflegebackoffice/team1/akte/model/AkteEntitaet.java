/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude, Anthropic)
 * Eigener Code (@Johannes-01): Klassenstruktur und Felder, markiert mit EIGENER CODE
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.akte.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

import java.time.Instant;

/**
 * Basis fuer alle Tabellen von Team 1: technische {@code id} plus erstellt/geaendert-Zeitstempel.
 * Intern verweisen Tabellen ueber {@code id}, nach aussen nutzen wir nur lesbare IDs wie VG-T1-0001.
 */
@MappedSuperclass
// EIGENER CODE START (@Johannes-01)
public abstract class AkteEntitaet extends PanacheEntity {
// EIGENER CODE ENDE (@Johannes-01)

    @Column(nullable = false, updatable = false)
    // EIGENER CODE START (@Johannes-01)
    public Instant erstelltAm;
    // EIGENER CODE ENDE (@Johannes-01)

    @Column(nullable = false)
    // EIGENER CODE START (@Johannes-01)
    public Instant geaendertAm;
    // EIGENER CODE ENDE (@Johannes-01)

    @PrePersist
    @PreUpdate
    void zeitstempelSetzen() {
        Instant jetzt = Instant.now();
        if (erstelltAm == null) {
            erstelltAm = jetzt;
        }
        geaendertAm = jetzt;
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
