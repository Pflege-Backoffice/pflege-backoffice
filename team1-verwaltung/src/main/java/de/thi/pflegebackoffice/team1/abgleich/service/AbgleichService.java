/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Jackson085
 * Hauptautor: @Jackson085 mit Co-Autor Claude Code (Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.abgleich.service;

import de.thi.pflegebackoffice.shared.fehler.FachlicherFehler;
import de.thi.pflegebackoffice.team1.abgleich.dto.AbgleichAnfrage;
import de.thi.pflegebackoffice.team1.abgleich.model.Abgleichstatus;
import de.thi.pflegebackoffice.team1.abgleich.model.Ergebnisabgleich;
import de.thi.pflegebackoffice.team1.abgleich.model.Ergebnisart;
import de.thi.pflegebackoffice.team1.akte.model.Vorgang;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

// Ergebnis abgleichen (Teamauftrag 1, Schritt 12 und Abschnitt 6): erwartetes und tatsaechliches Ergebnis in der Akte
@ApplicationScoped
public class AbgleichService {

    // "Abgleich festhalten" (Schritt 12): erwartet, tatsaechlich, Abweichung
    @Transactional
    public void abgleich(String vorgangId, AbgleichAnfrage a) {
        Vorgang v = vorgang(vorgangId);
        Ergebnisabgleich g = Ergebnisabgleich.fuerVorgang(v).orElseGet(() -> {
            Ergebnisabgleich neu = new Ergebnisabgleich();
            neu.vorgang = v;
            return neu;
        });
        g.erwartetesErgebnis = Ergebnisart.vonWert(a.erwartetesErgebnis());
        g.erwarteterBetragCent = a.erwarteterBetragCent();
        g.tatsaechlichesErgebnis = Ergebnisart.vonWert(a.tatsaechlichesErgebnis());
        g.betragErstattetCent = a.betragErstattetCent();
        g.abgleichStatus = Abgleichstatus.vonWert(a.abgleichStatus());
        g.abweichungsText = a.abweichungsText();
        g.persist();
        v.naechsteAktion = "System: Vorgang schliessen";
    }

    private static Vorgang vorgang(String vorgangId) {
        return Vorgang.findeMitKennung(vorgangId)
                .orElseThrow(() -> FachlicherFehler.nichtGefunden("Vorgang " + vorgangId + " ist nicht in der Akte."));
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
