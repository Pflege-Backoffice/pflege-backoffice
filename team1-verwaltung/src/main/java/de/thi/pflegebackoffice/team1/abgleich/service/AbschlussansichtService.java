/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @hendranrm
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.abgleich.service;

import de.thi.pflegebackoffice.shared.fachmodell.Kennungen;
import de.thi.pflegebackoffice.shared.fehler.FachlicherFehler;
import de.thi.pflegebackoffice.team1.abgleich.dto.Abschlussansicht;
import de.thi.pflegebackoffice.team1.abgleich.model.Ergebnisabgleich;
import de.thi.pflegebackoffice.team1.akte.model.Ergebnis;
import de.thi.pflegebackoffice.team1.akte.model.Vorgang;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

// Liest den Ergebnisabgleich eines Vorgangs fuer die Abschlussansicht (nur lesend)
@ApplicationScoped
public class AbschlussansichtService {

    @Transactional
    public Abschlussansicht ansicht(String vorgangId) {
        if (!Kennungen.VORGANG_MUSTER.matcher(vorgangId).matches()) {
            throw new FachlicherFehler(400, "ungueltige-kennung", "Ungueltige Kennung",
                    vorgangId + " ist keine gueltige Vorgangskennung.");
        }
        Vorgang v = Vorgang.findeMitKennung(vorgangId)
                .orElseThrow(() -> FachlicherFehler.nichtGefunden("Vorgang " + vorgangId + " ist nicht in der Akte."));
        Ergebnisabgleich g = Ergebnisabgleich.fuerVorgang(v)
                .orElseThrow(() -> FachlicherFehler.nichtGefunden(
                        "Fuer Vorgang " + vorgangId + " liegt noch kein Ergebnisabgleich vor."));
        String ergebnisText = Ergebnis.fuerVorgang(v).map(e -> e.ergebnisText).orElse(null);
        return new Abschlussansicht(v.vorgangId, v.zustand,
                g.erwartetesErgebnis, g.erwarteterBetragCent,
                g.tatsaechlichesErgebnis, g.betragErstattetCent,
                g.abgleichStatus, g.abweichungsText,
                ergebnisText, v.geschlossenAm);
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
