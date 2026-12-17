/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @hendranrm
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.app;

import de.thi.pflegebackoffice.shared.fachmodell.Personenrolle;
import de.thi.pflegebackoffice.team1.akte.model.Pflegehaushalt;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import java.util.concurrent.ThreadLocalRandom;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

/** Gemeinsame Vorgangsuebersicht: einen Vorgang und alle Vorgaenge eines Haushalts lesen. */
@QuarkusTest
class VorgangsuebersichtTest {

    @Test
    void einenVorgangLesen() {
        String h = haushalt();
        String vorgangId = eroeffnen(rechnung(h));
        given().when().get("/api/v1/team1/vorgaenge/" + vorgangId)
                .then().statusCode(200)
                .body("vorgangId", is(vorgangId))
                .body("pflegehaushaltId", is(h))
                .body("zustand", notNullValue())
                .body("aktualisiertAm", notNullValue());
    }

    @Test
    void alleVorgaengeEinesHaushalts() {
        String h = haushalt();
        String erster = eroeffnen(rechnung(h));
        String zweiter = eroeffnen(rechnung(h));
        given().queryParam("pflegehaushaltId", h)
                .when().get("/api/v1/team1/vorgaenge")
                .then().statusCode(200)
                .body("vorgangId", containsInAnyOrder(erster, zweiter));
    }

    @Test
    void unbekannterVorgang404() {
        given().when().get("/api/v1/team1/vorgaenge/VG-T1-999999").then().statusCode(404);
    }

    @Test
    void ungueltigeKennung400() {
        given().when().get("/api/v1/team1/vorgaenge/hallo").then().statusCode(400);
    }

    private static String eroeffnen(String rechnung) {
        return given().contentType(ContentType.JSON).body("""
                        {"dokumentId":"%s","bezugVorgangId":null}
                        """.formatted(rechnung))
                .when().post("/api/v1/team1/vorgaenge")
                .then().statusCode(200).extract().path("vorgangId");
    }

    private static String rechnung(String haushalt) {
        String id = "DK-" + zufall();
        given().contentType(ContentType.JSON).body("""
                        {"dokumentId":"%s","herkunft":"UPLOAD","pflegehaushaltId":"%s","dateiname":"rechnung.pdf"}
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
            h.personHinzufuegen("Ute Uebersicht " + id, Personenrolle.PFLEGEBEDUERFTIGE_PERSON);
            h.persist();
        });
        return id;
    }

    private static String zufall() {
        return String.valueOf(ThreadLocalRandom.current().nextInt(100_000, 1_000_000));
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
