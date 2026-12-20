/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @irinalozovskaya
 * Hauptautor: KI-generiert (Claude, Anthropic)
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.portal.service;

import de.thi.pflegebackoffice.shared.fachmodell.Kennungen;
import de.thi.pflegebackoffice.shared.fachmodell.Zuordnungsstatus;
import de.thi.pflegebackoffice.shared.fehler.FachlicherFehler;
import de.thi.pflegebackoffice.team1.abgleich.model.Ergebnisabgleich;
import de.thi.pflegebackoffice.team1.akte.model.Dokument;
import de.thi.pflegebackoffice.team1.akte.model.Ergebnis;
import de.thi.pflegebackoffice.team1.akte.model.Pflegehaushalt;
import de.thi.pflegebackoffice.team1.akte.model.Vorgang;
import de.thi.pflegebackoffice.team1.nachweis.model.Nachweisbedarf;
import de.thi.pflegebackoffice.team1.nachweis.model.Nachweisstatus;
import de.thi.pflegebackoffice.team1.portal.dto.PortalDokument;
import de.thi.pflegebackoffice.team1.portal.dto.PortalErgebnis;
import de.thi.pflegebackoffice.team1.portal.dto.PortalNachweis;
import de.thi.pflegebackoffice.team1.portal.dto.PortalVorgang;
import de.thi.pflegebackoffice.team1.portal.dto.PortalVorgangDetail;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.util.Comparator;
import java.util.List;

/**
 * Lesende Sicht des Kundenportals auf die Akte: die Vorgaenge eines Pflegehaushalts (nur Team 1),
 * ihre Dokumente und der Nachweis, den der Kunde noch nachreichen soll. Es wird nichts veraendert.
 */
@ApplicationScoped
public class PortalService {

    private static final String PRAEFIX_TEAM1 = Kennungen.VORGANG_TEAM1 + "-";

    /** Alle Team-1-Vorgaenge des Haushalts, die neuesten zuerst. */
    @Transactional
    public List<PortalVorgang> vorgaenge(String pflegehaushaltId) {
        Pflegehaushalt haushalt = haushalt(pflegehaushaltId);
        return Vorgang.fuerPflegehaushalt(haushalt).stream()
                .filter(v -> v.vorgangId.startsWith(PRAEFIX_TEAM1))
                .sorted(Comparator.comparing((Vorgang v) -> v.eroeffnetAm).reversed())
                .map(PortalService::kurz)
                .toList();
    }

    /** Ein Vorgang des Haushalts mit Dokumenten und offenem Nachweis. */
    @Transactional
    public PortalVorgangDetail vorgang(String pflegehaushaltId, String vorgangId) {
        haushalt(pflegehaushaltId);
        Vorgang v = Vorgang.findeMitKennung(vorgangId)
                .filter(x -> x.vorgangId.startsWith(PRAEFIX_TEAM1))
                .filter(x -> x.pflegehaushalt.pflegehaushaltId.equals(pflegehaushaltId))
                // Ein fremder Vorgang sieht fuer den Kunden genauso aus wie ein nicht vorhandener.
                .orElseThrow(() -> FachlicherFehler.nichtGefunden("Vorgang " + vorgangId + " nicht gefunden."));

        List<PortalDokument> dokumente = Dokument.<Dokument>list("vorgang", Sort.by("eingangAm"), v).stream()
                .map(d -> new PortalDokument(d.dokumentId, d.dokumentart == null ? null : d.dokumentart.name(),
                        d.bezeichnung, d.dateiname, d.eingangAm))
                .toList();

        PortalNachweis offen = Nachweisbedarf.fuerVorgang(v).stream()
                .filter(n -> n.status == Nachweisstatus.OFFEN || n.status == Nachweisstatus.ANGEFORDERT)
                .findFirst()
                .map(n -> new PortalNachweis(n.bezeichnung, n.zweck, n.status.name(), n.frist, eingereicht(v)))
                .orElse(null);

        PortalErgebnis ergebnis = Ergebnis.fuerVorgang(v).map(e -> ergebnis(v, e)).orElse(null);

        return new PortalVorgangDetail(kurz(v), dokumente, offen, ergebnis);
    }

    /**
     * Nummer des Dokuments, das der Kunde zu diesem Vorgang hochgeladen hat und das noch nicht zugeordnet
     * ist (also noch erkannt oder geprueft wird); sonst null.
     */
    private static String eingereicht(Vorgang v) {
        return Dokument.<Dokument>find("bezugVorgangId = ?1 and pflegehaushalt = ?2 and zuordnungsstatus = ?3",
                        Sort.by("eingangAm").descending(), v.vorgangId, v.pflegehaushalt, Zuordnungsstatus.OFFEN)
                .firstResultOptional()
                .map(d -> d.dokumentId)
                .orElse(null);
    }

    /** Ergebnis des Vorgangs: Text aus der Akte, Art und Betrag aus dem Abgleich mit der Gegenstelle. */
    private static PortalErgebnis ergebnis(Vorgang v, Ergebnis e) {
        Ergebnisabgleich a = Ergebnisabgleich.fuerVorgang(v).orElse(null);
        String art = a == null || a.tatsaechlichesErgebnis == null ? null : a.tatsaechlichesErgebnis.name();
        return new PortalErgebnis(e.endzustand.name(), art,
                a == null ? null : a.betragErstattetCent,
                a == null ? null : a.erwarteterBetragCent,
                e.ergebnisText,
                a == null || a.abweichungsText == null || a.abweichungsText.isBlank() ? null : a.abweichungsText,
                e.festgestelltAm);
    }

    private static Pflegehaushalt haushalt(String pflegehaushaltId) {
        return Pflegehaushalt.findeMitKennung(pflegehaushaltId)
                .orElseThrow(() -> FachlicherFehler.nichtGefunden(
                        "Pflegehaushalt " + pflegehaushaltId + " nicht gefunden."));
    }

    private static PortalVorgang kurz(Vorgang v) {
        return new PortalVorgang(v.vorgangId, v.vorgangsart, v.zustand == null ? null : v.zustand.name(),
                v.naechsteAktion, v.offeneKundenaufgabe, v.frist, v.eroeffnetAm, v.geschlossenAm);
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
