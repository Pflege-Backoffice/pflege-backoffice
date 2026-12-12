/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Jackson085
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.app;

import de.thi.pflegebackoffice.shared.fachmodell.Dokumentart;
import de.thi.pflegebackoffice.shared.fachmodell.Herkunft;
import de.thi.pflegebackoffice.shared.fachmodell.Personenrolle;
import de.thi.pflegebackoffice.shared.fachmodell.Vorgangszustand;
import de.thi.pflegebackoffice.shared.fachmodell.Zuordnungsstatus;
import de.thi.pflegebackoffice.team1.akte.model.Dokument;
import de.thi.pflegebackoffice.team1.akte.model.Pflegehaushalt;
import de.thi.pflegebackoffice.team1.akte.model.Vorgang;
import de.thi.pflegebackoffice.team1.erstattung.model.Nachweisbedarf;
import de.thi.pflegebackoffice.team1.erstattung.model.Nachweisquelle;
import de.thi.pflegebackoffice.team1.erstattung.model.Nachweisstatus;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import org.cibseven.bpm.engine.HistoryService;
import org.cibseven.bpm.engine.RuntimeService;
import org.cibseven.bpm.engine.TaskService;
import org.cibseven.bpm.engine.task.Task;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import static io.restassured.RestAssured.given;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** "Nachweise vervollstaendigen": Nachweis in der Akte pruefen und T1_NachweisePruefen. */
@QuarkusTest
class NachweisTest {

    @Inject
    RuntimeService runtimeService;

    @Inject
    HistoryService historyService;

    @Inject
    TaskService taskService;

    @Test
    void abgelegterNachweisWirdAnDenVorgangGehaengt() {
        String h = haushalt();
        String nachweis = dokument(h, Dokumentart.NACHWEIS, "verhinderungspflege", Zuordnungsstatus.ZUGEORDNET);
        String vorgangId = eroeffnen(dokument(h, Dokumentart.RECHNUNG, "verhinderungspflege", Zuordnungsstatus.ZUGEORDNET));

        given().contentType(ContentType.JSON).body("""
                        {"leistungsart":"verhinderungspflege","bezeichnung":"Nachweis Ersatzpflege","zweck":"Test"}
                        """)
                .when().post("/api/v1/team1/vorgaenge/" + vorgangId + "/nachweis-pruefen")
                .then().statusCode(200).body("nachweisVorhanden", is(true));

        QuarkusTransaction.requiringNew().run(() -> {
            Vorgang v = Vorgang.findeMitKennung(vorgangId).orElseThrow();
            Nachweisbedarf bedarf = Nachweisbedarf.fuerVorgang(v).get(0);
            assertEquals(Nachweisquelle.AKTE, bedarf.quelle);
            assertEquals(vorgangId, Dokument.findeMitKennung(nachweis).orElseThrow().vorgang.vorgangId);
        });
    }

    @Test
    void pflegehilfsmittelBrauchenKeinenNachweis() {
        String h = haushalt();
        String vorgangId = eroeffnen(dokument(h, Dokumentart.RECHNUNG, "pflegehilfsmittel", Zuordnungsstatus.ZUGEORDNET));
        String pi = starten(vorgangId, h);
        zielFestlegen(pi, "pflegehilfsmittel");

        await("Teilprozess beendet").atMost(Duration.ofSeconds(60)).pollInterval(Duration.ofMillis(300))
                .until(() -> historyService.createHistoricProcessInstanceQuery().processInstanceId(pi).finished().count() == 1);
        assertEquals("WEITER", historyService.createHistoricVariableInstanceQuery().processInstanceId(pi)
                .variableName("phasenStatus").singleResult().getValue());
    }

    @Test
    void fehlenderNachweisWirdAngefordert() {
        String h = haushalt();
        String vorgangId = eroeffnen(dokument(h, Dokumentart.RECHNUNG, "verhinderungspflege", Zuordnungsstatus.ZUGEORDNET));
        String pi = starten(vorgangId, h);
        zielFestlegen(pi, "verhinderungspflege");

        // Anforderung laeuft, der Vorgang wartet auf den Kunden
        await("Anforderung gestartet").atMost(Duration.ofSeconds(60)).pollInterval(Duration.ofMillis(300))
                .until(() -> runtimeService.createProcessInstanceQuery().superProcessInstanceId(pi).count() == 1);
        await("Vorgang wartet").atMost(Duration.ofSeconds(30)).pollInterval(Duration.ofMillis(300))
                .until(() -> QuarkusTransaction.requiringNew().call(() ->
                        Vorgang.findeMitKennung(vorgangId).orElseThrow().zustand) == Vorgangszustand.WARTET_AUF_KUNDE);
        assertEquals("Nachweis ueber Ersatzpflegeperson und Verhinderungszeitraum",
                runtimeService.getVariable(pi, "nachweisBezeichnung"));
        assertEquals(Nachweisstatus.ANGEFORDERT, bedarf(vorgangId).status);

        runtimeService.deleteProcessInstance(pi, "Test beendet", true, true);
    }

    @Test
    void unpassenderNachweisNachDerLetztenAnforderungIstNichtBeschaffbar() {
        String h = haushalt();
        String vorgangId = eroeffnen(dokument(h, Dokumentart.RECHNUNG, "verhinderungspflege", Zuordnungsstatus.ZUGEORDNET));
        pruefen(vorgangId, true);
        assertEquals(Nachweisstatus.OFFEN, bedarf(vorgangId).status);

        given().contentType(ContentType.JSON).body("""
                        {"vorgangId":"%s","fehlendeInfo":"Nachweis Ersatzpflege","anforderungFrist":"P3D","maxInfoErinnerungen":1}
                        """.formatted(vorgangId))
                .when().post("/api/v1/team1/akte/anforderungen").then().statusCode(200);
        assertEquals(Nachweisstatus.ANGEFORDERT, bedarf(vorgangId).status);

        // nachgereicht wurde nichts Passendes, eine weitere Anforderung ist nicht erlaubt
        pruefen(vorgangId, false);
        Nachweisbedarf b = bedarf(vorgangId);
        assertEquals(Nachweisstatus.NICHT_BESCHAFFBAR, b.status);
        assertEquals("NACHWEIS_NICHT_PASSEND", b.grund);
    }

    private static void pruefen(String vorgangId, boolean weitereErlaubt) {
        given().contentType(ContentType.JSON).body("""
                        {"leistungsart":"verhinderungspflege","bezeichnung":"Nachweis Ersatzpflege","zweck":"Test","weitereAnforderungErlaubt":%s}
                        """.formatted(weitereErlaubt))
                .when().post("/api/v1/team1/vorgaenge/" + vorgangId + "/nachweis-pruefen")
                .then().statusCode(200).body("nachweisVorhanden", is(false));
    }

    private static Nachweisbedarf bedarf(String vorgangId) {
        return QuarkusTransaction.requiringNew().call(() ->
                Nachweisbedarf.fuerVorgang(Vorgang.findeMitKennung(vorgangId).orElseThrow()).get(0));
    }

    private String starten(String vorgangId, String haushalt) {
        Map<String, Object> v = new HashMap<>();
        v.put("vorgangId", vorgangId);
        v.put("pflegehaushaltId", haushalt);
        v.put("dokumentId", "");
        v.put("leistungsart", "sonstige");
        v.put("betragCent", 12000L);
        v.put("gegenstelle", "Pflegekasse Muster");
        return runtimeService.startProcessInstanceByKey("T1_NachweisePruefen", v).getId();
    }

    private void zielFestlegen(String pi, String leistungsart) {
        Task ziel = await("Aufgabe Ziel").atMost(Duration.ofSeconds(30)).pollInterval(Duration.ofMillis(300))
                .until(() -> taskService.createTaskQuery().processInstanceId(pi).taskDefinitionKey("Ziel").singleResult(),
                        t -> t != null);
        taskService.complete(ziel.getId(), Map.of("leistungsart", leistungsart, "erwartetesErgebnis", "erstattung",
                "gegenstelle", "Pflegekasse Muster", "uebermittlungsweg", "simuliert_jms"));
    }

    private static String eroeffnen(String rechnung) {
        return given().contentType(ContentType.JSON).body("""
                        {"dokumentId":"%s","bezugVorgangId":null}
                        """.formatted(rechnung))
                .when().post("/api/v1/team1/vorgaenge")
                .then().statusCode(200).extract().path("vorgangId");
    }

    private static String dokument(String haushalt, Dokumentart art, String leistungsart, Zuordnungsstatus status) {
        String id = "DK-" + zufall();
        QuarkusTransaction.requiringNew().run(() -> {
            Dokument d = new Dokument();
            d.dokumentId = id;
            d.pflegehaushalt = Pflegehaushalt.findeMitKennung(haushalt).orElseThrow();
            d.herkunft = Herkunft.UPLOAD;
            d.dokumentart = art;
            d.zuordnungsstatus = status;
            d.daten.leistungsart = leistungsart;
            d.persist();
        });
        return id;
    }

    private static String haushalt() {
        String id = "PH-" + zufall();
        QuarkusTransaction.requiringNew().run(() -> {
            Pflegehaushalt h = new Pflegehaushalt();
            h.pflegehaushaltId = id;
            h.bezeichnung = "Testhaushalt " + id;
            h.pflegekasse = "Pflegekasse Muster";
            h.personHinzufuegen("Nora Nachweis " + id, Personenrolle.PFLEGEBEDUERFTIGE_PERSON);
            h.persist();
        });
        return id;
    }

    private static String zufall() {
        return String.valueOf(ThreadLocalRandom.current().nextInt(100_000, 1_000_000));
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
