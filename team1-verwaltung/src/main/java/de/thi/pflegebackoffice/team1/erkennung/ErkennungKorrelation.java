/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Jackson085
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.erkennung;

import de.thi.pflegebackoffice.team1.Team1Konstanten;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.cibseven.bpm.engine.RuntimeService;
import org.jboss.logging.Logger;

import java.util.HashMap;
import java.util.Map;

/** Meldet das Ergebnis als ErkennungAbgeschlossen an den wartenden Prozess (ueber dokumentId). */
@ApplicationScoped
public class ErkennungKorrelation {

    private static final Logger LOG = Logger.getLogger(ErkennungKorrelation.class);

    @Inject
    RuntimeService runtimeService;

    @Transactional
    public void korrelieren(Erkennungsergebnis ergebnis) {
        if (ergebnis.dokumentId() == null || ergebnis.erkennungStatus() == null) {
            throw new IllegalArgumentException("dokumentId und erkennungStatus sind Pflicht");
        }
        Map<String, Object> variablen = new HashMap<>();
        variablen.put("erkennungStatus", ergebnis.erkennungStatus());
        setzeWennVorhanden(variablen, "absender", ergebnis.absender());
        setzeWennVorhanden(variablen, "datum", ergebnis.datum());
        setzeWennVorhanden(variablen, "betragCent", ergebnis.betragCent());
        setzeWennVorhanden(variablen, "zeitraum", ergebnis.zeitraum());
        setzeWennVorhanden(variablen, "dokumentart", ergebnis.dokumentart());
        setzeWennVorhanden(variablaen, "bezugsperson", ergebnis.bezugsperson());
        setzeWennVorhanden(variablen, "leistungsart", ergebnis.leistungsart());
        setzeWennVorhanden(variablen, "nachweisBeigefuegt", ergebnis.nachweisBeigefuegt());
        setzeWennVorhanden(variablen, "erkennungHinweis", ergebnis.erkennungHinweis());

        runtimeService.createMessageCorrelation(Team1Konstanten.NACHRICHT_ERKENNUNG_ABGESCHLOSSEN)
                .processInstanceVariableEquals("dokumentId", ergebnis.dokumentId())
                .setVariables(variablen)
                .correlateWithResult();
        LOG.infof("Erkennungsergebnis %s fuer Dokument %s gemeldet", ergebnis.erkennungStatus(), ergebnis.dokumentId());
    }

    private static void setzeWennVorhanden(Map<String, Object> variablen, String name, Object wert) {
        if (wert != null) {
            variablen.put(name, wert);
        }
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
