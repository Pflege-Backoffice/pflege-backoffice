/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: Hendran Rajvela Manimaran
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 * Geaendert: @Johannes-01 (KI-generiert, Claude Code) – startet jetzt T1_Dokumenteingang statt eines Vorgangs;
 *            Aufruf nur noch aus der Camel-Korrelation; neue Kopie mit gleicher Dokumentnummer (E-T1-018)
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.eingang.service;

import de.thi.pflegebackoffice.shared.fehler.FachlicherFehler;
import de.thi.pflegebackoffice.team1.Team1Konstanten;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.cibseven.bpm.engine.HistoryService;
import org.cibseven.bpm.engine.MismatchingMessageCorrelationException;
import org.cibseven.bpm.engine.RuntimeService;
import org.cibseven.bpm.engine.runtime.ProcessInstance;

import java.util.HashMap;
import java.util.Map;

/**
 * Nimmt ein eingegangenes Dokument an und startet dafuer einen Dokumenteingang (T1_Dokumenteingang).
 * Ein Vorgang entsteht erst, wenn der Eingang eine neue Rechnung zuordnet (Geschaeftsmodell 5.2).
 * Business Key der Eingangsinstanz ist die dokumentId: ein Eingang je Dokument.
 * <p>
 * Wartet der Eingang dieses Dokuments gerade auf eine neue Kopie ("Erneute Bereitstellung anfordern"),
 * ist das Dokument genau diese Kopie: Sie behaelt die Dokumentnummer (E-T1-018) und setzt die wartende
 * Anforderung fort, statt einen zweiten Eingang zu starten.
 */
@ApplicationScoped
public class EingangStart {

    @Inject
    RuntimeService runtimeService;

    @Inject
    HistoryService historyService;

    /**
     * Startet T1_Dokumenteingang ueber eine seiner beiden Startnachrichten oder meldet die angeforderte
     * neue Kopie an den laufenden Eingang.
     *
     * @param nachricht      DokumentEingegangen oder RechnungOderNachweisUebergeben
     * @param bezugVorgangId Vorgang von Team 2/3, aus dem das Dokument kommt, sonst {@code null}
     * @param weitere        zusaetzliche Prozessvariablen (z. B. dateiname, dokumentart)
     * @return Engine-ID der Eingangsinstanz
     * @throws FachlicherFehler 409, wenn es fuer das Dokument schon einen Eingang gibt, der keine Kopie erwartet
     */
    public String annehmen(String nachricht, String dokumentId, String herkunft,
                           String pflegehaushaltId, String bezugVorgangId, Map<String, Object> weitere) {
        ProcessInstance laufend = runtimeService.createProcessInstanceQuery()
                .processDefinitionKey(Team1Konstanten.PROZESS_DOKUMENTEINGANG)
                .processInstanceBusinessKey(dokumentId)
                .singleResult();
        if (laufend != null) {
            neueKopieMelden(laufend, dokumentId);
            return laufend.getId();
        }
        long beendet = historyService.createHistoricProcessInstanceQuery()
                .processDefinitionKey(Team1Konstanten.PROZESS_DOKUMENTEINGANG)
                .processInstanceBusinessKey(dokumentId)
                .count();
        if (beendet > 0) {
            throw FachlicherFehler.konflikt("Der Eingang fuer Dokument " + dokumentId + " ist schon abgeschlossen.");
        }
        Map<String, Object> variablen = new HashMap<>(weitere);
        variablen.put("dokumentId", dokumentId);
        variablen.put("herkunft", herkunft);
        variablen.put("pflegehaushaltId", pflegehaushaltId == null ? "" : pflegehaushaltId);
        if (bezugVorgangId != null) {
            variablen.put("bezugVorgangId", bezugVorgangId);
        }
        return runtimeService.createMessageCorrelation(nachricht)
                .processInstanceBusinessKey(dokumentId)
                .setVariables(variablen)
                .correlateWithResult()
                .getProcessInstance().getId();
    }

    /** Nachricht UnterlagenEingegangen an die Anforderung, die der laufende Eingang aufgerufen hat. */
    private void neueKopieMelden(ProcessInstance eingang, String dokumentId) {
        ProcessInstance anforderung = runtimeService.createProcessInstanceQuery()
                .superProcessInstanceId(eingang.getId())
                .processDefinitionKey(Team1Konstanten.PROZESS_INFORMATION_ANFORDERN)
                .singleResult();
        if (anforderung == null) {
            throw FachlicherFehler.konflikt("Fuer Dokument " + dokumentId
                    + " laeuft schon ein Eingang, der keine neue Kopie angefordert hat.");
        }
        try {
            runtimeService.createMessageCorrelation(Team1Konstanten.NACHRICHT_UNTERLAGEN_EINGEGANGEN)
                    .processInstanceId(anforderung.getId())
                    .setVariable("nachgereichteDokumentId", dokumentId)
                    .correlateWithResult();
        } catch (MismatchingMessageCorrelationException e) {
            throw FachlicherFehler.konflikt("Die Anforderung fuer Dokument " + dokumentId
                    + " wartet gerade nicht auf die Kopie (z. B. waehrend einer Erinnerung).");
        }
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
