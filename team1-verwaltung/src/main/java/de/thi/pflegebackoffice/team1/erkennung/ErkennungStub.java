/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.erkennung;

import de.thi.pflegebackoffice.team1.Team1Konstanten;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.apache.camel.builder.RouteBuilder;
import org.cibseven.bpm.engine.ExternalTaskService;
import org.cibseven.bpm.engine.externaltask.LockedExternalTask;
import org.jboss.logging.Logger;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <b>Platzhalter</b> fuer die automatische Dokumenterkennung (lokale KI/OCR, kommt spaeter): holt External
 * Tasks des Topics {@value Team1Konstanten#TOPIC_DOKUMENTERKENNUNG} ab und liefert immer dieselben
 * Testdaten. Die Sachbearbeitung prueft sie danach in der Aufgabe "Dokumentdaten pruefen und erfassen".
 * Abschalten mit {@code pflege.team1.erkennung.aktiv=false} (dann erfasst das Backoffice alles von Hand).
 */
@ApplicationScoped
public class ErkennungStub extends RouteBuilder {

    private static final Logger LOG = Logger.getLogger(ErkennungStub.class);
    static final String WORKER_ID = "team1-erkennung-stub";

    @Inject
    ExternalTaskService externalTaskService;

    @Override
    public void configure() {
        from("timer:team1-erkennung-stub?period={{pflege.team1.erkennung.abholintervall-ms:2000}}")
                .routeId("team1-erkennung-stub")
                .autoStartup("{{pflege.team1.erkennung.aktiv:true}}")
                .bean(this, "abholenUndErkennen");
    }

    public void abholenUndErkennen() {
        List<LockedExternalTask> aufgaben = externalTaskService.fetchAndLock(10, WORKER_ID)
                .topic(Team1Konstanten.TOPIC_DOKUMENTERKENNUNG, 60_000L)
                .execute();
        for (LockedExternalTask aufgabe : aufgaben) {
            externalTaskService.complete(aufgabe.getId(), WORKER_ID, festeTestdaten());
            LOG.infof("Erkennungs-Stub: Testdaten fuer Prozessinstanz %s geliefert", aufgabe.getProcessInstanceId());
        }
    }

    static Map<String, Object> festeTestdaten() {
        Map<String, Object> daten = new HashMap<>();
        daten.put("lesbar", true);
        daten.put("absender", "Pflegedienst Sonnenschein GmbH");
        daten.put("datum", "2026-11-28");
        daten.put("betragCent", 12450L);
        daten.put("zeitraum", "11/2026");
        daten.put("dokumentart", "rechnung");
        daten.put("bezugsperson", "");
        daten.put("leistungsart", "entlastungsleistung");
        daten.put("nachweisBeigefuegt", false);
        daten.put("erkennungHinweis", "Testdaten des Erkennungs-Platzhalters (keine echte Texterkennung) - "
                + "alle Werte mit dem Dokument vergleichen und korrigieren.");
        return daten;
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
