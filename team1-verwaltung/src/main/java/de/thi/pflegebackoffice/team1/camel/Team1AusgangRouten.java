/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.camel;

import de.thi.pflegebackoffice.shared.nachricht.Ereignis;
import de.thi.pflegebackoffice.shared.nachricht.UmschlagFormate;
import de.thi.pflegebackoffice.team1.Team1Konstanten;
import de.thi.pflegebackoffice.team1.eingang.EingangDienst;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.apache.camel.Exchange;
import org.apache.camel.LoggingLevel;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.component.jackson.JacksonDataFormat;
import org.cibseven.bpm.engine.DecisionService;
import org.cibseven.bpm.engine.variable.Variables;

/**
 * Integration der Sendeaufgaben (Vorlesung 07, Fall 2 "keine Rueckantwort"): Die Sendeaufgabe legt ihre
 * Nachricht als JSON in die Queue {@code team1_<Nachricht>}. Die Routen hier
 * <ol>
 *   <li>lesen die Queue und ermitteln die Empfaenger aus der Routing-Tabelle T1_Nachrichtenrouting (DMN),
 *       eine Queue je Tripel Sender, Nachricht, Empfaenger (Recipient List),</li>
 *   <li>liefern an die Team-1-Empfaenger aus: Akte (Datenbank) und Klaerungsstelle (XML-Datei, nach Inhalt
 *       gewaehlt), wartende Anforderung eines Vorgangs, Start des Vorgangs Rechnung erstatten.</li>
 * </ol>
 * Die Queues fuer Team 2 und 3 lesen diese Teams selbst.
 */
@ApplicationScoped
public class Team1AusgangRouten extends RouteBuilder {

    private static final String QUEUE = "activemq:queue:";

    @Inject
    DecisionService decisionService;

    @Inject
    EingangDienst eingangDienst;

    @Inject
    Team1Korrelation korrelation;

    @Override
    public void configure() {
        // Die angeforderte Unterlage kommt, waehrend die Anforderung gerade nicht wartet (z. B. beim Erinnern):
        // Camel stellt die Nachricht spaeter erneut zu, statt dass das Modell eine Warteschleife braucht.
        onException(Team1Korrelation.AnforderungWartetNicht.class)
                .maximumRedeliveries("{{pflege.team1.ausgang.wiederholungen}}")
                .redeliveryDelay("{{pflege.team1.ausgang.wiederholung-ms}}")
                .handled(true)
                .useOriginalMessage()
                .log(LoggingLevel.WARN, "Unterlage nicht zugestellt: ${exception.message}")
                .setHeader("fehler", simple("${exception.message}"))
                .to(Team1Konstanten.QUEUE_AUSGANG_FEHLER);
        onException(Exception.class)
                .handled(true)
                .useOriginalMessage()
                .log(LoggingLevel.WARN, "${routeId}: Nachricht nicht weitergeleitet: ${exception.message}")
                .setHeader("fehler", simple("${exception.message}"))
                .to(Team1Konstanten.QUEUE_AUSGANG_FEHLER);

        // (1) Routing nach Tabelle, fuer jede Nachricht aus einer Sendeaufgabe
        for (String nachricht : List.of(Team1Konstanten.AUSGANG_DOKUMENTENZUORDNUNG,
                Team1Konstanten.AUSGANG_KUNDE_INFORMIEREN, Team1Konstanten.AUSGANG_UNTERLAGEN_EINGEGANGEN,
                Team1Konstanten.AUSGANG_NEUE_RECHNUNG)) {
            var route = from(QUEUE + "team1_" + nachricht).routeId("team1-ausgang-" + nachricht)
                    .setHeader("nachricht", constant(nachricht))
                    .unmarshal(new JacksonDataFormat(UmschlagFormate.JSON_MAPPER, Map.class))
                    .setHeader("dokumentId", simple("${body[dokumentId]}"));
            if (nachricht.equals(Team1Konstanten.AUSGANG_DOKUMENTENZUORDNUNG)) {
                // Datentransformation: Fachnachricht aus dem Modell -> gemeinsames Ereignisformat (OP-011)
                route.bean(eingangDienst, "zuordnungAlsEreignis");
            }
            route.marshal(new JacksonDataFormat(UmschlagFormate.JSON_MAPPER, Object.class))
                    .convertBodyTo(String.class)
                    .setHeader("empfaenger", method(this, "empfaenger(${header.nachricht})"))
                    .log("${header.nachricht} ${header.dokumentId} -> ${header.empfaenger}")
                    .recipientList(header("empfaenger"));
        }

        // (2a) Akte: Ergebnis des Eingangs festhalten. Inhaltsbasiert: Wurde das Dokument an die
        //      Klaerungsstelle uebergeben, bekommt sie es zusaetzlich als XML-Datei.
        from(QUEUE + "team1_DokumentenzuordnungGemeldet_akte").routeId("team1-zuordnung-akte")
                .unmarshal(UmschlagFormate.ereignisJson())
                .bean(eingangDienst, "zuordnungFesthalten")
                .choice()
                    .when(e -> "UEBERGEBEN".equals(e.getMessage().getBody(Ereignis.class).nutzdatenFeld("eingangErgebnis")))
                        .marshal(UmschlagFormate.ereignisXml())
                        .to("file:{{pflege.team1.klaerungsstelle.verzeichnis}}?fileName=${header.dokumentId}.xml")
                        .log("Dokument ${header.dokumentId} als XML an die Klaerungsstelle uebergeben")
                .end();

        // (2b) Nachgereichte Unterlage an die wartende Anforderung des Vorgangs
        from(QUEUE + "team1_UnterlagenEingegangen_team1").routeId("team1-unterlagen-eingegangen")
                .unmarshal(new JacksonDataFormat(UmschlagFormate.JSON_MAPPER, Map.class))
                .bean(korrelation, "unterlagenEingegangen");

        // (2c) Zugeordnete Rechnung startet den Vorgang Rechnung erstatten
        from(QUEUE + "team1_NeueRechnungZugeordnet_team1").routeId("team1-neue-rechnung")
                .unmarshal(new JacksonDataFormat(UmschlagFormate.JSON_MAPPER, Map.class))
                .bean(eingangDienst, "rechnungUebergeben");

        // (3) Posteingang: Das Backoffice legt ein gescanntes Dokument als XML-Datei ab (Ereignis
        //     DOKUMENT_EINGEGANGEN). Camel wandelt es in JSON und legt es in die Eingangs-Queue.
        from("file:{{pflege.team1.posteingang.verzeichnis}}?include=.*\\.xml&move=.verarbeitet")
                .routeId("team1-posteingang-datei")
                .unmarshal(UmschlagFormate.ereignisXml())
                .marshal(UmschlagFormate.ereignisJson())
                .convertBodyTo(String.class)
                .log("Posteingang: ${header." + Exchange.FILE_NAME + "} in die Eingangs-Queue gelegt")
                .to(Team1Konstanten.QUEUE_EINGANG);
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
