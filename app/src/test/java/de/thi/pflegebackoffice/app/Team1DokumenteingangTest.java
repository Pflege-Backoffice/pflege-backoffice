/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Tests fuer die Fachlichkeit aus den DPE-Modellen
 * Geaendert: @Johannes-01 (KI-generiert, Claude Code) – Team 2/3 per REST, Tests fuer POST /dokumentuebergaben
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.app;

import de.thi.pflegebackoffice.shared.fachmodell.Dokumentart;
import de.thi.pflegebackoffice.shared.fachmodell.Personenrolle;
import de.thi.pflegebackoffice.shared.fachmodell.Prozessbereich;
import de.thi.pflegebackoffice.shared.fachmodell.Vorgangszustand;
import de.thi.pflegebackoffice.shared.fachmodell.Zuordnungsstatus;
import de.thi.pflegebackoffice.shared.nachricht.Ereignistyp;
import de.thi.pflegebackoffice.team1.akte.model.Dokument;
import de.thi.pflegebackoffice.team1.akte.model.Ereignisprotokoll;
import de.thi.pflegebackoffice.team1.akte.model.Pflegehaushalt;
import de.thi.pflegebackoffice.team1.akte.model.Vorgang;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import jakarta.inject.Inject;
import org.apache.camel.ProducerTemplate;
import org.awaitility.core.ConditionTimeoutException;
import org.cibseven.bpm.engine.HistoryService;
import org.cibseven.bpm.engine.ManagementService;
import org.cibseven.bpm.engine.RepositoryService;
import org.cibseven.bpm.engine.RuntimeService;
import org.cibseven.bpm.engine.TaskService;
import org.cibseven.bpm.engine.runtime.Job;
import org.cibseven.bpm.engine.runtime.ProcessInstance;
import org.cibseven.bpm.engine.task.Task;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

import static io.restassured.RestAssured.given;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Ende-zu-Ende-Tests des Team-1-Dokumenteingangs gegen MySQL und ActiveMQ, vom Upload ueber Erkennung
 * und Zuordnung bis zur Akte. Kennungen sind zufaellig, weil die Engine-Tabellen zwischen Laeufen bestehen bleiben.
 */
@QuarkusTest
class Team1DokumenteingangTest {

    private static final Duration MAX_WARTEZEIT = Duration.ofSeconds(60);

    @Inject
    RuntimeService runtimeService;

    @Inject
    TaskService taskService;

    @Inject
    HistoryService historyService;

    @Inject
    ManagementService managementService;

    @Inject
    RepositoryService repositoryService;

    @Inject
    ProducerTemplate producer;

    @Inject
    TeamAufrufe teams;

    @Test
    void nachweisWirdImHaushaltAbgelegt() {
        String haushalt = haushaltAnlegen("Erika Muster");
        String dokumentId = "DK-" + zufall();
        String eingang = eingangStarten(dokumentId, haushalt);

        Task erfassen = warteAufErfassen(eingang);
        // KI-GENERIERT START (Claude Code, Anthropic) – @Jackson085: Ergebnis kommt ueber Queue und Camel (E-T1-020)
        assertEquals("VORSCHLAG", taskService.getVariable(erfassen.getId(), "erkennungStatus"),
                "KI-Mock hat ueber Queue und Camel geliefert");
        assertEquals("Pflegedienst Sonnenschein GmbH", taskService.getVariable(erfassen.getId(), "absender"));
        assertEquals(1L, taskService.getVariable(erfassen.getId(), "erkennungVersuche"));
        // KI-GENERIERT ENDE (Claude Code, Anthropic)
        taskService.complete(erfassen.getId(), daten("NACHWEIS", true, 0L, "Erika Muster"));

        warteAufEnde(eingang, "EndAbschlussNachweis");
        warte("Meldung in der Akte", () -> protokollEintraege(haushalt, Ereignistyp.DOKUMENTENZUORDNUNG_GEMELDET) == 1 ? true : null);
        Dokument d = dokument(dokumentId);
        assertEquals(Zuordnungsstatus.ZUGEORDNET, d.zuordnungsstatus);
        assertEquals(Dokumentart.NACHWEIS, d.dokumentart);
        assertEquals(haushalt, d.pflegehaushalt.pflegehaushaltId);
        // Sendeaufgaben -> REST-Aufrufe an Team 2 und 3 (Mocks)
        Map<String, Object> anTeam2 = teams.team2("/benachrichtigungen", "dokumentId", dokumentId);
        assertEquals("EINGANG_ABGESCHLOSSEN", anTeam2.get("anlass"), anTeam2.toString());
        assertEquals("NACHWEIS_ABGELEGT", anTeam2.get("abschlussgrund"), anTeam2.toString());
        Map<String, Object> zuordnung = teams.team3("/meldungen", "dokumentId", dokumentId,
                "ereignistyp", "DOKUMENTENZUORDNUNG_GEMELDET");
        assertEquals("DOKUMENTENZUORDNUNG_GEMELDET", zuordnung.get("ereignistyp"), zuordnung.toString());
        assertEquals("NACHWEIS_ABGELEGT", zuordnung.get("abschlussgrund"), zuordnung.toString());
    }

    // KI-GENERIERT START (Claude Code, Anthropic) – @Jackson085: echter T1_RechnungErstattung statt Platzhalter
    @Test
    void rechnungEroeffnetDenErstattungsvorgang() {
        String haushalt = haushaltAnlegen("Max Beispiel");
        String dokumentId = "DK-" + zufall();
        String eingang = eingangStarten(dokumentId, haushalt);
        taskService.complete(warteAufErfassen(eingang).getId(), daten("RECHNUNG", true, 12450L, "Max Beispiel"));
        warteAufEnde(eingang, "EndRechnung");

        // Vorgang in der Akte eroeffnet, die Rechnung haengt daran
        String vorgangId = warte("Vorgang eroeffnet", () -> QuarkusTransaction.requiringNew().call(() ->
                Dokument.findeMitKennung(dokumentId).map(d -> d.vorgang == null ? null : d.vorgang.vorgangId).orElse(null)));
        assertTrue(vorgangId.startsWith("VG-T1-"), vorgangId);
        assertEquals(Vorgangszustand.NEU, vorgang(vorgangId).zustand);

        // ... und Team 2 und Team 3 synchron per REST gemeldet (Platzhalter-Endpunkte antworten 200)
        String instanz = runtimeService.createProcessInstanceQuery().processDefinitionKey("T1_RechnungErstattung")
                .variableValueEquals("dokumentId", dokumentId).singleResult().getId();
        warte("Eroeffnung an Team 3 gesendet", () -> historyService.createHistoricActivityInstanceQuery()
                .processInstanceId(instanz).activityId("EroeffnetTeam3").finished().count() > 0 ? true : null);

        // Der Vorgang laeuft weiter (Phasen noch simuliert) - fuer andere Tests entfernen
        runtimeService.createProcessInstanceQuery().processDefinitionKey("T1_RechnungErstattung")
                .variableValueEquals("dokumentId", dokumentId).list()
                .forEach(pi -> runtimeService.deleteProcessInstance(pi.getId(), "Test", true, true, true));
    }
    // KI-GENERIERT ENDE (Claude Code, Anthropic)

    @Test
    void unlesbaresDokumentOhneNeueKopieGehtAnDieKlaerungsstelle() throws Exception {
        String haushalt = haushaltAnlegen("Paula Probe");
        String dokumentId = "DK-" + zufall();
        String eingang = eingangStarten(dokumentId, haushalt);
        taskService.complete(warteAufErfassen(eingang).getId(), daten("RECHNUNG", false, 0L, "Paula Probe"));

        // Eingang fordert eine lesbare Kopie an und wartet am Nachrichten-Zwischenereignis
        String anforderung = warte("Anforderung wartet", () -> {
            ProcessInstance pi = runtimeService.createProcessInstanceQuery()
                    .superProcessInstanceId(eingang).processDefinitionKey("T1_InformationAnfordern").singleResult();
            return pi != null && runtimeService.createEventSubscriptionQuery().processInstanceId(pi.getId())
                    .eventName("UnterlagenNichtVorhanden").count() == 1 ? pi.getId() : null;
        });

        // Kunde meldet im Portal: Kopie gibt es nicht -> REST -> Queue -> Camel korreliert an das Zwischenereignis
        given().contentType(ContentType.JSON).body("""
                        {"ereignisId":"ER-%s","ereignistyp":"UNTERLAGEN_NICHT_VORHANDEN","zeitpunkt":"%s",
                         "quelle":"kundenportal","pflegehaushaltId":"%s","schemaVersion":"1.0",
                         "nutzdaten":{"dokumentId":"%s","grund":"Original nicht mehr vorhanden"}}
                        """.formatted(UUID.randomUUID(), Instant.now(), haushalt, dokumentId))
                .when().post("/api/v1/team1/unterlagen-nicht-vorhanden")
                .then().statusCode(202);

        warteAufEnde(anforderung, "EndNicht");
        warteAufEnde(eingang, "EndAbschluss");
        Path xml = Path.of("target/team1/klaerungsstelle", dokumentId + ".xml");
        warte("XML-Datei fuer die Klaerungsstelle", () -> Files.exists(xml) ? true : null);
        String inhalt = Files.readString(xml);
        assertTrue(inhalt.contains("<ereignistyp>DOKUMENTENZUORDNUNG_GEMELDET</ereignistyp>"), inhalt);
        assertTrue(inhalt.contains("<abschlussgrund>DOKUMENT_NICHT_LESBAR</abschlussgrund>"), inhalt);
        Dokument d = dokument(dokumentId);
        assertEquals(Zuordnungsstatus.UEBERGEBEN, d.zuordnungsstatus);
        assertEquals("DOKUMENT_NICHT_LESBAR", d.abschlussgrund);
        assertEquals(1L, protokollEintraege(haushalt, Ereignistyp.UNTERLAGEN_NICHT_VORHANDEN));
    }

    @Test
    void neueKopieMitGleicherDokumentnummerSetztDenEingangFort() {
        String haushalt = haushaltAnlegen("Karl Kopie");
        String dokumentId = "DK-" + zufall();
        String eingang = eingangStarten(dokumentId, haushalt);
        taskService.complete(warteAufErfassen(eingang).getId(), daten("NACHWEIS", false, 0L, "Karl Kopie"));

        String anforderung = warte("Anforderung wartet", () -> {
            ProcessInstance pi = runtimeService.createProcessInstanceQuery()
                    .superProcessInstanceId(eingang).processDefinitionKey("T1_InformationAnfordern").singleResult();
            return pi != null && runtimeService.createEventSubscriptionQuery().processInstanceId(pi.getId())
                    .eventName("UnterlagenEingegangen").count() == 1 ? pi.getId() : null;
        });

        // Posteingang schickt die neue Kopie direkt in die Queue - gleiche Dokumentnummer
        producer.sendBody("activemq:queue:team1.eingang", """
                {"ereignisId":"ER-%s","ereignistyp":"DOKUMENT_EINGEGANGEN","zeitpunkt":"%s",
                 "quelle":"posteingang","pflegehaushaltId":"%s","schemaVersion":"1.0",
                 "nutzdaten":{"dokumentId":"%s","herkunft":"ERFASSUNG","dateiname":"kopie.pdf"}}
                """.formatted(UUID.randomUUID(), Instant.now(), haushalt, dokumentId));

        warteAufEnde(anforderung, "EndOk");
        taskService.complete(warteAufErfassen(eingang).getId(), daten("NACHWEIS", true, 0L, "Karl Kopie"));
        warteAufEnde(eingang, "EndAbschlussNachweis");
        assertEquals(1L, historyService.createHistoricProcessInstanceQuery()
                .processDefinitionKey("T1_Dokumenteingang").processInstanceBusinessKey(dokumentId).count(),
                "kein zweiter Eingang fuer dieselbe Dokumentnummer");
        assertEquals(Zuordnungsstatus.ZUGEORDNET, dokument(dokumentId).zuordnungsstatus);
    }

    @Test
    void nichtVorhandenOhneAnforderungWirdAbgelehnt() {
        given().contentType(ContentType.JSON).body("""
                        {"ereignisId":"ER-%s","ereignistyp":"UNTERLAGEN_NICHT_VORHANDEN","zeitpunkt":"%s",
                         "quelle":"kundenportal","pflegehaushaltId":"PH-0001","schemaVersion":"1.0",
                         "nutzdaten":{"grund":"weder Dokument noch Vorgang angegeben"}}
                        """.formatted(UUID.randomUUID(), Instant.now()))
                .when().post("/api/v1/team1/unterlagen-nicht-vorhanden")
                .then().statusCode(400);
    }

    @Test
    void nachgereichterNachweisSetztDieWartendeAnforderungFort() {
        String haushalt = haushaltAnlegen("Hans Nachweis");
        String vorgangId = "VG-T1-" + zufall();
        QuarkusTransaction.requiringNew().run(() -> {
            Vorgang v = new Vorgang();
            v.vorgangId = vorgangId;
            v.pflegehaushalt = Pflegehaushalt.findeMitKennung(haushalt).orElseThrow();
            v.prozessbereich = Prozessbereich.TEAM1_ERSTATTUNG;
            v.zustand = Vorgangszustand.IN_BEARBEITUNG;
            v.persist();
        });
        Map<String, Object> anforderungVariablen = new HashMap<>();
        anforderungVariablen.put("vorgangId", vorgangId);
        anforderungVariablen.put("pflegehaushaltId", haushalt);
        anforderungVariablen.put("dokumentId", "DK-" + zufall());
        anforderungVariablen.put("fehlendeInfo", "Leistungsnachweis");
        anforderungVariablen.put("anforderungZweck", "Ohne Nachweis keine Erstattung.");
        anforderungVariablen.put("nachweisFrist", "P3D");
        anforderungVariablen.put("maxInfoErinnerungen", 1L);
        String anforderung = runtimeService.startProcessInstanceByKey("T1_InformationAnfordern", anforderungVariablen).getId();
        warte("Anforderung wartet", () -> runtimeService.createEventSubscriptionQuery().processInstanceId(anforderung)
                .eventName("UnterlagenEingegangen").count() == 1 ? anforderung : null);
        assertEquals(Vorgangszustand.WARTET_AUF_KUNDE, vorgang(vorgangId).zustand);

        String dokumentId = "DK-" + zufall();
        String eingang = eingangStarten(dokumentId, haushalt);
        taskService.complete(warteAufErfassen(eingang).getId(), daten("NACHWEIS", true, 0L, "Hans Nachweis"));

        warteAufEnde(eingang, "EndAbschlussBestehend");
        warteAufEnde(anforderung, "EndOk");
        assertEquals(Vorgangszustand.IN_BEARBEITUNG, vorgang(vorgangId).zustand);
        Dokument d = dokument(dokumentId);
        assertEquals(Zuordnungsstatus.BESTEHENDER_VORGANG, d.zuordnungsstatus);
        assertEquals(vorgangId, QuarkusTransaction.requiringNew().call(
                () -> Dokument.findeMitKennung(dokumentId).orElseThrow().vorgang.vorgangId));
    }

    @Test
    void dokumentOhneWartendeAnforderungSetztHinweisImVorgang() {
        String haushalt = haushaltAnlegen("Hilde Hinweis");
        String vorgangId = vorgangAnlegen(haushalt, Vorgangszustand.IN_BEARBEITUNG, null, null);
        String dokumentId = "DK-" + zufall();
        String eingang = uebergabeStarten(dokumentId, haushalt, vorgangId, "RECHNUNG");
        taskService.complete(warteAufErfassen(eingang).getId(), daten("RECHNUNG", true, 4200L, "Hilde Hinweis"));

        warteAufEnde(eingang, "EndAbschlussBestehend");
        assertEquals(1L, historyService.createHistoricActivityInstanceQuery()
                .processInstanceId(eingang).activityId("HinweisSetzen").finished().count());
        String hinweis = vorgang(vorgangId).hinweis;
        assertNotNull(hinweis);
        assertTrue(hinweis.contains(dokumentId), hinweis);
    }

    @Test
    void nachweisZuGeschlossenemVorgangGehtAnDieSachbearbeitung() {
        String haushalt = haushaltAnlegen("Gerda Geschlossen");
        String bezug = "VG-T2-" + zufall();
        String vorgangId = vorgangAnlegen(haushalt, Vorgangszustand.ERFOLGLOS_ABGESCHLOSSEN, bezug,
                "NACHWEIS_NICHT_BESCHAFFBAR");
        String dokumentId = "DK-" + zufall();
        String eingang = uebergabeStarten(dokumentId, haushalt, bezug, "NACHWEIS");
        taskService.complete(warteAufErfassen(eingang).getId(), daten("NACHWEIS", true, 0L, "Gerda Geschlossen"));

        Task pruefen = warte("Aufgabe NwPruefen", () -> taskService.createTaskQuery()
                .processInstanceId(eingang).taskDefinitionKey("NwPruefen").singleResult());
        String hinweis = (String) runtimeService.getVariable(eingang, "geschlossenerVorgangHinweis");
        assertTrue(hinweis.contains(vorgangId) && hinweis.contains(dokumentId), hinweis);
        taskService.complete(pruefen.getId(), Map.of("nachweisVermerk", "Rechnung wird neu eingereicht"));

        warteAufEnde(eingang, "EndAbschlussNachweis");
        assertEquals("NACHWEIS_ZU_GESCHLOSSENEM_VORGANG", dokument(dokumentId).abschlussgrund);
    }

    @Test
    void anforderungWartetAuchWaehrendDerErinnerung() {
        String haushalt = haushaltAnlegen("Erna Erinnerung");
        String vorgangId = vorgangAnlegen(haushalt, Vorgangszustand.IN_BEARBEITUNG, null, null);
        Map<String, Object> variablen = new HashMap<>();
        variablen.put("vorgangId", vorgangId);
        variablen.put("pflegehaushaltId", haushalt);
        variablen.put("dokumentId", "DK-" + zufall());
        variablen.put("fehlendeInfo", "Leistungsnachweis");
        variablen.put("anforderungZweck", "Ohne Nachweis keine Erstattung.");
        variablen.put("nachweisFrist", "PT3S");
        variablen.put("maxInfoErinnerungen", 3L);
        String anforderung = runtimeService.startProcessInstanceByKey("T1_InformationAnfordern", variablen).getId();
        assertEquals("PT12S", warte("endgueltige Frist",
                () -> (String) runtimeService.getVariable(anforderung, "anforderungEndFrist")));

        // Nach der Erinnerung wartet die Empfangsaufgabe weiter, die Unterlage geht nicht verloren
        warte("Erinnerung versandt", () -> historyService.createHistoricActivityInstanceQuery()
                .processInstanceId(anforderung).activityId("Erinnern").finished().count() >= 1 ? true : null);
        assertEquals(1L, runtimeService.createEventSubscriptionQuery().processInstanceId(anforderung)
                .eventName("UnterlagenEingegangen").count());
        given().contentType(ContentType.JSON).body("{\"dokumentId\":\"DK-1\",\"dokumentart\":\"NACHWEIS\"}")
                .when().post("/api/v1/team1/eingang/vorgaenge/" + vorgangId + "/fortsetzen")
                .then().statusCode(200).body("fortgesetzt", org.hamcrest.Matchers.is(true));
        warteAufEnde(anforderung, "EndOk");
    }

    @Test
    void posteingangAlsXmlDateiStartetDenEingang() throws Exception {
        String haushalt = haushaltAnlegen("Petra Post");
        String dokumentId = "DK-" + zufall();
        Path ordner = Path.of("target/team1/posteingang");
        Files.createDirectories(ordner);
        Path tmp = Files.writeString(ordner.resolve(dokumentId + ".tmp"), """
                <ereignis><ereignisId>ER-%s</ereignisId><ereignistyp>DOKUMENT_EINGEGANGEN</ereignistyp>
                <zeitpunkt>%s</zeitpunkt><quelle>posteingang</quelle><pflegehaushaltId>%s</pflegehaushaltId>
                <schemaVersion>1.0</schemaVersion>
                <nutzdaten><dokumentId>%s</dokumentId><herkunft>ERFASSUNG</herkunft><dateiname>brief.pdf</dateiname></nutzdaten>
                </ereignis>
                """.formatted(UUID.randomUUID(), Instant.now(), haushalt, dokumentId));
        Files.move(tmp, ordner.resolve(dokumentId + ".xml"));   // erst vollstaendig, dann sichtbar fuer Camel

        String eingang = warte("Eingang " + dokumentId, () -> {
            ProcessInstance pi = runtimeService.createProcessInstanceQuery()
                    .processDefinitionKey("T1_Dokumenteingang").processInstanceBusinessKey(dokumentId).singleResult();
            return pi == null ? null : pi.getId();
        });
        assertEquals("ERFASSUNG", runtimeService.getVariable(eingang, "herkunft"));
    }

    // ---------- POST /api/v1/team1/dokumentuebergaben (Team 2/3 -> Team 1, E-010) ----------

    @Test
    void uebergabeVonTeam3_startetEingangUndProtokolliertMitAbsenderVorgang() {
        String haushalt = haushaltAnlegen("Tom Team3");
        String dokumentId = "DK-" + zufall();
        String absender = "VG-T3-" + zufall();
        uebergeben("""
                {"dokumentId":"%s","pflegehaushaltId":"%s","herkunft":"TEAM3","dokumentart":"NACHWEIS",
                 "bezeichnung":"Liefernachweis","absenderVorgangId":"%s","dateiname":"nachweis.pdf"}
                """.formatted(dokumentId, haushalt, absender))
                .statusCode(200).body("dokumentId", equalTo(dokumentId));

        // synchron verarbeitet: der Eingang laeuft schon, wenn die Antwort da ist
        ProcessInstance eingang = runtimeService.createProcessInstanceQuery()
                .processDefinitionKey("T1_Dokumenteingang").processInstanceBusinessKey(dokumentId).singleResult();
        assertNotNull(eingang, "Eingang sofort gestartet");
        assertEquals("TEAM3", runtimeService.getVariable(eingang.getId(), "herkunft"));
        // ohne bezugVorgangId wird der Vorgang des Senders zum Bezugsvorgang
        assertEquals(absender, runtimeService.getVariable(eingang.getId(), "bezugVorgangId"));

        // Team 1 legt den Ereignisrahmen selbst an (Absender aus herkunft, vorgangId = absenderVorgangId)
        Ereignisprotokoll p = QuarkusTransaction.requiringNew().call(() -> Ereignisprotokoll
                .find("pflegehaushaltId = ?1 and ereignistyp = ?2", haushalt,
                        Ereignistyp.RECHNUNG_ODER_NACHWEIS_UEBERGEBEN).singleResult());
        assertEquals("team3-abwesenheit", p.quelle);
        assertEquals(absender, p.vorgangId);
        assertTrue(p.ereignisId.startsWith("ER-"), p.ereignisId);
        assertTrue(p.nutzdatenJson.contains(dokumentId), p.nutzdatenJson);
    }

    @Test
    void ungueltigeUebergaben_werdenMit400AbgewiesenUndStartenNichts() {
        String dokumentId = "DK-" + zufall();
        List<String> rumpfe = List.of(
                // Pflichtfelder fehlen
                "{\"pflegehaushaltId\":\"PH-0001\",\"herkunft\":\"TEAM2\",\"dokumentart\":\"RECHNUNG\"}",
                "{\"dokumentId\":\"%s\",\"herkunft\":\"TEAM2\",\"dokumentart\":\"RECHNUNG\"}",
                "{\"dokumentId\":\"%s\",\"pflegehaushaltId\":\" \",\"herkunft\":\"TEAM2\",\"dokumentart\":\"RECHNUNG\"}",
                "{\"dokumentId\":\"%s\",\"pflegehaushaltId\":\"PH-0001\",\"dokumentart\":\"RECHNUNG\"}",
                "{\"dokumentId\":\"%s\",\"pflegehaushaltId\":\"PH-0001\",\"herkunft\":\"TEAM2\"}",
                // herkunft ist kein Team bzw. unbekannt
                "{\"dokumentId\":\"%s\",\"pflegehaushaltId\":\"PH-0001\",\"herkunft\":\"UPLOAD\",\"dokumentart\":\"RECHNUNG\"}",
                "{\"dokumentId\":\"%s\",\"pflegehaushaltId\":\"PH-0001\",\"herkunft\":\"TEAM9\",\"dokumentart\":\"RECHNUNG\"}",
                // unbekannte Dokumentart, kaputtes JSON, leerer Rumpf
                "{\"dokumentId\":\"%s\",\"pflegehaushaltId\":\"PH-0001\",\"herkunft\":\"TEAM2\",\"dokumentart\":\"BRIEF\"}",
                "{\"dokumentId\":\"%s\",",
                "");
        for (String rumpf : rumpfe) {
            uebergeben(rumpf.replace("%s", dokumentId)).statusCode(400);
        }
        assertEquals(0L, runtimeService.createProcessInstanceQuery()
                .processInstanceBusinessKey(dokumentId).count(), "kein Eingang gestartet");
    }

    @Test
    void doppelteUebergabe_wirdMit409Abgewiesen() {
        String haushalt = haushaltAnlegen("Doris Doppelt");
        String dokumentId = "DK-" + zufall();
        uebergabeStarten(dokumentId, haushalt, "VG-T2-" + zufall(), "RECHNUNG");

        // dieselbe Uebergabe noch einmal (z. B. Wiederholung nach Zeitueberschreitung beim Aufrufer)
        uebergeben(uebergabeRumpf(dokumentId, haushalt, "RECHNUNG")).statusCode(409);
        assertEquals(1L, runtimeService.createProcessInstanceQuery().processDefinitionKey("T1_Dokumenteingang")
                .processInstanceBusinessKey(dokumentId).count(), "weiterhin genau ein Eingang");
        assertEquals(1L, protokollEintraege(haushalt, Ereignistyp.RECHNUNG_ODER_NACHWEIS_UEBERGEBEN),
                "abgewiesene Uebergabe nicht protokolliert");
    }

    @Test
    void uebergabeNachAbgeschlossenemEingang_wirdMit409Abgewiesen() {
        String haushalt = haushaltAnlegen("Anna Abgeschlossen");
        String dokumentId = "DK-" + zufall();
        String eingang = uebergabeStarten(dokumentId, haushalt, "", "NACHWEIS");
        taskService.complete(warteAufErfassen(eingang).getId(), daten("NACHWEIS", true, 0L, "Anna Abgeschlossen"));
        warte("Eingang beendet", () -> historyService.createHistoricProcessInstanceQuery()
                .processInstanceId(eingang).finished().count() == 1 ? true : null);

        uebergeben(uebergabeRumpf(dokumentId, haushalt, "NACHWEIS")).statusCode(409);
    }

    @Test
    void uebergabeDerAngefordertenKopie_setztDenWartendenEingangFort() {
        String haushalt = haushaltAnlegen("Kurt Kopie");
        String dokumentId = "DK-" + zufall();
        String eingang = uebergabeStarten(dokumentId, haushalt, "", "RECHNUNG");
        Task erstesErfassen = warteAufErfassen(eingang);
        taskService.complete(erstesErfassen.getId(), daten("RECHNUNG", false, 0L, "Kurt Kopie"));
        warte("Anforderung wartet auf die Kopie", () -> {
            ProcessInstance pi = runtimeService.createProcessInstanceQuery()
                    .superProcessInstanceId(eingang).processDefinitionKey("T1_InformationAnfordern").singleResult();
            return pi != null && runtimeService.createEventSubscriptionQuery().processInstanceId(pi.getId())
                    .eventName("UnterlagenEingegangen").count() == 1 ? true : null;
        });

        // Team 2 uebergibt die lesbare Kopie mit derselben Dokumentnummer
        uebergeben(uebergabeRumpf(dokumentId, haushalt, "RECHNUNG")).statusCode(200);

        Task zweitesErfassen = warte("erneute Erkennung", () -> {
            Task t = warteAufErfassen(eingang);
            return t.getId().equals(erstesErfassen.getId()) ? null : t;
        });
        assertNotNull(zweitesErfassen);
        assertEquals(1L, runtimeService.createProcessInstanceQuery().processDefinitionKey("T1_Dokumenteingang")
                .processInstanceBusinessKey(dokumentId).count(), "kein zweiter Eingang");
    }

    // ---------- Hilfen ----------

    /** Rechnung oder Nachweis von Team 2 mit Bezugsvorgang, per REST wie im Betrieb (synchron verarbeitet). */
    private String uebergabeStarten(String dokumentId, String haushalt, String bezugVorgangId,
                                    String dokumentart) {
        uebergeben("""
                {"dokumentId":"%s","pflegehaushaltId":"%s","herkunft":"TEAM2","dokumentart":"%s",
                 "bezugVorgangId":"%s","dateiname":"beleg.pdf"}
                """.formatted(dokumentId, haushalt, dokumentart, bezugVorgangId))
                .statusCode(200);
        return warte("Eingang " + dokumentId, () -> {
            ProcessInstance pi = runtimeService.createProcessInstanceQuery()
                    .processDefinitionKey("T1_Dokumenteingang").processInstanceBusinessKey(dokumentId).singleResult();
            return pi == null ? null : pi.getId();
        });
    }

    private static String uebergabeRumpf(String dokumentId, String haushalt, String dokumentart) {
        return """
                {"dokumentId":"%s","pflegehaushaltId":"%s","herkunft":"TEAM2","dokumentart":"%s","dateiname":"beleg.pdf"}
                """.formatted(dokumentId, haushalt, dokumentart);
    }

    private static ValidatableResponse uebergeben(String rumpf) {
        return given().contentType(ContentType.JSON).body(rumpf)
                .when().post("/api/v1/team1/dokumentuebergaben").then();
    }

    private static String vorgangAnlegen(String haushalt, Vorgangszustand zustand, String bezugVorgangId,
                                         String abschlussgrund) {
        String vorgangId = "VG-T1-" + zufall();
        QuarkusTransaction.requiringNew().run(() -> {
            Vorgang v = new Vorgang();
            v.vorgangId = vorgangId;
            v.pflegehaushalt = Pflegehaushalt.findeMitKennung(haushalt).orElseThrow();
            v.prozessbereich = Prozessbereich.TEAM1_ERSTATTUNG;
            v.bezugVorgangId = bezugVorgangId;
            v.abschlussgrund = abschlussgrund;
            v.zustandSetzen(zustand);
            v.persist();
        });
        return vorgangId;
    }

    private static String zufall() {
        return String.valueOf(ThreadLocalRandom.current().nextInt(100_000, 1_000_000));
    }

    private String haushaltAnlegen(String person) {
        String id = "PH-" + zufall();
        QuarkusTransaction.requiringNew().run(() -> {
            Pflegehaushalt h = new Pflegehaushalt();
            h.pflegehaushaltId = id;
            h.bezeichnung = "Testhaushalt " + person;
            h.personHinzufuegen(person, Personenrolle.PFLEGEBEDUERFTIGE_PERSON);
            h.persist();
        });
        return id;
    }

    /** Upload ueber REST; der Eingang startet asynchron ueber Queue und Camel. */
    private String eingangStarten(String dokumentId, String haushalt) {
        given().contentType(ContentType.JSON).body("""
                        {"ereignisId":"ER-%s","ereignistyp":"DOKUMENT_EINGEGANGEN","zeitpunkt":"%s",
                         "quelle":"kundenportal","pflegehaushaltId":"%s","schemaVersion":"1.0",
                         "nutzdaten":{"dokumentId":"%s","herkunft":"UPLOAD","dateiname":"scan.pdf"}}
                        """.formatted(UUID.randomUUID(), Instant.now(), haushalt, dokumentId))
                .when().post("/api/v1/team1/dokumente")
                .then().statusCode(202);
        return warte("Eingang " + dokumentId, () -> {
            ProcessInstance pi = runtimeService.createProcessInstanceQuery()
                    .processDefinitionKey("T1_Dokumenteingang").processInstanceBusinessKey(dokumentId).singleResult();
            return pi == null ? null : pi.getId();
        });
    }

    /** Wartet auf die Benutzeraufgabe "Dokumentdaten pruefen und erfassen" im Teilprozess der Erkennung. */
    private Task warteAufErfassen(String eingang) {
        return warte("Aufgabe Erfassen", () -> {
            ProcessInstance erkennung = runtimeService.createProcessInstanceQuery()
                    .superProcessInstanceId(eingang).processDefinitionKey("T1_DokumentdatenErkennen").singleResult();
            return erkennung == null ? null : taskService.createTaskQuery()
                    .processInstanceId(erkennung.getId()).taskDefinitionKey("Erfassen").singleResult();
        });
    }

    private static Map<String, Object> daten(String dokumentart, boolean lesbar, long betragCent, String bezugsperson) {
        Map<String, Object> d = new HashMap<>();
        d.put("lesbar", lesbar);
        d.put("absender", "Pflegedienst Test " + zufall());
        d.put("datum", "2026-11-28");
        d.put("betragCent", betragCent);
        d.put("zeitraum", "11/2026");
        d.put("dokumentart", dokumentart);
        d.put("bezugsperson", bezugsperson);
        d.put("leistungsart", "ENTLASTUNGSLEISTUNG");
        d.put("nachweisBeigefuegt", false);
        return d;
    }

    private void warteAufEnde(String prozessinstanz, String endereignis) {
        warte(endereignis, () -> historyService.createHistoricActivityInstanceQuery()
                .processInstanceId(prozessinstanz).activityId(endereignis).finished().count() == 1 ? true : null);
    }

    /** Wartet, bis {@code bedingung} einen Wert liefert; sonst Fehler mit den Ausnahmen fehlgeschlagener Jobs. */
    private <T> T warte(String was, Callable<T> bedingung) {
        try {
            return await(was).atMost(MAX_WARTEZEIT).pollInterval(Duration.ofMillis(300))
                    .until(bedingung, wert -> wert != null);
        } catch (ConditionTimeoutException e) {
            String fehler = managementService.createJobQuery().withException().list().stream()
                    .map(Job::getExceptionMessage).distinct().collect(Collectors.joining("\n - "));
            fail("Zeitueberschreitung bei '" + was + "'. Fehlgeschlagene Jobs:\n - " + fehler);
            return null;
        }
    }

    private static Dokument dokument(String dokumentId) {
        return QuarkusTransaction.requiringNew().call(() -> {
            Dokument d = Dokument.findeMitKennung(dokumentId).orElseThrow();
            if (d.pflegehaushalt != null) {
                d.pflegehaushalt.pflegehaushaltId.length();   // im Transaktionskontext laden
            }
            return d;
        });
    }

    private static Vorgang vorgang(String vorgangId) {
        return QuarkusTransaction.requiringNew().call(() -> Vorgang.findeMitKennung(vorgangId).orElseThrow());
    }

    private static long protokollEintraege(String haushalt, Ereignistyp typ) {
        return QuarkusTransaction.requiringNew().call(() ->
                Ereignisprotokoll.count("pflegehaushaltId = ?1 and ereignistyp = ?2", haushalt, typ));
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
