/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Tests fuer die Fachlichkeit aus den DPE-Modellen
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
import jakarta.inject.Inject;
import org.apache.camel.ConsumerTemplate;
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
import org.cibseven.bpm.model.bpmn.Bpmn;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

import static io.restassured.RestAssured.given;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Ende-zu-Ende-Tests des Team-1-Dokumenteingangs gegen die echte Infrastruktur (MySQL, ActiveMQ):
 * REST-Eingang (legt in die Queue), Camel-Korrelation, Erkennung ueber Queue/Camel/KI-Mock, HTTP-Connectoren der
 * Service-Tasks, Akte, DMN und correlateWithResult. Kennungen sind zufaellig, weil die Engine-Tabellen zwischen Laeufen bestehen bleiben.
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
    ConsumerTemplate consumer;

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
        taskService.complete(erfassen.getId(), daten("nachweis", true, 0L, "Erika Muster"));

        warteAufEnde(eingang, "EndAbschlussNachweis");
        warte("Meldung in der Akte", () -> protokollEintraege(haushalt, Ereignistyp.DOKUMENTENZUORDNUNG_GEMELDET) == 1 ? true : null);
        Dokument d = dokument(dokumentId);
        assertEquals(Zuordnungsstatus.ZUGEORDNET, d.zuordnungsstatus);
        assertEquals(Dokumentart.NACHWEIS, d.dokumentart);
        assertEquals(haushalt, d.pflegehaushalt.pflegehaushaltId);
        // Sendeaufgaben -> Queue -> Routing-Tabelle -> Queues der Empfaenger
        String anTeam2 = nachrichtFuer("team1_KundeInformieren_team2", dokumentId);
        assertTrue(anTeam2.contains("\"anlass\":\"EINGANG_ABGESCHLOSSEN\""), anTeam2);
        assertTrue(anTeam2.contains("\"abschlussgrund\":\"NACHWEIS_ABGELEGT\""), anTeam2);
        String zuordnung = nachrichtFuer("team1_DokumentenzuordnungGemeldet_team3", dokumentId);
        assertTrue(zuordnung.contains("\"ereignistyp\":\"DOKUMENTENZUORDNUNG_GEMELDET\""), zuordnung);
        assertTrue(zuordnung.contains("\"eingangErgebnis\":\"NACHWEIS_ABGELEGT\""), zuordnung);
    }

    @Test
    void rechnungStartetDenErstattungsvorgang() {
        Assumptions.assumeTrue(repositoryService.createProcessDefinitionQuery()
                        .processDefinitionKey("T1_RechnungErstattung").count() == 0,
                "T1_RechnungErstattung ist schon deployt - Platzhalter wuerde ihn verdecken");
        String platzhalter = repositoryService.createDeployment()
                .name("test-platzhalter-rechnung-erstattung")
                .addModelInstance("T1_RechnungErstattung.bpmn", Bpmn.createExecutableProcess("T1_RechnungErstattung")
                        .camundaHistoryTimeToLive(1)
                        .startEvent().message("NeueRechnungZugeordnet")
                        .userTask("Platzhalter")
                        .endEvent()
                        .done())
                .deploy().getId();
        try {
            String haushalt = haushaltAnlegen("Max Beispiel");
            String dokumentId = "DK-" + zufall();
            String eingang = eingangStarten(dokumentId, haushalt);
            taskService.complete(warteAufErfassen(eingang).getId(), daten("rechnung", true, 12450L, "Max Beispiel"));

            warteAufEnde(eingang, "EndRechnung");
            ProcessInstance vorgang = warte("Rechnung erstatten gestartet", () -> runtimeService.createProcessInstanceQuery()
                    .processDefinitionKey("T1_RechnungErstattung")
                    .variableValueEquals("dokumentId", dokumentId)
                    .singleResult());
            assertNotNull(vorgang, "Rechnung erstatten wurde gestartet");
            assertEquals(12450L, runtimeService.getVariable(vorgang.getId(), "betragCent"));
            assertEquals(haushalt, runtimeService.getVariable(vorgang.getId(), "pflegehaushaltId"));
            assertEquals(Zuordnungsstatus.ZUGEORDNET, dokument(dokumentId).zuordnungsstatus);
        } finally {
            repositoryService.deleteDeployment(platzhalter, true);
        }
    }

    @Test
    void unlesbaresDokumentOhneNeueKopieGehtAnDieKlaerungsstelle() throws Exception {
        String haushalt = haushaltAnlegen("Paula Probe");
        String dokumentId = "DK-" + zufall();
        String eingang = eingangStarten(dokumentId, haushalt);
        taskService.complete(warteAufErfassen(eingang).getId(), daten("rechnung", false, 0L, "Paula Probe"));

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
        taskService.complete(warteAufErfassen(eingang).getId(), daten("nachweis", false, 0L, "Karl Kopie"));

        String anforderung = warte("Anforderung wartet", () -> {
            ProcessInstance pi = runtimeService.createProcessInstanceQuery()
                    .superProcessInstanceId(eingang).processDefinitionKey("T1_InformationAnfordern").singleResult();
            return pi != null && runtimeService.createEventSubscriptionQuery().processInstanceId(pi.getId())
                    .eventName("UnterlagenEingegangen").count() == 1 ? pi.getId() : null;
        });

        // Posteingang schickt die neue Kopie direkt in die Queue - gleiche Dokumentnummer (E-T1-018)
        producer.sendBody("activemq:queue:team1.eingang", """
                {"ereignisId":"ER-%s","ereignistyp":"DOKUMENT_EINGEGANGEN","zeitpunkt":"%s",
                 "quelle":"posteingang","pflegehaushaltId":"%s","schemaVersion":"1.0",
                 "nutzdaten":{"dokumentId":"%s","herkunft":"Erfassung","dateiname":"kopie.pdf"}}
                """.formatted(UUID.randomUUID(), Instant.now(), haushalt, dokumentId));

        warteAufEnde(anforderung, "EndOk");
        taskService.complete(warteAufErfassen(eingang).getId(), daten("nachweis", true, 0L, "Karl Kopie"));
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
        taskService.complete(warteAufErfassen(eingang).getId(), daten("nachweis", true, 0L, "Hans Nachweis"));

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
        String eingang = uebergabeStarten(dokumentId, haushalt, vorgangId);
        taskService.complete(warteAufErfassen(eingang).getId(), daten("rechnung", true, 4200L, "Hilde Hinweis"));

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
        String eingang = uebergabeStarten(dokumentId, haushalt, bezug);
        taskService.complete(warteAufErfassen(eingang).getId(), daten("nachweis", true, 0L, "Gerda Geschlossen"));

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

        // Review A4: Nach der Erinnerung wartet die Empfangsaufgabe weiter, die Unterlage geht nicht verloren
        warte("Erinnerung versandt", () -> historyService.createHistoricActivityInstanceQuery()
                .processInstanceId(anforderung).activityId("Erinnern").finished().count() >= 1 ? true : null);
        assertEquals(1L, runtimeService.createEventSubscriptionQuery().processInstanceId(anforderung)
                .eventName("UnterlagenEingegangen").count());
        given().contentType(ContentType.JSON).body("{\"dokumentId\":\"DK-1\",\"dokumentart\":\"nachweis\"}")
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
                <nutzdaten><dokumentId>%s</dokumentId><herkunft>Erfassung</herkunft><dateiname>brief.pdf</dateiname></nutzdaten>
                </ereignis>
                """.formatted(UUID.randomUUID(), Instant.now(), haushalt, dokumentId));
        Files.move(tmp, ordner.resolve(dokumentId + ".xml"));   // erst vollstaendig, dann sichtbar fuer Camel

        String eingang = warte("Eingang " + dokumentId, () -> {
            ProcessInstance pi = runtimeService.createProcessInstanceQuery()
                    .processDefinitionKey("T1_Dokumenteingang").processInstanceBusinessKey(dokumentId).singleResult();
            return pi == null ? null : pi.getId();
        });
        assertEquals("Erfassung", runtimeService.getVariable(eingang, "herkunft"));
    }

    // ---------- Hilfen ----------

    /** Liest die Nachricht zu einem Dokument aus einer Empfaenger-Queue (JMS-Selektor auf dokumentId). */
    private String nachrichtFuer(String queue, String dokumentId) {
        String body = consumer.receiveBody("activemq:queue:" + queue + "?selector=dokumentId='" + dokumentId + "'",
                MAX_WARTEZEIT.toMillis(), String.class);
        assertNotNull(body, "keine Nachricht fuer " + dokumentId + " in " + queue);
        return body;
    }

    /** Rechnung oder Nachweis von Team 2 mit Bezugsvorgang, ueber die Queue wie im Betrieb. */
    private String uebergabeStarten(String dokumentId, String haushalt, String bezugVorgangId) {
        producer.sendBody("activemq:queue:team1.eingang", """
                {"ereignisId":"ER-%s","ereignistyp":"RECHNUNG_ODER_NACHWEIS_UEBERGEBEN","zeitpunkt":"%s",
                 "quelle":"team2","pflegehaushaltId":"%s","schemaVersion":"1.0",
                 "nutzdaten":{"dokumentId":"%s","herkunft":"TEAM2","bezugVorgangId":"%s","dateiname":"beleg.pdf"}}
                """.formatted(UUID.randomUUID(), Instant.now(), haushalt, dokumentId, bezugVorgangId));
        return warte("Eingang " + dokumentId, () -> {
            ProcessInstance pi = runtimeService.createProcessInstanceQuery()
                    .processDefinitionKey("T1_Dokumenteingang").processInstanceBusinessKey(dokumentId).singleResult();
            return pi == null ? null : pi.getId();
        });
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
                         "nutzdaten":{"dokumentId":"%s","herkunft":"Upload","dateiname":"scan.pdf"}}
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
        d.put("leistungsart", "entlastungsleistung");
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
