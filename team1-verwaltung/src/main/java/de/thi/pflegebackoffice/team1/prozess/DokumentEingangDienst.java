/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: Hendran Rajvela Manimaran
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 * Geaendert: @Johannes-01 (KI-generiert, Claude Code) – startet jetzt T1_Dokumenteingang statt eines Vorgangs
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.prozess;

import de.thi.pflegebackoffice.shared.fehler.FachlicherFehler;
import de.thi.pflegebackoffice.shared.nachricht.Ereignis;
import de.thi.pflegebackoffice.team1.Team1Konstanten;
import de.thi.pflegebackoffice.team1.api.DokumentEingangDaten;
import de.thi.pflegebackoffice.team1.api.EingangGestartetAntwort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.cibseven.bpm.engine.HistoryService;
import org.cibseven.bpm.engine.RuntimeService;
import org.cibseven.bpm.engine.runtime.MessageCorrelationResult;

import java.util.HashMap;
import java.util.Map;

/**
 * Nimmt ein eingegangenes Dokument an und startet dafuer einen Dokumenteingang (T1_Dokumenteingang).
 * Ein Vorgang entsteht erst, wenn der Eingang eine neue Rechnung zuordnet (Geschaeftsmodell 5.2).
 * Business Key der Eingangsinstanz ist die dokumentId: ein Eingang je Dokument.
 */
@ApplicationScoped
public class DokumentEingangDienst {

    @Inject
    RuntimeService runtimeService;

    @Inject
    HistoryService historyService;

    /** REST: Upload im Kundenportal oder Erfassung im Posteingang (Nachricht DokumentEingegangen). */
    public EingangGestartetAntwort annehmen(Ereignis<DokumentEingangDaten> anfrage) {
        DokumentEingangDaten daten = anfrage.nutzdaten();
        String herkunft = daten.herkunft() == null ? "Upload" : daten.herkunft();
        Map<String, Object> weitere = new HashMap<>();
        weitere.put("dateiname", daten.dateiname());
        return starten(Team1Konstanten.NACHRICHT_DOKUMENT_EINGEGANGEN, daten.dokumentId(), herkunft,
                anfrage.pflegehaushaltId(), null, weitere);
    }

    /**
     * Startet T1_Dokumenteingang ueber eine seiner beiden Startnachrichten.
     *
     * @param nachricht      DokumentEingegangen oder RechnungOderNachweisUebergeben
     * @param bezugVorgangId Vorgang von Team 2/3, aus dem das Dokument kommt, sonst {@code null}
     * @param weitere        zusaetzliche Prozessvariablen (z. B. dateiname, dokumentart)
     * @throws FachlicherFehler 409, wenn es fuer das Dokument schon einen Eingang gibt
     */
    public EingangGestartetAntwort starten(String nachricht, String dokumentId, String herkunft,
                                           String pflegehaushaltId, String bezugVorgangId,
                                           Map<String, Object> weitere) {
        long anzahl = historyService.createHistoricProcessInstanceQuery()
                .processDefinitionKey(Team1Konstanten.PROZESS_DOKUMENTEINGANG)
                .processInstanceBusinessKey(dokumentId)
                .count();
        if (anzahl > 0) {
            throw FachlicherFehler.konflikt("Fuer Dokument " + dokumentId + " gibt es bereits einen Eingang.");
        }
        Map<String, Object> variablen = new HashMap<>(weitere);
        variablen.put("dokumentId", dokumentId);
        variablen.put("herkunft", herkunft);
        variablen.put("pflegehaushaltId", pflegehaushaltId == null ? "" : pflegehaushaltId);
        if (bezugVorgangId != null) {
            variablen.put("bezugVorgangId", bezugVorgangId);
        }
        MessageCorrelationResult ergebnis = runtimeService.createMessageCorrelation(nachricht)
                .processInstanceBusinessKey(dokumentId)
                .setVariables(variablen)
                .correlateWithResult();
        return new EingangGestartetAntwort(dokumentId, ergebnis.getProcessInstance().getId(),
                pflegehaushaltId, herkunft);
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
