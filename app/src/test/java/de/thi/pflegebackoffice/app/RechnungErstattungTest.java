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
import de.thi.pflegebackoffice.team1.erstattung.model.Abgleichstatus;
import de.thi.pflegebackoffice.team1.erstattung.model.Einreichung;
import de.thi.pflegebackoffice.team1.erstattung.model.Ergebnisabgleich;
import de.thi.pflegebackoffice.team1.erstattung.model.Freigabeergebnis;
import de.thi.pflegebackoffice.team1.erstattung.model.Rueckmeldung;
import de.thi.pflegebackoffice.team1.erstattung.model.Versandstatus;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import org.apache.camel.ConsumerTemplate;
import org.cibseven.bpm.engine.HistoryService;
import org.cibseven.bpm.engine.ManagementService;
import org.cibseven.bpm.engine.RuntimeService;
import org.cibseven.bpm.engine.TaskService;
import org.cibseven.bpm.engine.runtime.Job;
import org.cibseven.bpm.engine.task.Task;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import static io.restassured.RestAssured.given;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** T1_RechnungErstattung von der Rechnung bis zum Abschluss; Team 2 und 3 ueber den Simulations-Endpunkt. */
@QuarkusTest
class RechnungErstattungTest {

    @Inject
    RuntimeService runtimeService;

    @Inject
    HistoryService historyService;

    @Inject
    TaskService taskService;

    @Inject
    ManagementService managementService;

    @Inject
    ConsumerTemplate consumer;

    @Test
    void erstattungLaeuftBisZumErfolgreichenAbschluss() {
        String h = haushalt();
        String pi = starten(h, rechnung(h));
        String vorgangId = (String) await("Vorgang eroeffnet").atMost(Duration.ofSeconds(30)).pollInterval(Duration.ofMillis(300))
                .until(() -> runtimeService.getVariable(pi, "vorgangId"), v -> v != null);

        // Schritt 4: Ziel und Gegenstelle; Pflegehilfsmittel brauchen keinen Nachweis
        aufgabeErledigen(vorgangId, "Ziel", Map.of("leistungsart", "pflegehilfsmittel", "betragCent", 12000L,
                "erwartetesErgebnis", "erstattung", "gegenstelle", "Pflegekasse Muster", "uebermittlungsweg", "simuliert_jms"));

        // Schritte 7-8: Happy Path, der Kunde gibt immer frei

        // Schritt 9: Kommunikationsauftrag an Team 3, danach ist die Einreichung protokolliert
        String auftrag = nachrichtFuer("team1_Kommunikationsauftrag_team3", vorgangId);
        assertTrue(auftrag.contains("\"auftrag\":\"einreichung\""), auftrag);
        // Schritt 10: Team 3 meldet die Antwort
        wartetAuf("AntwortEingegangen", vorgangId);
        simulieren("ANTWORT_EINGEGANGEN", h, vorgangId, Map.of("antwortTyp", "BESTAETIGUNG", "text", "Erstattung bewilligt"));

        // Schritt 12: Ergebnis festhalten und abgleichen
        aufgabeErledigen(vorgangId, "Festhalten", Map.of("tatsaechlichesErgebnis", "erstattung", "betragErstattetCent", 12000L));

        await("Vorgang geschlossen").atMost(Duration.ofSeconds(60)).pollInterval(Duration.ofMillis(300))
                .until(() -> historyService.createHistoricProcessInstanceQuery().processInstanceId(pi).finished().count() == 1);
        QuarkusTransaction.requiringNew().run(() -> {
            Vorgang v = Vorgang.findeMitKennung(vorgangId).orElseThrow();
            assertEquals(Vorgangszustand.ERFOLGREICH_ABGESCHLOSSEN, v.zustand);
            Einreichung e = Einreichung.fuerVorgang(v).get(0);
            assertEquals(Freigabeergebnis.FREIGEGEBEN, e.freigabe);
            assertEquals(Versandstatus.VERSANDT, e.versandStatus);
            assertNotNull(e.versandtAm);
            assertEquals(1, e.anlagen.size());
            assertEquals(1, Rueckmeldung.fuerEinreichung(e).size());
            assertEquals(Abgleichstatus.ENTSPRICHT, Ergebnisabgleich.fuerVorgang(v).orElseThrow().abgleichStatus);
        });
    }

    @Test
    void abgelaufeneAntwortfristGehtZurPruefstelle() {
        String h = haushalt();
        String pi = starten(h, rechnung(h));
        String vorgangId = (String) await("Vorgang eroeffnet").atMost(Duration.ofSeconds(30)).pollInterval(Duration.ofMillis(300))
                .until(() -> runtimeService.getVariable(pi, "vorgangId"), v -> v != null);
        aufgabeErledigen(vorgangId, "Ziel", Map.of("leistungsart", "pflegehilfsmittel", "erwartetesErgebnis", "erstattung",
                "gegenstelle", "Pflegekasse Muster", "uebermittlungsweg", "simuliert_jms"));
        nachrichtFuer("team1_Kommunikationsauftrag_team3", vorgangId);

        // Antwortfrist laeuft ab -> Timer-Randereignis an "Antwort von Team 3 abwarten"
        Job timer = await("Antwortfrist").atMost(Duration.ofSeconds(30)).pollInterval(Duration.ofMillis(300))
                .until(() -> managementService.createJobQuery().timers().activityId("BndKeineAntwort")
                        .processInstanceId(einreichenInstanz(vorgangId)).singleResult(), j -> j != null);
        managementService.executeJob(timer.getId());
        aufgabeErledigen(vorgangId, "Klaerung", Map.of("klaerungErgebnis", "uebergeben"));

        await("Vorgang geschlossen").atMost(Duration.ofSeconds(60)).pollInterval(Duration.ofMillis(300))
                .until(() -> historyService.createHistoricProcessInstanceQuery().processInstanceId(pi).finished().count() == 1);
        QuarkusTransaction.requiringNew().run(() -> {
            Vorgang v = Vorgang.findeMitKennung(vorgangId).orElseThrow();
            assertEquals(Vorgangszustand.UEBERGEBEN, v.zustand);
            assertEquals("KEINE_ANTWORT_DER_GEGENSTELLE", v.abschlussgrund);
            Rueckmeldung r = Rueckmeldung.fuerEinreichung(Einreichung.fuerVorgang(v).get(0)).get(0);
            assertEquals("KEINE_ANTWORT", r.antwortTyp.name());
        });
    }

    @Test
    void abbruchNachDemVersandSchicktRuecknahmeAnTeam3() {
        String h = haushalt();
        String pi = starten(h, rechnung(h));
        String vorgangId = (String) await("Vorgang eroeffnet").atMost(Duration.ofSeconds(30)).pollInterval(Duration.ofMillis(300))
                .until(() -> runtimeService.getVariable(pi, "vorgangId"), v -> v != null);
        aufgabeErledigen(vorgangId, "Ziel", Map.of("leistungsart", "pflegehilfsmittel", "erwartetesErgebnis", "erstattung",
                "gegenstelle", "Pflegekasse Muster", "uebermittlungsweg", "simuliert_jms"));
        nachrichtFuer("team1_Kommunikationsauftrag_team3", vorgangId);
        wartetAuf("AntwortEingegangen", vorgangId);

        // Kunde bricht ab, waehrend die Phase auf die Antwort wartet
        runtimeService.createMessageCorrelation("VorgangAbbrechen").processInstanceId(pi).correlate();

        String ruecknahme = nachrichtFuer("team1_Kommunikationsauftrag_team3", vorgangId);
        assertTrue(ruecknahme.contains("\"auftrag\":\"ruecknahme\""), ruecknahme);
        await("Vorgang geschlossen").atMost(Duration.ofSeconds(60)).pollInterval(Duration.ofMillis(300))
                .until(() -> historyService.createHistoricProcessInstanceQuery().processInstanceId(pi).finished().count() == 1);
        QuarkusTransaction.requiringNew().run(() -> {
            Vorgang v = Vorgang.findeMitKennung(vorgangId).orElseThrow();
            assertEquals(Vorgangszustand.ABGEBROCHEN, v.zustand);
            assertEquals("KUNDE_BRICHT_AB", v.abschlussgrund);
        });
    }

    private String starten(String haushalt, String rechnung) {
        return runtimeService.createMessageCorrelation("NeueRechnungZugeordnet")
                .setVariables(Map.of("dokumentId", rechnung, "pflegehaushaltId", haushalt, "herkunft", "Upload",
                        "leistungsart", "pflegehilfsmittel", "betragCent", 12000L, "nachweisBeigefuegt", false))
                .correlateStartMessage().getId();
    }

    private void aufgabeErledigen(String vorgangId, String aufgabe, Map<String, Object> variablen) {
        Task t = await("Aufgabe " + aufgabe).atMost(Duration.ofSeconds(30)).pollInterval(Duration.ofMillis(300))
                .until(() -> taskService.createTaskQuery().taskDefinitionKey(aufgabe).processVariableValueEquals("vorgangId", vorgangId)
                        .singleResult(), x -> x != null);
        taskService.complete(t.getId(), variablen);
    }

    // erst simulieren, wenn der Prozess auf die Nachricht wartet
    private void wartetAuf(String nachricht, String vorgangId) {
        await("wartet auf " + nachricht).atMost(Duration.ofSeconds(30)).pollInterval(Duration.ofMillis(300))
                .until(() -> runtimeService.createExecutionQuery().messageEventSubscriptionName(nachricht)
                        .processVariableValueEquals("vorgangId", vorgangId).count() == 1);
    }

    private static void simulieren(String typ, String haushalt, String vorgangId, Map<String, Object> nutzdaten) {
        given().contentType(ContentType.JSON).body(Map.of("ereignisId", "EV-" + UUID.randomUUID(), "ereignistyp", typ,
                        "zeitpunkt", Instant.now().toString(), "quelle", "simulation-test", "pflegehaushaltId", haushalt,
                        "vorgangId", vorgangId, "schemaVersion", "1.0", "nutzdaten", nutzdaten))
                .when().post("/api/v1/team1/simulation/ereignisse")
                .then().statusCode(202);
    }

    private String einreichenInstanz(String vorgangId) {
        var pi = runtimeService.createProcessInstanceQuery().processDefinitionKey("T1_Einreichen")
                .variableValueEquals("vorgangId", vorgangId).singleResult();
        return pi == null ? "-" : pi.getId();
    }

    private String nachrichtFuer(String queue, String vorgangId) {
        String body = consumer.receiveBody("activemq:queue:" + queue + "?selector=vorgangId='" + vorgangId + "'",
                Duration.ofSeconds(30).toMillis(), String.class);
        assertNotNull(body, "keine Nachricht fuer " + vorgangId + " in " + queue);
        return body;
    }

    private static String rechnung(String haushalt) {
        String id = "DK-" + zufall();
        QuarkusTransaction.requiringNew().run(() -> {
            Dokument d = new Dokument();
            d.dokumentId = id;
            d.herkunft = Herkunft.UPLOAD;
            d.pflegehaushalt = Pflegehaushalt.findeMitKennung(haushalt).orElseThrow();
            d.dokumentart = Dokumentart.RECHNUNG;
            d.zuordnungsstatus = Zuordnungsstatus.ZUGEORDNET;
            d.daten.leistungsart = "pflegehilfsmittel";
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
            h.personHinzufuegen("Erna Erstattung " + id, Personenrolle.PFLEGEBEDUERFTIGE_PERSON);
            h.persist();
        });
        return id;
    }

    private static String zufall() {
        return String.valueOf(ThreadLocalRandom.current().nextInt(100_000, 1_000_000));
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
