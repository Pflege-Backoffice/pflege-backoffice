/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – aus eingang/ nach akte/ verschoben
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Fachlichkeit aus den DPE-Modellen ergaenzt
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Status des fehlenden Nachweises (Vollstaendigkeitsansicht)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.anforderung.service;

import de.thi.pflegebackoffice.shared.fachmodell.Kennungen;
import de.thi.pflegebackoffice.shared.fachmodell.Vorgangszustand;
import de.thi.pflegebackoffice.shared.nachricht.Ereignis;
import de.thi.pflegebackoffice.shared.nachricht.Ereignistyp;
import de.thi.pflegebackoffice.team1.Team1Konstanten;
import de.thi.pflegebackoffice.team1.akte.model.Ereignisprotokoll;
import de.thi.pflegebackoffice.team1.akte.model.Vorgang;
import de.thi.pflegebackoffice.team1.akte.service.AkteSuche;
import de.thi.pflegebackoffice.team1.anforderung.dto.AnforderungAbschlussAnfrage;
import de.thi.pflegebackoffice.team1.anforderung.dto.AnforderungAnfrage;
import de.thi.pflegebackoffice.team1.anforderung.dto.AnforderungAntwort;
import de.thi.pflegebackoffice.team1.nachweis.model.Nachweisbedarf;
import de.thi.pflegebackoffice.team1.nachweis.model.Nachweisstatus;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static de.thi.pflegebackoffice.team1.akte.service.AkteSuche.leer;

/**
 * Fachlogik fuer T1_InformationAnfordern: Anforderung an den Kunden vermerken, erfuellt oder nicht
 * beschaffbar. Gibt es einen Team-1-Vorgang, aendern sich Zustand, offene Kundenaufgabe und Frist; jede
 * Anforderung steht zudem als UNTERLAGEN_FEHLEN im Ereignisprotokoll des Haushalts.
 */
@ApplicationScoped
public class AnforderungService {

    static final String STANDARD_ZWECK = "Wir benoetigen dies, um Ihren Vorgang weiter zu bearbeiten.";

    @Transactional
    public AnforderungAntwort anfordern(AnforderungAnfrage a) {
        String anforderungId = Kennungen.neueKorrelationsId();
        String zweck = leer(a.anforderungZweck()) ? STANDARD_ZWECK : a.anforderungZweck();
        Optional<Vorgang> vorgang = AkteSuche.offenerTeam1Vorgang(a.vorgangId());
        vorgang.ifPresent(v -> {
            v.zustandSetzen(Vorgangszustand.WARTET_AUF_KUNDE);
            v.offeneKundenaufgabe = a.fehlendeInfo();
            v.frist = frist(a.anforderungFrist());
            fehlendeNachweise(v).forEach(n -> {
                n.status = Nachweisstatus.ANGEFORDERT;
                n.frist = v.frist;
            });
        });
        String haushaltId = vorgang.map(v -> v.pflegehaushalt.pflegehaushaltId)
                .orElse(leer(a.pflegehaushaltId()) ? null : a.pflegehaushaltId());
        if (haushaltId != null) {
            Map<String, Object> nutzdaten = new LinkedHashMap<>();
            nutzdaten.put("anforderungId", anforderungId);
            nutzdaten.put("dokumentId", a.dokumentId());
            nutzdaten.put("fehlendeInfo", a.fehlendeInfo());
            nutzdaten.put("zweck", zweck);
            nutzdaten.put("frist", a.anforderungFrist());
            Ereignisprotokoll.ausEreignis(Ereignis.neu(Ereignistyp.UNTERLAGEN_FEHLEN, Team1Konstanten.QUELLE,
                    haushaltId, vorgang.map(v -> v.vorgangId).orElse(null), anforderungId, nutzdaten)).persist();
        }
        return new AnforderungAntwort(anforderungId, Vorgangszustand.WARTET_AUF_KUNDE.name(), zweck,
                a.anforderungFrist(), endFrist(a.anforderungFrist(), a.maxInfoErinnerungen()));
    }

    @Transactional
    public String erfuellt(AnforderungAbschlussAnfrage a) {
        AkteSuche.offenerTeam1Vorgang(a.vorgangId()).ifPresent(v -> {
            v.zustandSetzen(Vorgangszustand.IN_BEARBEITUNG);
            v.offeneKundenaufgabe = null;
            v.frist = null;
        });
        return Vorgangszustand.IN_BEARBEITUNG.name();
    }

    @Transactional
    public String nichtBeschaffbar(AnforderungAbschlussAnfrage a) {
        AkteSuche.offenerTeam1Vorgang(a.vorgangId()).ifPresent(v -> {
            v.zustandSetzen(Vorgangszustand.KLAERUNG_ERFORDERLICH);
            v.offeneKundenaufgabe = null;
            v.naechsteAktion = "Backoffice: Unterlagen nicht beschaffbar - "
                    + (leer(a.grund()) ? "Frist und Erinnerungen ohne Eingang abgelaufen" : "Kunde: " + a.grund());
            fehlendeNachweise(v).forEach(n -> {
                n.status = Nachweisstatus.NICHT_BESCHAFFBAR;
                n.grund = leer(a.grund()) ? "Frist und Erinnerungen ohne Eingang abgelaufen" : a.grund();
            });
        });
        return Vorgangszustand.KLAERUNG_ERFORDERLICH.name();
    }

    // nur ein noch fehlender Nachweis; eine Rueckfrage der Gegenstelle laesst den vorhandenen unberuehrt
    private static List<Nachweisbedarf> fehlendeNachweise(Vorgang v) {
        return Nachweisbedarf.fuerVorgang(v).stream().filter(n -> n.status != Nachweisstatus.VORHANDEN).toList();
    }

    /** Endgueltige Frist: Frist x (Erinnerungen + 1), z. B. P3D und 2 Erinnerungen -> PT216H (9 Tage). */
    static String endFrist(String frist, Integer maxInfoErinnerungen) {
        int erinnerungen = maxInfoErinnerungen == null ? 0 : maxInfoErinnerungen;
        return Duration.parse(frist).multipliedBy(erinnerungen + 1L).toString();
    }

    /** ISO-Dauer wie P3D -> Zeitpunkt; ungueltig oder leer -> keine Frist. */
    private static Instant frist(String dauer) {
        if (leer(dauer)) {
            return null;
        }
        try {
            return Instant.now().plus(Duration.parse(dauer));
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
