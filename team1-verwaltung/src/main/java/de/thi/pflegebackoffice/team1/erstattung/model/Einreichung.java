/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude, Anthropic)
 * Eigener Code (@Johannes-01): Klassenstruktur und Felder, markiert mit EIGENER CODE
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.erstattung.model;

import de.thi.pflegebackoffice.team1.akte.model.AkteEntitaet;
import de.thi.pflegebackoffice.team1.akte.model.Dokument;
import de.thi.pflegebackoffice.team1.akte.model.Vorgang;
import io.quarkus.panache.common.Sort;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Eine Einreichungsrunde bei der Gegenstelle: Erstversand (runde 1) und jede Nachreichung nach
 * einer Rueckfrage (runde 2, 3, ...). Enthaelt Freigabe durch die Kundin/den Kunden und Versandnachweis.
 */
@Entity
@Table(name = "t1_einreichung",
        uniqueConstraints = @UniqueConstraint(name = "uk_t1_einreichung_runde",
                columnNames = {"vorgang_id", "runde"}))
// EIGENER CODE START (@Johannes-01)
public class Einreichung extends AkteEntitaet {
// EIGENER CODE ENDE (@Johannes-01)

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vorgang_id", nullable = false)
    // EIGENER CODE START (@Johannes-01)
    public Vorgang vorgang;
    // EIGENER CODE ENDE (@Johannes-01)

    /** ab 1 */
    @Column(nullable = false)
    // EIGENER CODE START (@Johannes-01)
    public int runde;
    // EIGENER CODE ENDE (@Johannes-01)

    /** Name als Text; das Gegenstellen-Verzeichnis gehoert Team 3 */
    @Column(length = 200)
    // EIGENER CODE START (@Johannes-01)
    public String gegenstelle;
    // EIGENER CODE ENDE (@Johannes-01)

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    // EIGENER CODE START (@Johannes-01)
    public Uebermittlungsweg uebermittlungsweg;
    // EIGENER CODE ENDE (@Johannes-01)

    @Column(columnDefinition = "TEXT")
    // EIGENER CODE START (@Johannes-01)
    public String kundenZusammenfassung;
    // EIGENER CODE ENDE (@Johannes-01)

    /** Betrag in Cent */
    // EIGENER CODE START (@Johannes-01)
    public Long betragCent;
    // EIGENER CODE ENDE (@Johannes-01)

    @Column(length = 300)
    // EIGENER CODE START (@Johannes-01)
    public String erwarteteFolge;
    // EIGENER CODE ENDE (@Johannes-01)

    @ManyToMany
    @JoinTable(name = "t1_einreichung_anlage",
            joinColumns = @JoinColumn(name = "einreichung_id"),
            inverseJoinColumns = @JoinColumn(name = "dokument_id"))
    // EIGENER CODE START (@Johannes-01)
    public Set<Dokument> anlagen = new HashSet<>();
    // EIGENER CODE ENDE (@Johannes-01)

    /** null bis entschieden */
    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    // EIGENER CODE START (@Johannes-01)
    public Freigabeergebnis freigabe;
    // EIGENER CODE ENDE (@Johannes-01)

    @Column(length = 1000)
    // EIGENER CODE START (@Johannes-01)
    public String freigabeKommentar;

    public Instant freigabeAm;
    // EIGENER CODE ENDE (@Johannes-01)

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    // EIGENER CODE START (@Johannes-01)
    public Versandstatus versandStatus = Versandstatus.NICHT_VERSANDT;
    // EIGENER CODE ENDE (@Johannes-01)

    @Column(length = 64)
    // EIGENER CODE START (@Johannes-01)
    public String nachrichtId;
    // EIGENER CODE ENDE (@Johannes-01)

    @Column(length = 64)
    // EIGENER CODE START (@Johannes-01)
    public String korrelationsId;
    // EIGENER CODE ENDE (@Johannes-01)

    /** = Versandnachweis */
    // EIGENER CODE START (@Johannes-01)
    public Instant versandtAm;
    // EIGENER CODE ENDE (@Johannes-01)

    /** Ruecknahme, wenn die Kundin/der Kunde nach dem Versand abbricht; null = keine Ruecknahme */
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    // EIGENER CODE START (@Johannes-01)
    public Versandstatus ruecknahmeStatus;

    public Instant zurueckgenommenAm;
    // EIGENER CODE ENDE (@Johannes-01)

    public static List<Einreichung> fuerVorgang(Vorgang vorgang) {
        return list("vorgang", Sort.by("runde"), vorgang);
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
