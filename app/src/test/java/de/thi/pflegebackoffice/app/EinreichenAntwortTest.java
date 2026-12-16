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
import de.thi.pflegebackoffice.shared.fachmodell.Zuordnungsstatus;
import de.thi.pflegebackoffice.team1.akte.model.Dokument;
import de.thi.pflegebackoffice.team1.akte.model.Pflegehaushalt;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.QuarkusTestProfile;
import io.quarkus.test.junit.TestProfile;
import jakarta.inject.Inject;
import org.apache.camel.ConsumerTemplate;
import org.apache.camel.ProducerTemplate;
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

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Spaete Antwort von Team 3 auf die Einreichung (OP-014): T1_Einreichen wartet nach dem REST-Auftrag am
 * ereignisbasierten Gateway auf ANTWORT_EINGEGANGEN aus der Queue team1.eingang oder auf den Timer. Der Mock von
 * Team 3 antwortet in diesem Profil nie, damit der Test die Antwort selbst schickt bzw. den Timer ausloest.
 */
@QuarkusTest
@TestProfile(EinreichenAntwortTest.GegenstelleAntwortetNie.class)
class EinreichenAntwortTest {

    /** Team-3-Mock schickt keine Antwort. */
    public static class GegenstelleAntwortetNie implements QuarkusTestProfile {
        @Override
        public Map<String, String> getConfigOverrides() {
            return Map.of("pflege.team3.mock.antwort-verzoegerung-s", "-1");
        }
    }

    private static final String EINGANG = "activemq:queue:team1.eingang";
    private static final String EINGANG_FEHLER = "activemq:queue:team1.eingang.fehler";
    private static final Duration MAX = Duration.ofSeconds(30);

    @Inject
    RuntimeService runtimeService;

    @Inject
    TaskService taskService;

    @Inject
    ManagementService managementService;

    @Inject
    ProducerTemplate producer;

    @Inject
    ConsumerTemplate consumer;

    @Inject
    TeamAufrufe teams;

    @Test
    void antwortAusDerQueue_setztDieWartendeEinreichungFort() {
        Wartend w = bisZurAntwortWarten();

        String antwort = antwortEreignis(w.korrelationsId(), w.haushalt(), "BESTAETIGUNG");
        producer.sendBody(EINGANG, antwort);
        producer.sendBody(EINGANG, antwort);   // doppelt zugestellt: wird uebersprungen, kein Fehler

        Task festhalten = aufgabe(w.vorgangId(), "Festhalten", "backoffice");
        assertNotNull(festhalten, "Ergebnis festhalten nach der Antwort");
        assertEquals(0L, runtimeService.createExecutionQuery().messageEventSubscriptionName("AntwortEingegangen")
                .processVariableValueEquals("korrelationsId", w.korrelationsId()).count(), "wartet nicht mehr");
    }

    @Test
    void ohneAntwort_loestDerTimerKeineAntwortAusUndDiePruefstelleKlaert() {
        Wartend w = bisZurAntwortWarten();

        Job timer = managementService.createJobQuery().timers().processInstanceId(w.einreichen()).singleResult();
        assertNotNull(timer, "Timer Antwortwartezeit");
        managementService.executeJob(timer.getId());

        Task klaerung = await("Klaerung durch die Pruefstelle").atMost(MAX).pollInterval(Duration.ofMillis(300))
                .until(() -> taskService.createTaskQuery().processInstanceId(w.einreichen()).taskDefinitionKey("Klaerung")
                        .taskCandidateGroup("pruefstelle").singleResult(), t -> t != null);
        assertEquals("KEINE_ANTWORT", runtimeService.getVariable(w.einreichen(), "antwortTyp"));
        assertNotNull(klaerung);
    }

    @Test
    void antwortMitUnbekannterOderFehlenderKorrelationsId_landetInDerFehlerQueue() {
        String unbekannt = "KO-" + UUID.randomUUID();
        producer.sendBody(EINGANG, antwortEreignis(unbekannt, "PH-0001", "BESTAETIGUNG"));
        assertTrue(fehlerQueueEnthaelt(unbekannt), "unbekannte korrelationsId in team1.eingang.fehler");

        String ohne = antwortEreignis(null, "PH-0001", "BESTAETIGUNG");
        String ereignisId = ohne.substring(ohne.indexOf("ER-"), ohne.indexOf('"', ohne.indexOf("ER-")));
        producer.sendBody(EINGANG, ohne);
        assertTrue(fehlerQueueEnthaelt(ereignisId), "fehlende korrelationsId in team1.eingang.fehler");
    }

    // ---------- Hilfen ----------

    private record Wartend(String haushalt, String vorgangId, String korrelationsId, String einreichen) {
    }

    /** Rechnung bis zur Einreichung; danach wartet T1_Einreichen am Gateway auf die Antwort. */
    private Wartend bisZurAntwortWarten() {
        String h = haushalt();
        String pi = runtimeService.createMessageCorrelation("NeueRechnungZugeordnet")
                .setVariables(Map.of("dokumentId", rechnung(h), "pflegehaushaltId", h, "herkunft", "UPLOAD",
                        "leistungsart", "PFLEGEHILFSMITTEL", "betragCent", 12000L, "nachweisBeigefuegt", false))
                .correlateStartMessage().getId();
        String vorgangId = (String) await("Vorgang eroeffnet").atMost(MAX).pollInterval(Duration.ofMillis(300))
                .until(() -> runtimeService.getVariable(pi, "vorgangId"), v -> v != null);
        taskService.complete(aufgabe(vorgangId, "Ziel", "backoffice").getId(), Map.of("leistungsart", "PFLEGEHILFSMITTEL",
                "betragCent", 12000L, "erwartetesErgebnis", "ERSTATTUNG", "gegenstelle", "Pflegekasse Muster",
                "uebermittlungsweg", "SIMULIERT_JMS"));

        Map<String, Object> auftrag = teams.team3("/kommunikationsauftraege", "vorgangId", vorgangId, "auftrag", "einreichung");
        String korrelationsId = (String) auftrag.get("korrelationsId");
        Execution wartet = await("Einreichen wartet auf die Antwort").atMost(MAX).pollInterval(Duration.ofMillis(300))
                .until(() -> runtimeService.createExecutionQuery().messageEventSubscriptionName("AntwortEingegangen")
                        .processVariableValueEquals("korrelationsId", korrelationsId).singleResult(), e -> e != null);
        return new Wartend(h, vorgangId, korrelationsId, wartet.getProcessInstanceId());
    }

    private static String antwortEreignis(String korrelationsId, String haushalt, String antwortTyp) {
        return """
                {"ereignisId":"ER-%s","ereignistyp":"ANTWORT_EINGEGANGEN","zeitpunkt":"%s","quelle":"team3-abwesenheit",
                 "pflegehaushaltId":"%s","vorgangId":"VG-T3-9001",%s"schemaVersion":"1.0",
                 "nutzdaten":{"antwortTyp":"%s","text":"Test","nachfassAnzahl":1}}
                """.formatted(UUID.randomUUID(), Instant.now(), haushalt,
                korrelationsId == null ? "" : "\"korrelationsId\":\"" + korrelationsId + "\",", antwortTyp);
    }

    private boolean fehlerQueueEnthaelt(String text) {
        long ende = System.currentTimeMillis() + MAX.toMillis();
        while (System.currentTimeMillis() < ende) {
            String body = consumer.receiveBody(EINGANG_FEHLER, 1000, String.class);
            if (body != null && body.contains(text)) {
                return true;
            }
        }
        return false;
    }

    private Task aufgabe(String vorgangId, String aufgabe, String gruppe) {
        return await("Aufgabe " + aufgabe).atMost(MAX).pollInterval(Duration.ofMillis(300))
                .until(() -> taskService.createTaskQuery().taskDefinitionKey(aufgabe).taskCandidateGroup(gruppe)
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
            h.personHinzufuegen("Anton Antwort " + id, Personenrolle.PFLEGEBEDUERFTIGE_PERSON);
            h.persist();
        });
        return id;
    }

    private static String zufall() {
        return String.valueOf(ThreadLocalRandom.current().nextInt(100_000, 1_000_000));
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
