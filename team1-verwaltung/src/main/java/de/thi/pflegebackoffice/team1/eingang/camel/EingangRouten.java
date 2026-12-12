/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.eingang.camel;

import de.thi.pflegebackoffice.team1.eingang.service.EingangKorrelation;
import de.thi.pflegebackoffice.shared.fehler.FachlicherFehler;
import de.thi.pflegebackoffice.shared.nachricht.UmschlagFormate;
import de.thi.pflegebackoffice.team1.Team1Konstanten;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.apache.camel.Exchange;
import org.apache.camel.LoggingLevel;
import org.apache.camel.builder.RouteBuilder;
import org.cibseven.bpm.engine.MismatchingMessageCorrelationException;

/**
 * Eingang von Team 1 per JMS: Nachrichten des Kundenportals/Backends und der Teams 2 und 3 werden gelesen
 * und an den Prozess weitergeleitet, der darauf wartet (Startereignis oder Nachrichten-Zwischenereignis).
 * Dazu der Posteingang als XML-Datei, der in dieselbe Queue gelegt wird.
 */
@ApplicationScoped
public class EingangRouten extends RouteBuilder {

    @Inject
    EingangKorrelation korrelation;

    @Override
    public void configure() {
        // Passt zu keinem wartenden Prozess, doppelt gestartet oder ungueltig -> Fehler-Queue (Originaltext),
        // statt die Nachricht endlos erneut zuzustellen
        onException(MismatchingMessageCorrelationException.class, FachlicherFehler.class,
                IllegalArgumentException.class, com.fasterxml.jackson.core.JsonProcessingException.class)
                .handled(true)
                .useOriginalMessage()
                .log(LoggingLevel.WARN, "team1.eingang: Nachricht nicht verarbeitet: ${exception.message}")
                .setHeader("fehler", simple("${exception.message}"))
                .to(Team1Konstanten.QUEUE_EINGANG_FEHLER);

        from(Team1Konstanten.QUEUE_EINGANG).routeId("team1-eingang")
                .unmarshal(UmschlagFormate.ereignisJson())
                .log("team1.eingang: ${body.ereignistyp} ${body.ereignisId}")
                .bean(korrelation, "verarbeiten");

        // Posteingang: Das Backoffice legt ein gescanntes Dokument als XML-Datei ab (Ereignis
        // DOKUMENT_EINGEGANGEN). Camel wandelt es in JSON und legt es in die Eingangs-Queue.
        from("file:{{pflege.team1.posteingang.verzeichnis}}?include=.*\\.xml&move=.verarbeitet")
                .routeId("team1-posteingang-datei")
                .unmarshal(UmschlagFormate.ereignisXml())
                .marshal(UmschlagFormate.ereignisJson())
                .convertBodyTo(String.class)
                .log("Posteingang: ${header." + Exchange.FILE_NAME + "} in die Eingangs-Queue gelegt")
                .to(Team1Konstanten.QUEUE_EINGANG);
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
