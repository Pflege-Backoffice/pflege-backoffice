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

/** Ein Nachweis, der zu einem Vorgang von Team 1 noch fehlt. */
@Entity
@Table(name = "t1_nachweisbedarf")
// EIGENER CODE START (@Johannes-01)
public class Nachweisbedarf extends AkteEntitaet {
// EIGENER CODE ENDE (@Johannes-01)

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vorgang_id", nullable = false)
    // EIGENER CODE START (@Johannes-01)
    public Vorgang vorgang;
    // EIGENER CODE ENDE (@Johannes-01)

    /** Was fehlt, z. B. "Liefernachweis" */
    @Column(nullable = false, length = 300)
    // EIGENER CODE START (@Johannes-01)
    public String bezeichnung;
    // EIGENER CODE ENDE (@Johannes-01)

    /** Wofuer er gebraucht wird; so steht es auch in der Anforderung an die Kundin/den Kunden */
    @Column(length = 500)
    // EIGENER CODE START (@Johannes-01)
    public String zweck;
    // EIGENER CODE ENDE (@Johannes-01)

    /**
     * Nur ein Nachweis zu dieser Leistungsart zaehlt, z. B. belegt ein Liefernachweis fuer
     * Pflegehilfsmittel keine Verhinderungspflege.
     */
    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    // EIGENER CODE START (@Johannes-01)
    public Leistungsart leistungsart;
    // EIGENER CODE ENDE (@Johannes-01)

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    // EIGENER CODE START (@Johannes-01)
    public Nachweisstatus status = Nachweisstatus.OFFEN;
    // EIGENER CODE ENDE (@Johannes-01)

    /**
     * Bei NICHT_BESCHAFFBAR: warum, z. B. NACHWEIS_NICHT_PASSEND (es kam nur ein Nachweis zu einer
     * anderen Leistungsart) oder der Grund, den die Kundin/der Kunde angegeben hat
     */
    @Column(length = 500)
    // EIGENER CODE START (@Johannes-01)
    public String grund;
    // EIGENER CODE ENDE (@Johannes-01)

    /** null bis vorhanden */
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    // EIGENER CODE START (@Johannes-01)
    public Nachweisquelle quelle;
    // EIGENER CODE ENDE (@Johannes-01)

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nachweis_dokument_id")
    // EIGENER CODE START (@Johannes-01)
    public Dokument nachweisDokument;

    public Instant frist;
    public Instant angefordertAm;
    public Instant erfuelltAm;
    // EIGENER CODE ENDE (@Johannes-01)

    @Column(nullable = false)
    // EIGENER CODE START (@Johannes-01)
    public int erinnerungen;
    // EIGENER CODE ENDE (@Johannes-01)

    public static List<Nachweisbedarf> fuerVorgang(Vorgang vorgang) {
        return list("vorgang", vorgang);
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
