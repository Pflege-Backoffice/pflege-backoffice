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
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Optional;

/**
 * Ein gestarteter Hauptprozess in der Engine. Er gehoert entweder zu einem Vorgang (bei Team 1 z. B.
 * die Erstattung) oder zu einem Dokument: Team 1 startet fuer jedes eingehende Dokument einen eigenen
 * Prozess, der es prueft und zuordnet (Dokumenteingang). Dabei gibt es noch keinen Vorgang.
 * Genau eins von beiden ist gesetzt. Unterprozesse speichern wir hier nicht, die holt die
 * Uebersicht direkt aus der Engine.
 */
@Entity
@Table(name = "akte_prozessinstanz")
// EIGENER CODE START (@Johannes-01)
public class Prozessinstanz extends AkteEntitaet {
// EIGENER CODE ENDE (@Johannes-01)

    /** z. B. PI-T1-0001-01 oder PI-DK-0001-01, siehe Kennungen */
    @Column(nullable = false, unique = true, length = 64)
    // EIGENER CODE START (@Johannes-01)
    public String prozessinstanzId;
    // EIGENER CODE ENDE (@Johannes-01)

    /** null beim Dokumenteingang */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vorgang_id")
    // EIGENER CODE START (@Johannes-01)
    public Vorgang vorgang;
    // EIGENER CODE ENDE (@Johannes-01)

    /** nur beim Dokumenteingang, sonst null */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dokument_id")
    // EIGENER CODE START (@Johannes-01)
    public Dokument dokument;
    // EIGENER CODE ENDE (@Johannes-01)

    /** ID der Instanz in CIB seven */
    @Column(length = 64)
    // EIGENER CODE START (@Johannes-01)
    public String engineInstanzId;
    // EIGENER CODE ENDE (@Johannes-01)

    /** z. B. T1_RechnungErstattung */
    @Column(nullable = false, length = 100)
    // EIGENER CODE START (@Johannes-01)
    public String prozessdefinitionKey;
    // EIGENER CODE ENDE (@Johannes-01)

    @Column(nullable = false)
    // EIGENER CODE START (@Johannes-01)
    public Instant gestartetAm = Instant.now();

    public Instant beendetAm;
    // EIGENER CODE ENDE (@Johannes-01)

    @PrePersist
    @PreUpdate
    void bezugPruefen() {
        if ((vorgang == null) == (dokument == null)) {
            throw new IllegalStateException("Prozessinstanz " + prozessinstanzId
                    + " braucht genau einen Bezug: Vorgang oder Dokument");
        }
    }

    /** Anzahl der Instanzen eines Vorgangs, z. B. fuer die laufende Nummer der naechsten Instanz. */
    public static long anzahlFuer(Vorgang vorgang) {
        return count("vorgang", vorgang);
    }

    /** Anzahl der Eingangsinstanzen eines Dokuments. */
    public static long anzahlFuer(Dokument dokument) {
        return count("dokument", dokument);
    }

    public static Optional<Prozessinstanz> findeMitKennung(String prozessinstanzId) {
        return find("prozessinstanzId", prozessinstanzId).firstResultOptional();
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
