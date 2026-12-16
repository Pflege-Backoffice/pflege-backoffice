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
import de.thi.pflegebackoffice.team1.abgleich.model.Abgleichstatus;
import de.thi.pflegebackoffice.team1.abgleich.model.Ergebnisabgleich;
import de.thi.pflegebackoffice.team1.akte.model.Dokument;
import de.thi.pflegebackoffice.team1.akte.model.Pflegehaushalt;
import de.thi.pflegebackoffice.team1.akte.model.Ereignisprotokoll;
import de.thi.pflegebackoffice.team1.akte.model.Vorgang;
import de.thi.pflegebackoffice.shared.nachricht.Ereignistyp;
import de.thi.pflegebackoffice.team1.einreichung.model.Einreichung;
import de.thi.pflegebackoffice.team1.einreichung.model.Freigabeergebnis;
import de.thi.pflegebackoffice.team1.einreichung.model.Rueckmeldung;
import de.thi.pflegebackoffice.team1.einreichung.model.Versandstatus;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.cibseven.bpm.engine.HistoryService;
import org.cibseven.bpm.engine.RuntimeService;
import org.cibseven.bpm.engine.TaskService;
import org.cibseven.bpm.engine.task.Task;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/** T1_RechnungErstattung von der Rechnung bis zum Abschluss; Team 2 und 3 bestaetigen per REST, antworten spaeter per REST-Rueckruf (Mocks). */
@QuarkusTest
class RechnungErstattungTest {

    @Inject
    RuntimeService runtimeService;

    @Inject
    HistoryService historyService;

    @Inject
    TaskService taskService;

    @Inject
    TeamAufrufe teams;

    @Test
    void erstattungLaeuftBisZumErfolgreichenAbschluss() {
        String h = haushalt();
        String pi = starten(h, rechnung(h));
        String vorgangId = vorgangEroeffnet(pi);

        // Schritt 4: Ziel und Gegenstelle; Pflegehilfsmittel brauchen keinen Nachweis
        aufgabeErledigen(vorgangId, "Ziel", "backoffice", Map.of("leistungsart", "PFLEGEHILFSMITTEL", "betragCent", 12000L,
                "erwartetesErgebnis", "ERSTATTUNG", "gegenstelle", "Pflegekasse Muster", "uebermittlungsweg", "SIMULIERT_JMS"));

        // Schritte 7-8: Kundenentscheidung bei Team 2 (REST); die Freigabe kommt spaeter als REST-Rueckruf
        // FREIGABE_ERTEILT_ODER_VERWEIGERT, Camel korreliert sie ueber die korrelationsId (Mock: FREIGEGEBEN)
        Map<String, Object> anforderung = teams.team2("/kundenentscheidungen", "vorgangId", vorgangId);
        String freigabeKorrelation = (String) anforderung.get("korrelationsId");
        assertTrue(freigabeKorrelation != null && freigabeKorrelation.startsWith("KO-"), anforderung.toString());
        await("Freigabe von Team 2 protokolliert").atMost(Duration.ofSeconds(30)).pollInterval(Duration.ofMillis(300))
                .until(() -> QuarkusTransaction.requiringNew().call(() -> Ereignisprotokoll.count("ereignistyp = ?1 and "
                        + "korrelationsId = ?2", Ereignistyp.FREIGABE_ERTEILT_ODER_VERWEIGERT, freigabeKorrelation)) == 1);

        // Schritte 9-10: Kommunikationsauftrag an Team 3 (REST); die Antwort der Gegenstelle kommt spaeter als
        // ANTWORT_EINGEGANGEN als REST-Rueckruf, Camel korreliert sie ueber die korrelationsId (Mock: BESTAETIGUNG)
        Map<String, Object> auftrag = teams.team3("/kommunikationsauftraege", "vorgangId", vorgangId, "auftrag", "einreichung");
        assertEquals("Pflegekasse Muster", auftrag.get("gegenstelle"), auftrag.toString());
        String korrelationsId = (String) auftrag.get("korrelationsId");
        assertTrue(korrelationsId != null && korrelationsId.startsWith("KO-"), auftrag.toString());
        await("Antwort von Team 3 protokolliert").atMost(Duration.ofSeconds(30)).pollInterval(Duration.ofMillis(300))
                .until(() -> QuarkusTransaction.requiringNew().call(() -> Ereignisprotokoll.count(
                        "ereignistyp = ?1 and korrelationsId = ?2", Ereignistyp.ANTWORT_EINGEGANGEN, korrelationsId)) == 1);

        // Schritt 12: Ergebnis festhalten und abgleichen
        aufgabeErledigen(vorgangId, "Festhalten", "backoffice", Map.of("tatsaechlichesErgebnis", "ERSTATTUNG", "betragErstattetCent", 12000L));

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
    void abbruchNachDemVersandSchicktRuecknahmeAnTeam3() {
        String h = haushalt();
        String pi = starten(h, rechnung(h));
        String vorgangId = vorgangEroeffnet(pi);
        aufgabeErledigen(vorgangId, "Ziel", "backoffice", Map.of("leistungsart", "PFLEGEHILFSMITTEL", "erwartetesErgebnis", "ERSTATTUNG",
                "gegenstelle", "Pflegekasse Muster", "uebermittlungsweg", "SIMULIERT_JMS"));
        teams.team3("/kommunikationsauftraege", "vorgangId", vorgangId, "auftrag", "einreichung");
        wartetAufAufgabe(vorgangId, "Festhalten", "backoffice");

        // Kunde bricht ab, nachdem die Einreichung versandt ist (Ergebnis wird gerade festgehalten)
        runtimeService.createMessageCorrelation("VorgangAbbrechen").processInstanceId(pi).correlate();

        Map<String, Object> ruecknahme = teams.team3("/kommunikationsauftraege", "vorgangId", vorgangId, "auftrag", "ruecknahme");
        assertEquals("Pflegekasse Muster", ruecknahme.get("gegenstelle"), ruecknahme.toString());
        await("Vorgang geschlossen").atMost(Duration.ofSeconds(60)).pollInterval(Duration.ofMillis(300))
                .until(() -> historyService.createHistoricProcessInstanceQuery().processInstanceId(pi).finished().count() == 1);
        QuarkusTransaction.requiringNew().run(() -> {
            Vorgang v = Vorgang.findeMitKennung(vorgangId).orElseThrow();
            assertEquals(Vorgangszustand.ABGEBROCHEN, v.zustand);
            assertEquals("KUNDE_BRICHT_AB", v.abschlussgrund);
        });
    }

    // Die Akte wird je Testlauf neu angelegt (drop-and-create), die Engine-Tabellen nicht:
    // alte Laeufe mit derselben vorgangId entfernen, sonst trifft die Korrelation zwei Instanzen
    private String vorgangEroeffnet(String pi) {
        String vorgangId = (String) await("Vorgang eroeffnet").atMost(Duration.ofSeconds(30)).pollInterval(Duration.ofMillis(300))
                .until(() -> runtimeService.getVariable(pi, "vorgangId"), v -> v != null);
        runtimeService.createProcessInstanceQuery().processDefinitionKey("T1_RechnungErstattung")
                .variableValueEquals("vorgangId", vorgangId).list().stream().filter(alt -> !alt.getId().equals(pi))
                .forEach(alt -> runtimeService.deleteProcessInstance(alt.getId(), "alter Testlauf", true, true, true));
        return vorgangId;
    }

    private String starten(String haushalt, String rechnung) {
        return runtimeService.createMessageCorrelation("NeueRechnungZugeordnet")
                .setVariables(Map.of("dokumentId", rechnung, "pflegehaushaltId", haushalt, "herkunft", "UPLOAD",
                        "leistungsart", "PFLEGEHILFSMITTEL", "betragCent", 12000L, "nachweisBeigefuegt", false))
                .correlateStartMessage().getId();
    }

    // findet die Aufgabe nur in der Gruppe, die sie bearbeiten soll (wie die Tasklist)
    private void aufgabeErledigen(String vorgangId, String aufgabe, String gruppe, Map<String, Object> variablen) {
        taskService.complete(wartetAufAufgabe(vorgangId, aufgabe, gruppe).getId(), variablen);
    }

    private Task wartetAufAufgabe(String vorgangId, String aufgabe, String gruppe) {
        return await("Aufgabe " + aufgabe + " fuer " + gruppe).atMost(Duration.ofSeconds(30)).pollInterval(Duration.ofMillis(300))
                .until(() -> taskService.createTaskQuery().taskDefinitionKey(aufgabe).taskCandidateGroup(gruppe)
                        .processVariableValueEquals("vorgangId", vorgangId).singleResult(), x -> x != null);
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
