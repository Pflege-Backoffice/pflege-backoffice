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
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

// Abschlussansicht: GET /api/v1/team1/vorgaenge/{vorgangId}/ergebnisabgleich
@QuarkusTest
class AbschlussansichtTest {

    @Test
    void abgleichLesen() {
        String vorgangId = eroeffnen(rechnung(haushalt()));
        given().contentType(ContentType.JSON).body("""
                        {"erwartetesErgebnis":"ERSTATTUNG","erwarteterBetragCent":12000,
                         "tatsaechlichesErgebnis":"TEILERSTATTUNG","betragErstattetCent":8000,
                         "abgleichStatus":"ABWEICHUNG","abweichungsText":"Kasse erstattet nur 80 Euro"}
                        """)
                .when().put("/api/v1/team1/vorgaenge/" + vorgangId + "/ergebnisabgleich")
                .then().statusCode(200);

        given().when().get("/api/v1/team1/vorgaenge/" + vorgangId + "/ergebnisabgleich")
                .then().statusCode(200)
                .body("vorgangId", is(vorgangId))
                .body("zustand", notNullValue())
                .body("erwartetesErgebnis", is("ERSTATTUNG"))
                .body("erwarteterBetragCent", is(12000))
                .body("tatsaechlichesErgebnis", is("TEILERSTATTUNG"))
                .body("betragErstattetCent", is(8000))
                .body("abgleichStatus", is("ABWEICHUNG"))
                .body("abweichungsText", is("Kasse erstattet nur 80 Euro"));
    }

    @Test
    void nochKeinAbgleich404() {
        String vorgangId = eroeffnen(rechnung(haushalt()));
        given().when().get("/api/v1/team1/vorgaenge/" + vorgangId + "/ergebnisabgleich")
                .then().statusCode(404);
    }

    @Test
    void unbekannterVorgang404() {
        given().when().get("/api/v1/team1/vorgaenge/VG-T1-999999/ergebnisabgleich").then().statusCode(404);
    }

    @Test
    void ungueltigeKennung400() {
        given().when().get("/api/v1/team1/vorgaenge/hallo/ergebnisabgleich").then().statusCode(400);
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
            h.personHinzufuegen("Ute Abschluss " + id, Personenrolle.PFLEGEBEDUERFTIGE_PERSON);
            h.persist();
        });
        return id;
    }

    private static String zufall() {
        return String.valueOf(ThreadLocalRandom.current().nextInt(100_000, 1_000_000));
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
