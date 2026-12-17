/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @hendranrm
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.vorgang.service;

import de.thi.pflegebackoffice.shared.fachmodell.Kennungen;
import de.thi.pflegebackoffice.shared.fachmodell.VorgangsuebersichtEintrag;
import de.thi.pflegebackoffice.shared.fehler.FachlicherFehler;
import de.thi.pflegebackoffice.team1.akte.model.Ergebnis;
import de.thi.pflegebackoffice.team1.akte.model.Pflegehaushalt;
import de.thi.pflegebackoffice.team1.akte.model.Vorgang;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.regex.Pattern;

/** Liest Zustand, naechste Aktion, Frist und Ergebnis fuer die gemeinsame Vorgangsuebersicht. Aendert nichts. */
@ApplicationScoped
public class VorgangsuebersichtService {

    @Transactional
    public VorgangsuebersichtEintrag eintrag(String vorgangId) {
        pruefeKennung(vorgangId, Kennungen.VORGANG_MUSTER, "Vorgangskennung");
        Vorgang v = Vorgang.findeMitKennung(vorgangId)
                .orElseThrow(() -> FachlicherFehler.nichtGefunden("Vorgang " + vorgangId + " ist nicht in der Akte."));
        return alsEintrag(v);
    }

    @Transactional
    public List<VorgangsuebersichtEintrag> liste(String pflegehaushaltId) {
        List<Vorgang> vorgaenge;
        if (pflegehaushaltId == null || pflegehaushaltId.isBlank()) {
            vorgaenge = Vorgang.listAll(Sort.by("eroeffnetAm"));
        } else {
            pruefeKennung(pflegehaushaltId, Kennungen.PFLEGEHAUSHALT_MUSTER, "Pflegehaushaltskennung");
            Pflegehaushalt h = Pflegehaushalt.findeMitKennung(pflegehaushaltId)
                    .orElseThrow(() -> FachlicherFehler.nichtGefunden("Pflegehaushalt " + pflegehaushaltId + " ist nicht in der Akte."));
            vorgaenge = Vorgang.fuerPflegehaushalt(h);
        }
        return vorgaenge.stream().map(VorgangsuebersichtService::alsEintrag).toList();
    }

    private static VorgangsuebersichtEintrag alsEintrag(Vorgang v) {
        String ergebnisText = Ergebnis.fuerVorgang(v).map(e -> e.ergebnisText).orElse(null);
        return new VorgangsuebersichtEintrag(
                v.vorgangId,
                v.pflegehaushalt.pflegehaushaltId,
                v.prozessbereich,
                v.vorgangsart,
                v.zustand,
                v.naechsteAktion,
                v.naechsteAktionRolle,
                v.frist,
                ergebnisText,
                v.geaendertAm);
    }

    private static void pruefeKennung(String wert, Pattern muster, String name) {
        if (!muster.matcher(wert).matches()) {
            throw new FachlicherFehler(400, "ungueltige-kennung", "Ungueltige Kennung",
                    wert + " ist keine gueltige " + name + ".");
        }
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
