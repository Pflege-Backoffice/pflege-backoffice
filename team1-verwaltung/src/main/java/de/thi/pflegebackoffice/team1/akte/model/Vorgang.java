/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude, Anthropic)
 * Eigener Code (@Johannes-01): Klassenstruktur und Felder, markiert mit EIGENER CODE
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Fachlichkeit aus den DPE-Modellen ergaenzt
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – offeneKundenaufgabe 255 Zeichen (Nachweisbezeichnung passte nicht)
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.akte.model;

import de.thi.pflegebackoffice.shared.fachmodell.Prozessbereich;
import de.thi.pflegebackoffice.shared.fachmodell.Vorgangszustand;
import io.quarkus.panache.common.Sort;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Ein Vorgang, egal von welchem Team. Alle liegen in einer Tabelle, damit die Uebersicht einfach ist.
 * Team 1 vergibt VG-T1-nnnn, Team 2 und 3 bringen ihre eigene ID mit.
 */
@Entity
@Table(name = "akte_vorgang")
// EIGENER CODE START (@Johannes-01)
public class Vorgang extends AkteEntitaet {
// EIGENER CODE ENDE (@Johannes-01)

    @Column(nullable = false, unique = true, length = 64)
    // EIGENER CODE START (@Johannes-01)
    public String vorgangId;
    // EIGENER CODE ENDE (@Johannes-01)

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pflegehaushalt_id", nullable = false)
    // EIGENER CODE START (@Johannes-01)
    public Pflegehaushalt pflegehaushalt;
    // EIGENER CODE ENDE (@Johannes-01)

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    // EIGENER CODE START (@Johannes-01)
    public Prozessbereich prozessbereich;
    // EIGENER CODE ENDE (@Johannes-01)

    /** z. B. "Erstattung Verhinderungspflege" */
    @Column(length = 200)
    // EIGENER CODE START (@Johannes-01)
    public String vorgangsart;
    // EIGENER CODE ENDE (@Johannes-01)

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    // EIGENER CODE START (@Johannes-01)
    public Vorgangszustand zustand = Vorgangszustand.NEU;
    // EIGENER CODE ENDE (@Johannes-01)

    @Column(length = 300)
    // EIGENER CODE START (@Johannes-01)
    public String naechsteAktion;
    // EIGENER CODE ENDE (@Johannes-01)

    @Column(length = 100)
    // EIGENER CODE START (@Johannes-01)
    public String naechsteAktionRolle;
    // EIGENER CODE ENDE (@Johannes-01)

    /** "freigabe", "unterlagen" oder leer */
    @Column(length = 255)
    // EIGENER CODE START (@Johannes-01)
    public String offeneKundenaufgabe;
    // EIGENER CODE ENDE (@Johannes-01)

    /** naechste offene Frist */
    // EIGENER CODE START (@Johannes-01)
    public Instant frist;
    // EIGENER CODE ENDE (@Johannes-01)

    /** Vorgang des abgebenden Teams, z. B. VG-T3-0042 */
    @Column(length = 64)
    // EIGENER CODE START (@Johannes-01)
    public String bezugVorgangId;
    // EIGENER CODE ENDE (@Johannes-01)

    @Column(nullable = false)
    // EIGENER CODE START (@Johannes-01)
    public Instant eroeffnetAm = Instant.now();

    public Instant geschlossenAm;
    // EIGENER CODE ENDE (@Johannes-01)

    /** kurzer Code fuer den Grund; bewusst kein Enum, jedes Team hat eigene Gruende */
    @Column(length = 60)
    // EIGENER CODE START (@Johannes-01)
    public String abschlussgrund;
    // EIGENER CODE ENDE (@Johannes-01)

    /** Hinweise an die Sachbearbeitung, z. B. nicht angefordertes Dokument (mehrere mit " | " getrennt) */
    @Column(length = 2000)
    public String hinweis;

    /** optimistisches Sperren: Prozess und Sachbearbeitung koennen parallel schreiben */
    @Version
    // EIGENER CODE START (@Johannes-01)
    public Long version;
    // EIGENER CODE ENDE (@Johannes-01)

    /**
     * Setzt den Zustand. Aus einem Endzustand ist kein Wechsel mehr erlaubt; der Wechsel in einen
     * Endzustand setzt {@link #geschlossenAm}.
     *
     * @throws IllegalStateException wenn der Vorgang schon in einem Endzustand ist
     */
    public void zustandSetzen(Vorgangszustand neu) {
        if (zustand != null && zustand.istEndzustand()) {
            throw new IllegalStateException("Vorgang " + vorgangId + " ist bereits " + zustand
                    + " und kann nicht nach " + neu + " wechseln.");
        }
        zustand = neu;
        if (neu.istEndzustand()) {
            geschlossenAm = Instant.now();
        }
    }

    public static Optional<Vorgang> findeMitKennung(String vorgangId) {
        return find("vorgangId", vorgangId).firstResultOptional();
    }

    public static List<Vorgang> fuerPflegehaushalt(Pflegehaushalt pflegehaushalt) {
        return list("pflegehaushalt", Sort.by("eroeffnetAm"), pflegehaushalt);
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
