/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.eingang.camel;

import de.thi.pflegebackoffice.team1.eingang.service.EingangKorrelation;
import de.thi.pflegebackoffice.team1.eingang.service.EingangService;
import de.thi.pflegebackoffice.shared.nachricht.Ereignis;
import de.thi.pflegebackoffice.shared.nachricht.UmschlagFormate;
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

    @Inject
    EingangKorrelation korrelation;

    @Override
    public void configure() {
        // Die angeforderte Unterlage kommt, waehrend die Anforderung gerade nicht wartet (z. B. beim Erinnern):
        // Camel stellt die Nachricht spaeter erneut zu, statt dass das Modell eine Warteschleife braucht.
        onException(EingangKorrelation.AnforderungWartetNicht.class)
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

        // Akte: Ergebnis des Eingangs festhalten. Inhaltsbasiert: Wurde das Dokument an die
        // Klaerungsstelle uebergeben, bekommt sie es zusaetzlich als XML-Datei.
        from(QUEUE + "team1_DokumentenzuordnungGemeldet_akte").routeId("team1-zuordnung-akte")
                .unmarshal(UmschlagFormate.ereignisJson())
                .bean(akteDienst, "zuordnungFesthalten")
                .choice()
                    .when(e -> "UEBERGEBEN".equals(e.getMessage().getBody(Ereignis.class).nutzdatenFeld("eingangErgebnis")))
                        .marshal(UmschlagFormate.ereignisXml())
                        .to("file:{{pflege.team1.klaerungsstelle.verzeichnis}}?fileName=${header.dokumentId}.xml")
                        .log("Dokument ${header.dokumentId} als XML an die Klaerungsstelle uebergeben")
                .end();

        // Nachgereichte Unterlage an die wartende Anforderung des Vorgangs
        from(QUEUE + "team1_UnterlagenEingegangen_team1").routeId("team1-unterlagen-eingegangen")
                .unmarshal(new JacksonDataFormat(UmschlagFormate.JSON_MAPPER, Map.class))
                .bean(korrelation, "unterlagenEingegangen");

        // Zugeordnete Rechnung startet den Vorgang Rechnung erstatten
        from(QUEUE + "team1_NeueRechnungZugeordnet_team1").routeId("team1-neue-rechnung")
                .unmarshal(new JacksonDataFormat(UmschlagFormate.JSON_MAPPER, Map.class))
                .bean(eingangDienst, "rechnungUebergeben");
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
