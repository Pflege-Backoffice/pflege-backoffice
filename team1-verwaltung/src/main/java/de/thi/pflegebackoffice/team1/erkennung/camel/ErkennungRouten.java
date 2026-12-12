/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Jackson085
 * Hauptautor: @Jackson085 mit Co-Autor Claude Code (Anthropic)
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.erkennung.camel;

import de.thi.pflegebackoffice.team1.erkennung.dto.Erkennungsauftrag;
import de.thi.pflegebackoffice.team1.erkennung.dto.Erkennungsergebnis;
import de.thi.pflegebackoffice.team1.erkennung.service.ErkennungKorrelation;
import de.thi.pflegebackoffice.team1.erkennung.service.KiErkennung;
import de.thi.pflegebackoffice.shared.nachricht.UmschlagFormate;
import de.thi.pflegebackoffice.team1.Team1Konstanten;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.apache.camel.Exchange;
import org.apache.camel.LoggingLevel;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.component.jackson.JacksonDataFormat;
import org.cibseven.bpm.engine.MismatchingMessageCorrelationException;

/** Camel-Routen der Dokumenterkennung (E-T1-020, Folie 07 Fall 3). */
@ApplicationScoped
public class ErkennungRouten extends RouteBuilder {

    @Inject
    KiErkennung kiErkennung;

    @Inject
    ErkennungKorrelation korrelation;

    @Override
    public void configure() {
        // Ergebnis kann vor dem wartenden Prozess ankommen: wiederholen, danach verwerfen (kann auftreten, wenn der circuitBreaker auf ist!)
        onException(MismatchingMessageCorrelationException.class)
                .maximumRedeliveries(10)
                .redeliveryDelay(1000)
                .retryAttemptedLogLevel(LoggingLevel.INFO)
                .handled(true)
                .log(LoggingLevel.WARN, "Erkennung: kein wartender Prozess, Ergebnis verworfen: ${exception.message}");
        // ungueltige Nachricht: nicht wiederholen, verwerfen (keine Fehler-Queue; Prozess laeuft in den Timeout)
        onException(Exception.class)
                .handled(true)
                .log(LoggingLevel.WARN, "Erkennung: Nachricht verworfen: ${exception.message} - ${body}");

        // Auftrag -> KI-Dienst -> Ergebnis
        from(Team1Konstanten.QUEUE_ERKENNUNGSAUFTRAG).routeId("team1-erkennung-auftrag")
                .unmarshal(new JacksonDataFormat(UmschlagFormate.JSON_MAPPER, Erkennungsauftrag.class))
                .validate(simple("${body.dokumentId}").isNotNull())
                .log("Erkennungsauftrag fuer Dokument ${body.dokumentId}")
                // Stoerung oder Breaker offen: sofort NICHT_VERFUEGBAR, statt den Prozess bis zum Timeout warten zu lassen
                .circuitBreaker()
                    .faultToleranceConfiguration()
                        .requestVolumeThreshold(4).failureRatio(50)   // ab 2 Fehlern in 4 Aufrufen offen
                        .delay(60_000)                                // 60 s offen, dann ein Probeaufruf
                    .end()
                    // typsicher wie transform().body(...), das liefert hier aber keinen Typ mit onFallback()
                    .process(e -> e.getMessage().setBody(
                            kiErkennung.erkennen(e.getMessage().getBody(Erkennungsauftrag.class))))
                .onFallback()
                    .process(this::nichtVerfuegbar)
                .end()
                .marshal(new JacksonDataFormat(UmschlagFormate.JSON_MAPPER, Erkennungsergebnis.class))
                .to(Team1Konstanten.QUEUE_ERKENNUNGSERGEBNIS);

        // Ergebnis -> wartender Prozess
        from(Team1Konstanten.QUEUE_ERKENNUNGSERGEBNIS).routeId("team1-erkennung-ergebnis")
                .unmarshal(new JacksonDataFormat(UmschlagFormate.JSON_MAPPER, Erkennungsergebnis.class))
                .log("Erkennungsergebnis ${body.erkennungStatus} fuer Dokument ${body.dokumentId}")
                .process(e -> korrelation.korrelieren(e.getMessage().getBody(Erkennungsergebnis.class)));
    }

    private void nichtVerfuegbar(Exchange e) {
        Throwable fehler = e.getProperty(Exchange.EXCEPTION_CAUGHT, Throwable.class);
        String dokumentId = e.getMessage().getBody(Erkennungsauftrag.class).dokumentId();
        log.warn("Erkennung fuer {} nicht verfuegbar: {}", dokumentId,
                fehler != null ? fehler.toString() : "Circuit Breaker offen");
        e.getMessage().setBody(Erkennungsergebnis.ohneDaten(dokumentId, "NICHT_VERFUEGBAR",
                "Automatische Erkennung nicht verfuegbar."));
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
