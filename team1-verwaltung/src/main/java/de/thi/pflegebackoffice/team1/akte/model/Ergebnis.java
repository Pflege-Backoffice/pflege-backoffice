/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude, Anthropic)
 * Eigener Code (@Johannes-01): Klassenstruktur und Felder, markiert mit EIGENER CODE
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.akte.model;

import de.thi.pflegebackoffice.shared.fachmodell.Vorgangszustand;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Optional;

/**
 * Wie ein Vorgang ausgegangen ist. Hoechstens eins pro Vorgang, fuer alle Teams gleich.
 * Team-spezifisches (z. B. der Betrag bei Team 1) liegt in eigenen Tabellen.
 */
@Entity
@Table(name = "akte_ergebnis")
// EIGENER CODE START (@Johannes-01)
public class Ergebnis extends AkteEntitaet {
// EIGENER CODE ENDE (@Johannes-01)

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vorgang_id", nullable = false, unique = true)
    // EIGENER CODE START (@Johannes-01)
    public Vorgang vorgang;
    // EIGENER CODE ENDE (@Johannes-01)

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    // EIGENER CODE START (@Johannes-01)
    public Vorgangszustand endzustand;
    // EIGENER CODE ENDE (@Johannes-01)

    @Column(length = 60)
    // EIGENER CODE START (@Johannes-01)
    public String abschlussgrund;
    // EIGENER CODE ENDE (@Johannes-01)

    /** Text fuer die Kundin/den Kunden in Alltagssprache, ohne interne Codes */
    @Column(length = 2000)
    // EIGENER CODE START (@Johannes-01)
    public String ergebnisText;
    // EIGENER CODE ENDE (@Johannes-01)

    @Column(length = 500)
    // EIGENER CODE START (@Johannes-01)
    public String nutzen;
    // EIGENER CODE ENDE (@Johannes-01)

    @Column(nullable = false)
    // EIGENER CODE START (@Johannes-01)
    public Instant festgestelltAm = Instant.now();
    // EIGENER CODE ENDE (@Johannes-01)

    /** nur bei UEBERGEBEN */
    @Column(length = 100)
    // EIGENER CODE START (@Johannes-01)
    public String uebergebenAn;
    // EIGENER CODE ENDE (@Johannes-01)

    /** nur bei UEBERGEBEN */
    // EIGENER CODE START (@Johannes-01)
    public Instant uebergabeZeitpunkt;
    // EIGENER CODE ENDE (@Johannes-01)

    @PrePersist
    @PreUpdate
    void endzustandPruefen() {
        if (endzustand == null || !endzustand.istEndzustand()) {
            throw new IllegalStateException("Ergebnis braucht einen Endzustand, nicht " + endzustand);
        }
    }

    public static Optional<Ergebnis> fuerVorgang(Vorgang vorgang) {
        return find("vorgang", vorgang).firstResultOptional();
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
