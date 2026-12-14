/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Fachlichkeit aus den DPE-Modellen ergaenzt
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.eingang.camel;

import de.thi.pflegebackoffice.team1.eingang.service.EingangService;
import de.thi.pflegebackoffice.shared.nachricht.Ereignis;
import de.thi.pflegebackoffice.shared.nachricht.NachrichtenFormate;
import de.thi.pflegebackoffice.team1.Team1Konstanten;
import de.thi.pflegebackoffice.team1.akte.service.AkteService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Map;
import org.apache.camel.LoggingLevel;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.component.jackson.JacksonDataFormat;

/**
 * Team-1-Empfaenger der Nachrichten, die {@code camel/AusgangRouten} nach T1_Nachrichtenrouting verteilt:
 * Akte (Datenbank) und Klaerungsstelle (XML-Datei, nach Inhalt gewaehlt), wartende Anforderung eines
 * Vorgangs, Start des Vorgangs Rechnung erstatten.
 */
@ApplicationScoped
public class ZustellungRouten extends RouteBuilder {

    private static final String QUEUE = "activemq:queue:";

    @Inject
    EingangService eingangDienst;

    @Inject
    AkteService akteDienst;


    @Override
    public void configure() {
        onException(Exception.class)
                .handled(true)
                .useOriginalMessage()
                .log(LoggingLevel.WARN, "${routeId}: Nachricht nicht weitergeleitet: ${exception.message}")
                .setHeader("fehler", simple("${exception.message}"))
                .to(Team1Konstanten.QUEUE_AUSGANG_FEHLER);

        // Akte: Ergebnis des Eingangs festhalten. Inhaltsbasiert: Wurde das Dokument an die
        // Klaerungsstelle uebergeben, bekommt sie es zusaetzlich als XML-Datei.
        from(QUEUE + "team1_DokumentenzuordnungGemeldet_akte").routeId("team1-zuordnung-akte")
                .unmarshal(NachrichtenFormate.ereignisJson())
                .bean(akteDienst, "zuordnungFesthalten")
                .choice()
                    .when(e -> "UEBERGEBEN".equals(e.getMessage().getBody(Ereignis.class).nutzdatenFeld("eingangErgebnis")))
                        .marshal(NachrichtenFormate.ereignisXml())
                        .to("file:{{pflege.team1.klaerungsstelle.verzeichnis}}?fileName=${header.dokumentId}.xml")
                        .log("Dokument ${header.dokumentId} als XML an die Klaerungsstelle uebergeben")
                .end();

        // Zugeordnete Rechnung startet den Vorgang Rechnung erstatten
        from(QUEUE + "team1_NeueRechnungZugeordnet_team1").routeId("team1-neue-rechnung")
                .unmarshal(new JacksonDataFormat(NachrichtenFormate.JSON_MAPPER, Map.class))
                .bean(eingangDienst, "rechnungUebergeben");
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
