/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Jackson085
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.app;

import de.thi.pflegebackoffice.shared.fachmodell.Personenrolle;
import de.thi.pflegebackoffice.shared.fachmodell.Vorgangszustand;
import de.thi.pflegebackoffice.team1.akte.model.Pflegehaushalt;
import de.thi.pflegebackoffice.team1.akte.model.Vorgang;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import jakarta.inject.Inject;
import org.apache.camel.ConsumerTemplate;
import org.cibseven.bpm.engine.HistoryService;
import org.cibseven.bpm.engine.RuntimeService;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import static io.restassured.RestAssured.given;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Vorgang eroeffnen und schliessen: die REST-Endpunkte und T1_VorgangSchliessen. */
@QuarkusTest
class VorgangTest {

    @Inject
    RuntimeService runtimeService;

    @Inject
    HistoryService historyService;

    @Inject
    ConsumerTemplate consumer;

    @Test
    void eroeffnenIstWiederholbar() {
        String h = haushalt();
        String rechnung = rechnung(h);
        String vorgangId = eroeffnen(rechnung, h).extract().path("vorgangId");

        // derselbe Schritt noch einmal (z. B. Job-Wiederholung): kein zweiter Vorgang
        eroeffnen(rechnung, h).body("vorgangId", is(vorgangId));
    }

    @Test
    void schliessenNurMitEndzustand() {
        String h = haushalt();
        String vorgangId = eroeffnen(rechnung(h), h).extract().path("vorgangId");
        given().contentType(ContentType.JSON).body("{\"endzustand\":\"IN_BEARBEITUNG\"}")
                .when().put("/api/v1/team1/vorgaenge/" + vorgangId + "/schliessen")
                .then().statusCode(400);
    }

    @Test
    void vorgangSchliessenUebergibtAnDieKlaerungsstelle() {
        String h = haushalt();
        String vorgangId = eroeffnen(rechnung(h), h).extract().path("vorgangId");

        String pi = runtimeService.startProcessInstanceByKey("T1_VorgangSchliessen", Map.of(
                "vorgangId", vorgangId, "pflegehaushaltId", h, "endzustand", "UEBERGEBEN",
                "abschlussgrund", "VORGANGSFRIST_UEBERSCHRITTEN", "uebergabeHinweis", "Keine Einreichung versandt")).getId();
        await("Vorgang geschlossen").atMost(Duration.ofSeconds(60)).pollInterval(Duration.ofMillis(300))
                .until(() -> historyService.createHistoricProcessInstanceQuery().processInstanceId(pi).finished().count() == 1);

        // Akte: geschlossen und bei der Klaerungsstelle
        Vorgang v = QuarkusTransaction.requiringNew().call(() -> Vorgang.findeMitKennung(vorgangId).orElseThrow());
        assertEquals(Vorgangszustand.UEBERGEBEN, v.zustand);
        assertEquals("VORGANGSFRIST_UEBERSCHRITTEN", v.abschlussgrund);
        assertEquals("klaerungsstelle", v.naechsteAktionRolle);
        assertNotNull(v.geschlossenAm);

        // Kunde (Team 2) und alle Teams informiert
        String kunde = nachrichtFuer("team1_KundeInformieren_team2", vorgangId);
        assertTrue(kunde.contains("\"anlass\":\"VORGANG_GESCHLOSSEN\""), kunde);
        String abschluss = nachrichtFuer("team1_VorgangGeschlossen_team3", vorgangId);
        assertTrue(abschluss.contains("\"ereignistyp\":\"VORGANG_GESCHLOSSEN\"") && abschluss.contains("\"endzustand\":\"UEBERGEBEN\""), abschluss);
    }

    private static ValidatableResponse eroeffnen(String rechnung, String haushalt) {
        return given().contentType(ContentType.JSON).body("""
                        {"dokumentId":"%s","pflegehaushaltId":"%s","bezugVorgangId":null,"prozessinstanzId":"test-%s"}
                        """.formatted(rechnung, haushalt, zufall()))
                .when().post("/api/v1/team1/vorgaenge")
                .then().statusCode(200);
    }

    private static String rechnung(String haushalt) {
        String id = "DK-" + zufall();
        given().contentType(ContentType.JSON).body("""
                        {"dokumentId":"%s","herkunft":"Upload","pflegehaushaltId":"%s","dateiname":"rechnung.pdf"}
                        """.formatted(id, haushalt))
                .when().post("/api/v1/team1/akte/dokumente").then().statusCode(200);
        return id;
    }

    private static String haushalt() {
        String id = "PH-" + zufall();
        QuarkusTransaction.requiringNew().run(() -> {
            Pflegehaushalt h = new Pflegehaushalt();
            h.pflegehaushaltId = id;
            h.bezeichnung = "Testhaushalt " + id;
            h.personHinzufuegen("Vera Vorgang " + id, Personenrolle.PFLEGEBEDUERFTIGE_PERSON);
            h.persist();
        });
        return id;
    }

    private String nachrichtFuer(String queue, String vorgangId) {
        String body = consumer.receiveBody("activemq:queue:" + queue + "?selector=vorgangId='" + vorgangId + "'",
                Duration.ofSeconds(30).toMillis(), String.class);
        assertNotNull(body, "keine Nachricht fuer " + vorgangId + " in " + queue);
        return body;
    }

    private static String zufall() {
        return String.valueOf(ThreadLocalRandom.current().nextInt(100_000, 1_000_000));
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
