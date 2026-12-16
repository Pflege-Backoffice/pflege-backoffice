/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Jackson085
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.app;

import de.thi.pflegebackoffice.shared.fachmodell.Personenrolle;
import de.thi.pflegebackoffice.shared.fachmodell.Prozessbereich;
import de.thi.pflegebackoffice.shared.fachmodell.Vorgangszustand;
import de.thi.pflegebackoffice.team1.akte.model.Pflegehaushalt;
import de.thi.pflegebackoffice.team1.akte.model.Vorgang;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.Test;

import java.util.concurrent.ThreadLocalRandom;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;

/** "Kandidaten und Dubletten in der Akte suchen": je Regel ein Fall, aufgerufen wie aus dem BPMN. */
@QuarkusTest
class AkteSucheTest {

    @Test
    void ohneHaushaltUnklar() {
        String dok = dokument(null);
        suchen(dok, null, "RECHNUNG", 5000, "Niemand Bekanntes", null, null)
                .body("zuordnung", is("UNKLAR"));
    }

    @Test
    void dubletteNurImSelbenHaushalt() {
        String h1 = haushalt("Anna Eins");
        String h2 = haushalt("Bernd Zwei");
        String absender = "Pflegedienst " + zufall();
        suchen(dokument(h1), h1, "RECHNUNG", 13100, "Anna Eins", null, null, absender).body("zuordnung", is("EINDEUTIG"));

        // gleicher Pflegedienst, Betrag und Tag - aber anderer Haushalt: keine Dublette
        suchen(dokument(h2), h2, "RECHNUNG", 13100, "Bernd Zwei", null, null, absender).body("zuordnung", is("EINDEUTIG"));
        // derselbe Haushalt: Dublette
        suchen(dokument(h1), h1, "RECHNUNG", 13100, "Anna Eins", null, null, absender).body("zuordnung", is("DUBLETTE"));
    }

    @Test
    void nachweisMitProzessbezugFindetDenWartendenVorgang() {
        String h = haushalt("Clara Bezug");
        String bezug = "VG-T2-" + zufall();
        String wartet = vorgang(h, Vorgangszustand.WARTET_AUF_KUNDE, bezug);
        vorgang(h, Vorgangszustand.WARTET_AUF_KUNDE, "VG-T2-" + zufall());   // wartet auf etwas anderes

        suchen(dokument(h), h, "NACHWEIS", 0, "Clara Bezug", bezug, null)
                .body("zuordnung", is("BESTEHEND")).body("bestehenderVorgangId", is(wartet));
    }

    @Test
    void mehrereWartendeVorgaengeUnklar() {
        String h = haushalt("Dora Doppelt");
        vorgang(h, Vorgangszustand.WARTET_AUF_KUNDE, null);
        vorgang(h, Vorgangszustand.WARTET_AUF_KUNDE, null);

        suchen(dokument(h), h, "NACHWEIS", 0, "Dora Doppelt", null, null)
                .body("zuordnung", is("UNKLAR")).body("zuordnungsHinweis", containsString("Mehrere Vorgaenge"));
    }

    @Test
    void vorgangEinesAnderenHaushaltsUnklar() {
        String h = haushalt("Emil Eigen");
        String fremd = vorgang(haushalt("Frieda Fremd"), Vorgangszustand.IN_BEARBEITUNG, null);

        suchen(dokument(h), h, "RECHNUNG", 4200, "Emil Eigen", null, fremd)
                .body("zuordnung", is("UNKLAR")).body("zuordnungsHinweis", containsString(fremd));
    }

    private ValidatableResponse suchen(String dok, String haushalt, String art, long betragCent, String person,
                                       String bezugVorgangId, String bestehenderVorgangId) {
        return suchen(dok, haushalt, art, betragCent, person, bezugVorgangId, bestehenderVorgangId,
                "Pflegedienst " + zufall());
    }

    private ValidatableResponse suchen(String dok, String haushalt, String art, long betragCent, String person,
                                       String bezugVorgangId, String bestehenderVorgangId, String absender) {
        return given().contentType(ContentType.JSON).body("""
                        {"pflegehaushaltId":%s,"bezugVorgangId":%s,"bestehenderVorgangId":%s,"dokumentart":"%s",
                         "lesbar":true,"absender":"%s","datum":"2026-11-28","betragCent":%d,"zeitraum":"11/2026",
                         "bezugsperson":"%s","leistungsart":"ENTLASTUNGSLEISTUNG","nachweisBeigefuegt":false}
                        """.formatted(json(haushalt), json(bezugVorgangId), json(bestehenderVorgangId), art,
                        absender, betragCent, person))
                .when().post("/api/v1/team1/akte/dokumente/" + dok + "/zuordnung-suchen")
                .then().statusCode(200);
    }

    private static String dokument(String haushalt) {
        String id = "DK-" + zufall();
        given().contentType(ContentType.JSON).body("""
                        {"dokumentId":"%s","herkunft":"UPLOAD","pflegehaushaltId":%s,"dateiname":"test.pdf"}
                        """.formatted(id, json(haushalt)))
                .when().post("/api/v1/team1/akte/dokumente").then().statusCode(200);
        return id;
    }

    private static String haushalt(String person) {
        String id = "PH-" + zufall();
        QuarkusTransaction.requiringNew().run(() -> {
            Pflegehaushalt h = new Pflegehaushalt();
            h.pflegehaushaltId = id;
            h.bezeichnung = "Testhaushalt " + person;
            h.personHinzufuegen(person + " " + id, Personenrolle.PFLEGEBEDUERFTIGE_PERSON);
            h.persist();
        });
        return id;
    }

    private static String vorgang(String haushalt, Vorgangszustand zustand, String bezugVorgangId) {
        String id = "VG-T1-" + zufall();
        QuarkusTransaction.requiringNew().run(() -> {
            Vorgang v = new Vorgang();
            v.vorgangId = id;
            v.pflegehaushalt = Pflegehaushalt.findeMitKennung(haushalt).orElseThrow();
            v.prozessbereich = Prozessbereich.TEAM1_ERSTATTUNG;
            v.bezugVorgangId = bezugVorgangId;
            v.zustandSetzen(zustand);
            v.persist();
        });
        return id;
    }

    private static String json(String wert) {
        return wert == null ? "null" : "\"" + wert + "\"";
    }

    private static String zufall() {
        return String.valueOf(ThreadLocalRandom.current().nextInt(100_000, 1_000_000));
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
