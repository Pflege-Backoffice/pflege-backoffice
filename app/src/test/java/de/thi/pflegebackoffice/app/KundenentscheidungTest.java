/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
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
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.QuarkusTestProfile;
import io.quarkus.test.junit.TestProfile;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import org.cibseven.bpm.engine.HistoryService;
import org.cibseven.bpm.engine.ManagementService;
import org.cibseven.bpm.engine.RuntimeService;
import org.cibseven.bpm.engine.TaskService;
import org.cibseven.bpm.engine.runtime.Execution;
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

/**
 * T1_EinreichungFreigeben ruft T1_Kundenentscheidung auf (Teamauftrag 1, Schritt 8): Team 1 fordert die Entscheidung
 * per REST bei Team 2 an und wartet am ereignisbasierten Gateway auf FREIGABE_ERTEILT_ODER_VERWEIGERT
 * (REST-Rueckruf, E-011) oder auf die Freigabefrist. Der Mock von Team 2 antwortet hier nie; die Tests schicken
 * die Entscheidung selbst oder loesen den Timer aus.
 */
@QuarkusTest
@TestProfile(KundenentscheidungTest.KundeEntscheidetNie.class)
class KundenentscheidungTest {

    /** Team-2-Mock schickt keine Entscheidung. */
    public static class KundeEntscheidetNie implements QuarkusTestProfile {
        @Override
        public Map<String, String> getConfigOverrides() {
            return Map.of("pflege.team2.mock.freigabe-verzoegerung-s", "-1");
        }
    }

    private static final Duration MAX = Duration.ofSeconds(30);

    @Inject
    RuntimeService runtimeService;

    @Inject
    HistoryService historyService;

    @Inject
    TaskService taskService;

    @Inject
    ManagementService managementService;

    @Inject
    TeamAufrufe teams;

    @Test
    void kundeVerweigertDieFreigabe_nichtUebermittelnUndAbbrechen() {
        Wartend w = bisZurEntscheidungWarten();

        given().contentType(ContentType.JSON).body(entscheidung(w.korrelationsId(), w.haushalt(), "ABGELEHNT"))
                .when().post("/api/v1/team1/antworten").then().statusCode(200);

        vorgangBeendet(w.erstattung());
        QuarkusTransaction.requiringNew().run(() -> {
            Vorgang v = Vorgang.findeMitKennung(w.vorgangId()).orElseThrow();
            assertEquals(Vorgangszustand.ABGEBROCHEN, v.zustand);
            assertEquals("FREIGABE_VERWEIGERT", v.abschlussgrund);
        });
        assertTrue(teams.team3Aufrufe("/kommunikationsauftraege", w.vorgangId()).isEmpty(), "nicht uebermittelt");
    }

    @Test
    void ohneEntscheidung_greiftDieFreigabefrist() {
        Wartend w = bisZurEntscheidungWarten();

        Job timer = managementService.createJobQuery().timers().processInstanceId(w.kundenentscheidung()).singleResult();
        assertNotNull(timer, "Timer Freigabefrist");
        managementService.executeJob(timer.getId());

        vorgangBeendet(w.erstattung());
        QuarkusTransaction.requiringNew().run(() -> {
            Vorgang v = Vorgang.findeMitKennung(w.vorgangId()).orElseThrow();
            assertEquals(Vorgangszustand.ABGEBROCHEN, v.zustand);
            assertEquals("FREIGABE_FRIST_ABGELAUFEN", v.abschlussgrund);
        });
    }

    // ---------- Hilfen ----------

    private record Wartend(String haushalt, String vorgangId, String korrelationsId, String erstattung,
                           String kundenentscheidung) {
    }

    /** Rechnung bis zur Kundenentscheidung; danach wartet T1_Kundenentscheidung am Gateway. */
    private Wartend bisZurEntscheidungWarten() {
        String h = haushalt();
        String pi = runtimeService.createMessageCorrelation("NeueRechnungZugeordnet")
                .setVariables(Map.of("dokumentId", rechnung(h), "pflegehaushaltId", h, "herkunft", "UPLOAD",
                        "leistungsart", "PFLEGEHILFSMITTEL", "betragCent", 12000L, "nachweisBeigefuegt", false))
                .correlateStartMessage().getId();
        String vorgangId = (String) await("Vorgang eroeffnet").atMost(MAX).pollInterval(Duration.ofMillis(300))
                .until(() -> runtimeService.getVariable(pi, "vorgangId"), v -> v != null);
        taskService.complete(aufgabe(vorgangId, "Ziel").getId(), Map.of("leistungsart", "PFLEGEHILFSMITTEL",
                "betragCent", 12000L, "erwartetesErgebnis", "ERSTATTUNG", "gegenstelle", "Pflegekasse Muster",
                "uebermittlungsweg", "SIMULIERT_JMS"));

        Map<String, Object> anforderung = teams.team2("/kundenentscheidungen", "vorgangId", vorgangId);
        String korrelationsId = (String) anforderung.get("korrelationsId");
        Execution wartet = await("Kundenentscheidung wartet").atMost(MAX).pollInterval(Duration.ofMillis(300))
                .until(() -> runtimeService.createExecutionQuery().messageEventSubscriptionName("FreigabeEingegangen")
                        .processVariableValueEquals("korrelationsId", korrelationsId).singleResult(), e -> e != null);
        return new Wartend(h, vorgangId, korrelationsId, pi, wartet.getProcessInstanceId());
    }

    private void vorgangBeendet(String erstattung) {
        await("Vorgang beendet").atMost(Duration.ofSeconds(60)).pollInterval(Duration.ofMillis(300))
                .until(() -> historyService.createHistoricProcessInstanceQuery().processInstanceId(erstattung)
                        .finished().count() == 1);
    }

    private static String entscheidung(String korrelationsId, String haushalt, String freigabe) {
        return """
                {"ereignisId":"ER-%s","ereignistyp":"FREIGABE_ERTEILT_ODER_VERWEIGERT","zeitpunkt":"%s",
                 "quelle":"team2-material","pflegehaushaltId":"%s","vorgangId":"VG-T2-9001","korrelationsId":"%s",
                 "schemaVersion":"1.0","nutzdaten":{"freigabe":"%s","kommentar":"Test"}}
                """.formatted(UUID.randomUUID(), Instant.now(), haushalt, korrelationsId, freigabe);
    }

    private Task aufgabe(String vorgangId, String aufgabe) {
        return await("Aufgabe " + aufgabe).atMost(MAX).pollInterval(Duration.ofMillis(300))
                .until(() -> taskService.createTaskQuery().taskDefinitionKey(aufgabe).taskCandidateGroup("backoffice")
                        .processVariableValueEquals("vorgangId", vorgangId).singleResult(), t -> t != null);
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
            d.daten.leistungsart = "PFLEGEHILFSMITTEL";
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
            h.personHinzufuegen("Klara Kunde " + id, Personenrolle.PFLEGEBEDUERFTIGE_PERSON);
            h.persist();
        });
        return id;
    }

    private static String zufall() {
        return String.valueOf(ThreadLocalRandom.current().nextInt(100_000, 1_000_000));
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
