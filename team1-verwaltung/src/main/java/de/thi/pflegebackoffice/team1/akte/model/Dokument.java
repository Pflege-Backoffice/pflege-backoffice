/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude, Anthropic)
 * Eigener Code (@Johannes-01): Klassenstruktur und Felder, markiert mit EIGENER CODE
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.akte.model;

import de.thi.pflegebackoffice.shared.fachmodell.Dokumentart;
import de.thi.pflegebackoffice.shared.fachmodell.Herkunft;
import de.thi.pflegebackoffice.shared.fachmodell.Zuordnungsstatus;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;
import java.util.Optional;

/**
 * Ein eingegangenes Dokument. Wir speichern nur Infos dazu, nicht die Datei selbst.
 * Team 1 prueft und ordnet jedes eingehende Dokument zuerst fuer sich ein (Dokumenteingang), erst
 * eine neue Rechnung eroeffnet einen Vorgang. Wie der Eingang ausgegangen ist, steht direkt hier:
 * {@link #zuordnungsstatus}, {@link #vorgang}, {@link #dokumentart} und {@link #abschlussgrund},
 * siehe docs/geschaeftsmodell.md, Abschnitt 4.1. Vorschlag (OP-006): Eine neue Kopie, z. B. weil das
 * erste Exemplar unlesbar war, behaelt die dokumentId und ersetzt die Datei.
 */
@Entity
@Table(name = "akte_dokument")
// EIGENER CODE START (@Johannes-01)
public class Dokument extends AkteEntitaet {
// EIGENER CODE ENDE (@Johannes-01)

    /** Werte von {@link #erkennungStatus} */
    // EIGENER CODE START (@Johannes-01)
    public static final String ERKENNUNG_VORSCHLAG = "VORSCHLAG";
    public static final String ERKENNUNG_NICHT_MASCHINENLESBAR = "NICHT_MASCHINENLESBAR";
    public static final String ERKENNUNG_DIENST_NICHT_ERREICHBAR = "DIENST_NICHT_ERREICHBAR";
    public static final String ERKENNUNG_FEHLGESCHLAGEN = "FEHLGESCHLAGEN";
    // EIGENER CODE ENDE (@Johannes-01)

    @Column(nullable = false, unique = true, length = 64)
    // EIGENER CODE START (@Johannes-01)
    public String dokumentId;
    // EIGENER CODE ENDE (@Johannes-01)

    /** nullable: bis zur Zuordnung kann der Haushalt fehlen ("Zuordnung klaeren") */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pflegehaushalt_id")
    // EIGENER CODE START (@Johannes-01)
    public Pflegehaushalt pflegehaushalt;
    // EIGENER CODE ENDE (@Johannes-01)

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vorgang_id")
    // EIGENER CODE START (@Johannes-01)
    public Vorgang vorgang;
    // EIGENER CODE ENDE (@Johannes-01)

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    // EIGENER CODE START (@Johannes-01)
    public Herkunft herkunft;
    // EIGENER CODE ENDE (@Johannes-01)

    /** null bis erkannt */
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    // EIGENER CODE START (@Johannes-01)
    public Dokumentart dokumentart;
    // EIGENER CODE ENDE (@Johannes-01)

    /** z. B. "Liefernachweis" */
    @Column(length = 200)
    // EIGENER CODE START (@Johannes-01)
    public String bezeichnung;
    // EIGENER CODE ENDE (@Johannes-01)

    @Column(length = 255)
    // EIGENER CODE START (@Johannes-01)
    public String dateiname;
    // EIGENER CODE ENDE (@Johannes-01)

    @Column(nullable = false)
    // EIGENER CODE START (@Johannes-01)
    public Instant eingangAm = Instant.now();
    // EIGENER CODE ENDE (@Johannes-01)

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    // EIGENER CODE START (@Johannes-01)
    public Zuordnungsstatus zuordnungsstatus = Zuordnungsstatus.OFFEN;
    // EIGENER CODE ENDE (@Johannes-01)

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dublette_von_id")
    // EIGENER CODE START (@Johannes-01)
    public Dokument dubletteVon;
    // EIGENER CODE ENDE (@Johannes-01)

    /** null = noch nicht geprueft */
    // EIGENER CODE START (@Johannes-01)
    public Boolean lesbar;
    // EIGENER CODE ENDE (@Johannes-01)

    @Column(length = 30)
    // EIGENER CODE START (@Johannes-01)
    public String erkennungStatus;
    // EIGENER CODE ENDE (@Johannes-01)

    /**
     * Warum der Eingang ohne neuen Vorgang endet, als Code, z. B. DOKUMENT_NICHT_LESBAR,
     * DOKUMENTART_UNKLAR, EINGANGSFRIST_UEBERSCHRITTEN. null, wenn daraus ein Vorgang wurde.
     */
    @Column(length = 60)
    // EIGENER CODE START (@Johannes-01)
    public String abschlussgrund;
    // EIGENER CODE ENDE (@Johannes-01)

    @Embedded
    // EIGENER CODE START (@Johannes-01)
    public Dokumentdaten daten = new Dokumentdaten();
    // EIGENER CODE ENDE (@Johannes-01)

    @Version
    // EIGENER CODE START (@Johannes-01)
    public Long version;
    // EIGENER CODE ENDE (@Johannes-01)

    public static Optional<Dokument> findeMitKennung(String dokumentId) {
        return find("dokumentId", dokumentId).firstResultOptional();
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
