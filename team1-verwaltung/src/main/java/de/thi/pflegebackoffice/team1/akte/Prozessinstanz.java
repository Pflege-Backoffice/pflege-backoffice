/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude, Anthropic)
 * Eigener Code (@Johannes-01): Klassenstruktur und Felder, markiert mit EIGENER CODE
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.akte;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Optional;

/**
 * Ein gestarteter BPMN-Prozess zu einem Vorgang. Unterprozesse speichern wir hier nicht,
 * die holt die Uebersicht direkt aus der Engine.
 */
@Entity
@Table(name = "akte_prozessinstanz")
// EIGENER CODE START (@Johannes-01)
public class Prozessinstanz extends AkteEntitaet {
// EIGENER CODE ENDE (@Johannes-01)

    /** z. B. PI-T1-0001-01, siehe Kennungen.prozessinstanzId */
    @Column(nullable = false, unique = true, length = 64)
    // EIGENER CODE START (@Johannes-01)
    public String prozessinstanzId;
    // EIGENER CODE ENDE (@Johannes-01)

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vorgang_id", nullable = false)
    // EIGENER CODE START (@Johannes-01)
    public Vorgang vorgang;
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

    /** Anzahl der Instanzen eines Vorgangs, z. B. fuer die laufende Nummer der naechsten Instanz. */
    public static long anzahlFuer(Vorgang vorgang) {
        return count("vorgang", vorgang);
    }

    public static Optional<Prozessinstanz> findeMitKennung(String prozessinstanzId) {
        return find("prozessinstanzId", prozessinstanzId).firstResultOptional();
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
