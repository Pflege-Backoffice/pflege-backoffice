/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Fachlichkeit aus den DPE-Modellen ergaenzt
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Vorgang eroeffnet/geschlossen an alle Teams
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.camel;

import de.thi.pflegebackoffice.shared.nachricht.UmschlagFormate;
import de.thi.pflegebackoffice.team1.Team1Konstanten;
import de.thi.pflegebackoffice.team1.eingang.service.EingangService;
import de.thi.pflegebackoffice.team1.erstattung.service.VorgangService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.apache.camel.LoggingLevel;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.component.jackson.JacksonDataFormat;
import org.cibseven.bpm.engine.DecisionService;
import org.cibseven.bpm.engine.variable.Variables;

/**
 * Integration der Sendeaufgaben (Vorlesung 07, Fall 2 "keine Rueckantwort"): Die Sendeaufgabe legt ihre
 * Nachricht als JSON in die Queue {@code team1_<Nachricht>}. Die Routen hier lesen die Queue und ermitteln
 * die Empfaenger aus der Routing-Tabelle T1_Nachrichtenrouting (DMN), eine Queue je Tripel Sender,
 * Nachricht, Empfaenger (Recipient List). Die Team-1-Empfaenger liegen in {@code eingang/camel/ZustellungRouten},
 * die Queues fuer Team 2 und 3 lesen diese Teams selbst.
 */
@ApplicationScoped
public class AusgangRouten extends RouteBuilder {

    private static final String QUEUE = "activemq:queue:";

    @Inject
    DecisionService decisionService;

    @Inject
    EingangService eingangDienst;

    @Inject
    VorgangService vorgangDienst;

    @Override
    public void configure() {
        onException(Exception.class)
                .handled(true)
                .useOriginalMessage()
                .log(LoggingLevel.WARN, "${routeId}: Nachricht nicht weitergeleitet: ${exception.message}")
                .setHeader("fehler", simple("${exception.message}"))
                .to(Team1Konstanten.QUEUE_AUSGANG_FEHLER);

        // Routing nach Tabelle, fuer jede Nachricht aus einer Sendeaufgabe
        for (String nachricht : List.of(Team1Konstanten.AUSGANG_DOKUMENTENZUORDNUNG,
                Team1Konstanten.AUSGANG_KUNDE_INFORMIEREN, Team1Konstanten.AUSGANG_NEUE_RECHNUNG,
                Team1Konstanten.AUSGANG_VORGANG_EROEFFNET, Team1Konstanten.AUSGANG_VORGANG_GESCHLOSSEN,
                Team1Konstanten.AUSGANG_KUNDENENTSCHEIDUNG, Team1Konstanten.AUSGANG_KOMMUNIKATIONSAUFTRAG)) {
            var route = from(QUEUE + "team1_" + nachricht).routeId("team1-ausgang-" + nachricht)
                    .setHeader("nachricht", constant(nachricht))
                    .unmarshal(new JacksonDataFormat(UmschlagFormate.JSON_MAPPER, Map.class))
                    .setHeader("dokumentId", simple("${body[dokumentId]}"))
                    .setHeader("vorgangId", simple("${body[vorgangId]}"));
            if (nachricht.equals(Team1Konstanten.AUSGANG_DOKUMENTENZUORDNUNG)) {
                // Datentransformation: Fachnachricht aus dem Modell -> gemeinsames Ereignisformat (OP-011)
                route.bean(eingangDienst, "zuordnungAlsEreignis");
            }
            if (nachricht.equals(Team1Konstanten.AUSGANG_VORGANG_EROEFFNET)) {
                route.bean(vorgangDienst, "eroeffnetAlsEreignis");
            }
            if (nachricht.equals(Team1Konstanten.AUSGANG_VORGANG_GESCHLOSSEN)) {
                route.bean(vorgangDienst, "geschlossenAlsEreignis");
            }
            route.marshal(new JacksonDataFormat(UmschlagFormate.JSON_MAPPER, Object.class))
                    .convertBodyTo(String.class)
                    .setHeader("empfaenger", method(this, "empfaenger(${header.nachricht})"))
                    .log("${header.nachricht} ${header.dokumentId} -> ${header.empfaenger}")
                    .recipientList(header("empfaenger"));
        }
    }

    /** Empfaenger-Queues aus der Routing-Tabelle, als Liste fuer die Recipient List. */
    public String empfaenger(String nachricht) {
        List<Object> queues = decisionService
                .evaluateDecisionTableByKey(Team1Konstanten.DMN_NACHRICHTENROUTING,
                        Variables.putValue("nachricht", nachricht))
                .collectEntries("empfaengerQueue");
        if (queues.isEmpty()) {
            throw new IllegalStateException("Kein Empfaenger fuer " + nachricht + " in "
                    + Team1Konstanten.DMN_NACHRICHTENROUTING);
        }
        return queues.stream().map(q -> QUEUE + q).collect(Collectors.joining(","));
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
