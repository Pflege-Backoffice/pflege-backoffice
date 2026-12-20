/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @irinalozovskaya
 * Hauptautor: KI-generiert (Claude, Anthropic)
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.backoffice.service;

import de.thi.pflegebackoffice.shared.fehler.FachlicherFehler;
import de.thi.pflegebackoffice.shared.fachmodell.Kennungen;
import de.thi.pflegebackoffice.team1.akte.model.Dokument;
import de.thi.pflegebackoffice.team1.akte.model.Vorgang;
import de.thi.pflegebackoffice.team1.backoffice.dto.BackofficeDokument;
import de.thi.pflegebackoffice.team1.backoffice.dto.BackofficeNachweis;
import de.thi.pflegebackoffice.team1.backoffice.dto.BackofficeVorgang;
import de.thi.pflegebackoffice.team1.backoffice.dto.BackofficeVorgangDetail;
import de.thi.pflegebackoffice.team1.nachweis.model.Nachweisbedarf;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;

/** Lesende Sicht des Sachbearbeiters auf alle Team-1-Vorgaenge (ohne Haushaltsfilter). */
@ApplicationScoped
public class BackofficeVorgangService {

    private static final String PRAEFIX_TEAM1 = Kennungen.VORGANG_TEAM1 + "-";

    @Inject
    AufgabenService aufgaben;

    /** Alle Team-1-Vorgaenge, die neuesten zuerst. */
    @Transactional
    public List<BackofficeVorgang> alle() {
        return Vorgang.<Vorgang>list("vorgangId like ?1", Sort.by("eroeffnetAm").descending(), PRAEFIX_TEAM1 + "%")
                .stream().map(BackofficeVorgangService::kurz).toList();
    }

    @Transactional
    public BackofficeVorgangDetail detail(String vorgangId) {
        Vorgang v = Vorgang.findeMitKennung(vorgangId)
                .filter(x -> x.vorgangId.startsWith(PRAEFIX_TEAM1))
                .orElseThrow(() -> FachlicherFehler.nichtGefunden("Vorgang " + vorgangId + " nicht gefunden."));
        List<BackofficeDokument> dokumente = Dokument.<Dokument>list("vorgang", Sort.by("eingangAm"), v).stream()
                .map(d -> new BackofficeDokument(d.dokumentId,
                        d.dokumentart == null ? null : d.dokumentart.name(),
                        d.daten == null ? null : d.daten.absender, d.bezeichnung,
                        d.zuordnungsstatus == null ? null : d.zuordnungsstatus.name(), d.eingangAm))
                .toList();
        List<BackofficeNachweis> nachweise = Nachweisbedarf.fuerVorgang(v).stream()
                .map(n -> new BackofficeNachweis(n.bezeichnung, n.zweck,
                        n.status == null ? null : n.status.name(), n.quelle == null ? null : n.quelle.name(),
                        n.grund, n.nachweisDokument == null ? null : n.nachweisDokument.dokumentId, n.frist))
                .toList();
        return new BackofficeVorgangDetail(kurz(v), dokumente, nachweise, aufgaben.offeneZuVorgang(vorgangId));
    }

    private static BackofficeVorgang kurz(Vorgang v) {
        return new BackofficeVorgang(v.vorgangId, v.pflegehaushalt.pflegehaushaltId, v.pflegehaushalt.bezeichnung,
                v.vorgangsart, v.zustand == null ? null : v.zustand.name(), v.naechsteAktion,
                v.naechsteAktionRolle, v.offeneKundenaufgabe, v.frist, v.eroeffnetAm, v.geschlossenAm,
                v.abschlussgrund, v.hinweis);
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
