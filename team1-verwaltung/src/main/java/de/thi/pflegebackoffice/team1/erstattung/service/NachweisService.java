/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Jackson085
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.erstattung.service;

import de.thi.pflegebackoffice.shared.fachmodell.Dokumentart;
import de.thi.pflegebackoffice.shared.fachmodell.Vorgangszustand;
import de.thi.pflegebackoffice.shared.fachmodell.Zuordnungsstatus;
import de.thi.pflegebackoffice.shared.fehler.FachlicherFehler;
import de.thi.pflegebackoffice.team1.akte.model.Dokument;
import de.thi.pflegebackoffice.team1.akte.model.Vorgang;
import de.thi.pflegebackoffice.team1.erstattung.dto.NachweisPruefenAnfrage;
import de.thi.pflegebackoffice.team1.erstattung.dto.NachweisPruefenAntwort;
import de.thi.pflegebackoffice.team1.erstattung.model.Leistungsart;
import de.thi.pflegebackoffice.team1.erstattung.model.Nachweisbedarf;
import de.thi.pflegebackoffice.team1.erstattung.model.Nachweisquelle;
import de.thi.pflegebackoffice.team1.erstattung.model.Nachweisstatus;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.time.Instant;
import java.util.Optional;

/**
 * "Nachweis in der Akte pruefen" (Teamauftrag 1, Schritt 5): Ist der Nachweis, den T1_Nachweisbedarf verlangt,
 * vorhanden? Haelt das Ergebnis als Nachweisbedarf am Vorgang fest (Vollstaendigkeitsansicht).
 */
@ApplicationScoped
public class NachweisService {

    @Transactional
    public NachweisPruefenAntwort pruefen(String vorgangId, NachweisPruefenAnfrage a) {
        Vorgang v = Vorgang.findeMitKennung(vorgangId)
                .orElseThrow(() -> FachlicherFehler.nichtGefunden("Vorgang " + vorgangId + " ist nicht in der Akte."));
        Leistungsart leistungsart = Leistungsart.vonWert(a.leistungsart());

        // 1. Nachweisbedarf am Vorgang anlegen (beim erneuten Pruefen nach dem Nachreichen schon da)
        // c#: var bedarf = Nachweisbedarf.FuerVorgang(v).FirstOrDefault() ?? NeuAnlegen(); Java 😠
        Nachweisbedarf bedarf = Nachweisbedarf.fuerVorgang(v).stream().findFirst().orElseGet(() -> {
            Nachweisbedarf neu = new Nachweisbedarf();
            neu.vorgang = v;
            neu.bezeichnung = a.bezeichnung();
            neu.zweck = a.zweck();
            neu.leistungsart = leistungsart;
            neu.persist();
            return neu;
        });

        // 2. Nachweis suchen: der Rechnung beigefuegt, nachgereicht oder schon in der Akte abgelegt
        Dokument rechnung = rechnung(v);
        if (Boolean.TRUE.equals(rechnung.daten.nachweisBeigefuegt)) {
            vorhanden(bedarf, rechnung, Nachweisquelle.BEIGEFUEGT);
        } else {
            nachgereicht(v, leistungsart).ifPresentOrElse(n -> vorhanden(bedarf, n, Nachweisquelle.NACHGEREICHT),
                    () -> ausDerAkte(v, leistungsart).ifPresent(n -> {
                        n.vorgang = v;
                        vorhanden(bedarf, n, Nachweisquelle.AKTE);
                    }));
        }

        // 3. nach der letzten erlaubten Anforderung immer noch nichts Passendes: nicht beschaffbar
        if (bedarf.status == Nachweisstatus.ANGEFORDERT && !a.weitereAnforderungErlaubt()) {
            bedarf.status = Nachweisstatus.NICHT_BESCHAFFBAR;
            bedarf.grund = "NACHWEIS_NICHT_PASSEND";
        }

        // 4. naechste Aktion fuer die Vorgangsuebersicht
        boolean da = bedarf.status == Nachweisstatus.VORHANDEN;
        v.zustandSetzen(Vorgangszustand.IN_BEARBEITUNG);
        v.naechsteAktion = da ? "System: Einreichung vorbereiten" : "Kunde: " + bedarf.bezeichnung + " nachreichen";
        return new NachweisPruefenAntwort(da);
    }

    private static void vorhanden(Nachweisbedarf bedarf, Dokument nachweis, Nachweisquelle quelle) {
        bedarf.status = Nachweisstatus.VORHANDEN;
        bedarf.quelle = quelle;
        bedarf.nachweisDokument = nachweis;
        bedarf.erfuelltAm = Instant.now();
    }

    private static Dokument rechnung(Vorgang v) {
        return Dokument.<Dokument>find("vorgang = ?1 and dokumentart = ?2 order by eingangAm", v, Dokumentart.RECHNUNG)
                .firstResultOptional()
                .orElseThrow(() -> FachlicherFehler.nichtGefunden("Vorgang " + v.vorgangId + " hat keine Rechnung."));
    }

    // vom Dokumenteingang an den Vorgang gehaengt (Anforderung beantwortet)
    private static Optional<Dokument> nachgereicht(Vorgang v, Leistungsart leistungsart) {
        return Dokument.<Dokument>find("vorgang = ?1 and dokumentart = ?2 order by eingangAm desc", v, Dokumentart.NACHWEIS)
                .stream().filter(d -> passt(d, leistungsart, true)).findFirst();
    }

    // abgelegt, bevor die Rechnung kam: gleicher Haushalt, gleiche Leistungsart, noch keinem Vorgang zugeordnet
    private static Optional<Dokument> ausDerAkte(Vorgang v, Leistungsart leistungsart) {
        return Dokument.<Dokument>find("pflegehaushalt = ?1 and vorgang is null and dokumentart = ?2 and zuordnungsstatus = ?3 "
                        + "and dubletteVon is null order by eingangAm desc", v.pflegehaushalt, Dokumentart.NACHWEIS, Zuordnungsstatus.ZUGEORDNET)
                .stream().filter(d -> passt(d, leistungsart, false)).findFirst();
    }

    // ohne erkannte Leistungsart zaehlt nur ein nachgereichter Nachweis (er wurde gezielt angefordert)
    private static boolean passt(Dokument d, Leistungsart leistungsart, boolean ohneLeistungsartOk) {
        String art = d.daten == null ? null : d.daten.leistungsart;
        if (art == null || art.isBlank()) {
            return ohneLeistungsartOk;
        }
        return leistungsart.wert().equalsIgnoreCase(art.trim());   // Erkennung liefert freien Text
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
