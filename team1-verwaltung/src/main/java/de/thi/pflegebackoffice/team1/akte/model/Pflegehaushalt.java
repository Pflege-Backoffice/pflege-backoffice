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
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Ein Pflegehaushalt, z. B. PH-0001 "Haushalt Bergmann".
 * Bewusst ohne Pflegegrad und Gesundheitsdaten: Team 1 braucht sie nicht.
 */
@Entity
@Table(name = "akte_pflegehaushalt")
// EIGENER CODE START (@Johannes-01)
public class Pflegehaushalt extends AkteEntitaet {
// EIGENER CODE ENDE (@Johannes-01)

    @Column(nullable = false, unique = true, length = 64)
    // EIGENER CODE START (@Johannes-01)
    public String pflegehaushaltId;
    // EIGENER CODE ENDE (@Johannes-01)

    @Column(nullable = false, length = 200)
    // EIGENER CODE START (@Johannes-01)
    public String bezeichnung;
    // EIGENER CODE ENDE (@Johannes-01)

    /** Name der zustaendigen Pflegekasse */
    @Column(length = 200)
    // EIGENER CODE START (@Johannes-01)
    public String pflegekasse;
    // EIGENER CODE ENDE (@Johannes-01)

    @OneToMany(mappedBy = "pflegehaushalt", cascade = CascadeType.ALL, orphanRemoval = true)
    // EIGENER CODE START (@Johannes-01)
    public List<Person> personen = new ArrayList<>();
    // EIGENER CODE ENDE (@Johannes-01)

    public Person personHinzufuegen(String anzeigename, Personenrolle rolle) {
        Person p = new Person();
        p.pflegehaushalt = this;
        p.anzeigename = anzeigename;
        p.rolle = rolle;
        personen.add(p);
        return p;
    }

    public static Optional<Pflegehaushalt> findeMitKennung(String pflegehaushaltId) {
        return find("pflegehaushaltId", pflegehaushaltId).firstResultOptional();
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
