/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude, Anthropic)
 * Eigener Code (@Johannes-01): Klassenstruktur und Felder, markiert mit EIGENER CODE
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.einreichung.model;

import de.thi.pflegebackoffice.team1.akte.model.AkteEntitaet;
import de.thi.pflegebackoffice.team1.akte.model.Dokument;
import io.quarkus.panache.common.Sort;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.List;

/** Antwort der Gegenstelle auf eine Einreichung. */
@Entity
@Table(name = "t1_rueckmeldung")
// EIGENER CODE START (@Johannes-01)
public class Rueckmeldung extends AkteEntitaet {
// EIGENER CODE ENDE (@Johannes-01)

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "einreichung_id", nullable = false)
    // EIGENER CODE START (@Johannes-01)
    public Einreichung einreichung;
    // EIGENER CODE ENDE (@Johannes-01)

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    // EIGENER CODE START (@Johannes-01)
    public Antworttyp antwortTyp;
    // EIGENER CODE ENDE (@Johannes-01)

    @Column(nullable = false)
    // EIGENER CODE START (@Johannes-01)
    public Instant eingangAm = Instant.now();
    // EIGENER CODE ENDE (@Johannes-01)

    /** Bezug auf die Anfrage */
    @Column(length = 64)
    // EIGENER CODE START (@Johannes-01)
    public String korrelationsId;
    // EIGENER CODE ENDE (@Johannes-01)

    /** Was die Kasse geschrieben hat, z. B. ihre Rueckfrage; Team 1 gibt es an die Kundin/den Kunden weiter */
    @Column(length = 2000)
    // EIGENER CODE START (@Johannes-01)
    public String text;
    // EIGENER CODE ENDE (@Johannes-01)

    /** null bis entschieden */
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    // EIGENER CODE START (@Johannes-01)
    public Rueckmeldungsfolge folge;
    // EIGENER CODE ENDE (@Johannes-01)

    @Column(nullable = false)
    // EIGENER CODE START (@Johannes-01)
    public int nachfassAnzahl;
    // EIGENER CODE ENDE (@Johannes-01)

    @Column(length = 2000)
    // EIGENER CODE START (@Johannes-01)
    public String klaerungNotiz;
    // EIGENER CODE ENDE (@Johannes-01)

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "antwort_dokument_id")
    // EIGENER CODE START (@Johannes-01)
    public Dokument antwortDokument;
    // EIGENER CODE ENDE (@Johannes-01)

    public static List<Rueckmeldung> fuerEinreichung(Einreichung einreichung) {
        return list("einreichung", Sort.by("eingangAm"), einreichung);
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
