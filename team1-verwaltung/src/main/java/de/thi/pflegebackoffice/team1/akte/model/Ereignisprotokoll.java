/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude, Anthropic)
 * Eigener Code (@Johannes-01): Klassenstruktur und Felder, markiert mit EIGENER CODE
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.akte.model;

import com.fasterxml.jackson.core.JsonProcessingException;
import de.thi.pflegebackoffice.shared.nachricht.Ereignis;
import de.thi.pflegebackoffice.shared.nachricht.Ereignistyp;
import de.thi.pflegebackoffice.shared.nachricht.NachrichtenFormate;
import io.quarkus.panache.common.Sort;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.List;

/**
 * Jedes empfangene oder gesendete Ereignis. Daraus ergibt sich auch der Verlauf eines Vorgangs.
 * IDs stehen als Text drin, ohne Fremdschluessel, weil ein Ereignis vor seinem Vorgang ankommen kann.
 * Ueber die ereignisId erkennen wir doppelt zugestellte Ereignisse.
 */
@Entity
@Table(name = "akte_ereignis")
// EIGENER CODE START (@Johannes-01)
public class Ereignisprotokoll extends AkteEntitaet {
// EIGENER CODE ENDE (@Johannes-01)

    @Column(nullable = false, unique = true, length = 64)
    // EIGENER CODE START (@Johannes-01)
    public String ereignisId;
    // EIGENER CODE ENDE (@Johannes-01)

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 60)
    // EIGENER CODE START (@Johannes-01)
    public Ereignistyp ereignistyp;
    // EIGENER CODE ENDE (@Johannes-01)

    @Column(nullable = false)
    // EIGENER CODE START (@Johannes-01)
    public Instant zeitpunkt;
    // EIGENER CODE ENDE (@Johannes-01)

    @Column(nullable = false, length = 60)
    // EIGENER CODE START (@Johannes-01)
    public String quelle;
    // EIGENER CODE ENDE (@Johannes-01)

    @Column(nullable = false, length = 64)
    // EIGENER CODE START (@Johannes-01)
    public String pflegehaushaltId;
    // EIGENER CODE ENDE (@Johannes-01)

    /** Leer bei Ereignissen zu einem Dokument, das noch keinem Vorgang zugeordnet ist. */
    @Column(length = 64)
    // EIGENER CODE START (@Johannes-01)
    public String vorgangId;
    // EIGENER CODE ENDE (@Johannes-01)

    @Column(length = 64)
    // EIGENER CODE START (@Johannes-01)
    public String korrelationsId;
    // EIGENER CODE ENDE (@Johannes-01)

    @Column(nullable = false, length = 10)
    // EIGENER CODE START (@Johannes-01)
    public String schemaVersion;
    // EIGENER CODE ENDE (@Johannes-01)

    @Column(columnDefinition = "TEXT")
    // EIGENER CODE START (@Johannes-01)
    public String nutzdatenJson;
    // EIGENER CODE ENDE (@Johannes-01)

    @Column(nullable = false)
    // EIGENER CODE START (@Johannes-01)
    public Instant empfangenAm = Instant.now();
    // EIGENER CODE ENDE (@Johannes-01)

    /** Uebernimmt alle Felder des Ereignisrahmens; Nutzdaten werden als JSON gespeichert. */
    public static Ereignisprotokoll ausEreignis(Ereignis<?> e) {
        Ereignisprotokoll p = new Ereignisprotokoll();
        p.ereignisId = e.ereignisId();
        p.ereignistyp = e.ereignistyp();
        p.zeitpunkt = e.zeitpunkt();
        p.quelle = e.quelle();
        p.pflegehaushaltId = e.pflegehaushaltId();
        p.vorgangId = e.vorgangId();
        p.korrelationsId = e.korrelationsId();
        p.schemaVersion = e.schemaVersion();
        try {
            p.nutzdatenJson = NachrichtenFormate.JSON_MAPPER.writeValueAsString(e.nutzdaten());
        } catch (JsonProcessingException ex) {
            throw new IllegalArgumentException("Nutzdaten nicht als JSON darstellbar: " + e.ereignisId(), ex);
        }
        return p;
    }

    /** true, wenn ein Ereignis mit dieser ID schon gespeichert ist (doppelte Zustellung). */
    public static boolean istBekannt(String ereignisId) {
        return count("ereignisId", ereignisId) > 0;
    }

    /** Vorgangsverlauf in zeitlicher Reihenfolge. */
    public static List<Ereignisprotokoll> verlaufFuer(String vorgangId) {
        return list("vorgangId", Sort.by("zeitpunkt"), vorgangId);
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
