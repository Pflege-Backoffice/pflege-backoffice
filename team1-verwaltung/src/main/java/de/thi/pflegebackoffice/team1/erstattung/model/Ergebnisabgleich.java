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
import de.thi.pflegebackoffice.team1.akte.model.Vorgang;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.util.Optional;

/**
 * Vergleicht, was wir als Erstattung erwartet haben, mit dem, was wirklich kam.
 * Eigene Tabelle, weil es Erstattungen mit Betrag nur bei Team 1 gibt.
 * Haengt am Vorgang, nicht am Ergebnis: Team 1 gleicht die Antwort der Kasse ab, bevor der Vorgang
 * geschlossen wird. Das Ergebnis (mit Endzustand) entsteht erst beim Schliessen.
 */
@Entity
@Table(name = "t1_ergebnisabgleich")
// EIGENER CODE START (@Johannes-01)
public class Ergebnisabgleich extends AkteEntitaet {
// EIGENER CODE ENDE (@Johannes-01)

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vorgang_id", nullable = false, unique = true)
    // EIGENER CODE START (@Johannes-01)
    public Vorgang vorgang;
    // EIGENER CODE ENDE (@Johannes-01)

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    // EIGENER CODE START (@Johannes-01)
    public Ergebnisart erwartetesErgebnis;
    // EIGENER CODE ENDE (@Johannes-01)

    /** Betrag in Cent */
    // EIGENER CODE START (@Johannes-01)
    public Long erwarteterBetragCent;
    // EIGENER CODE ENDE (@Johannes-01)

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    // EIGENER CODE START (@Johannes-01)
    public Ergebnisart tatsaechlichesErgebnis;
    // EIGENER CODE ENDE (@Johannes-01)

    /** Betrag in Cent */
    // EIGENER CODE START (@Johannes-01)
    public Long betragErstattetCent;
    // EIGENER CODE ENDE (@Johannes-01)

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    // EIGENER CODE START (@Johannes-01)
    public Abgleichstatus abgleichStatus;
    // EIGENER CODE ENDE (@Johannes-01)

    @Column(length = 1000)
    // EIGENER CODE START (@Johannes-01)
    public String abweichungsText;
    // EIGENER CODE ENDE (@Johannes-01)

    public static Optional<Ergebnisabgleich> fuerVorgang(Vorgang vorgang) {
        return find("vorgang", vorgang).firstResultOptional();
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
