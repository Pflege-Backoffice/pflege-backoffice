/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: Hendran Rajvela Manimaran
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.prozess;

import de.thi.pflegebackoffice.shared.fehler.FachlicherFehler;
import de.thi.pflegebackoffice.shared.nachricht.Umschlag;
import de.thi.pflegebackoffice.team1.api.DokumentEingangDaten;
import de.thi.pflegebackoffice.team1.api.VorgangGestartetAntwort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.cibseven.bpm.engine.HistoryService;
import org.cibseven.bpm.engine.RuntimeService;

/**
 * Nimmt ein eingegangenes Dokument an und startet einen neuen Vorgang in
 * T1_RechnungErstattung ueber die Startnachricht DokumentEingegangen (E-T1-013).
 */
@ApplicationScoped
public class DokumentEingangDienst {

    @Inject
    RuntimeService runtimeService;

    @Inject
    HistoryService historyService;

    public VorgangGestartetAntwort annehmen(Umschlag<DokumentEingangDaten> anfrage) {

        // 1. Werte aus der Anfrage lesen
        String vorgangId = anfrage.vorgangskennung();
        String pflegehaushaltId = anfrage.pflegehaushaltskennung();
        String dokumentId = anfrage.nutzdaten().dokumentId();
        String herkunft = anfrage.nutzdaten().herkunft();
        if (herkunft == null) {
            herkunft = "Upload";
        }

        // 2. Pruefung: Team-1-Kennung?
        if (!vorgangId.startsWith("VG-T1-")) {
            throw new FachlicherFehler(400, "ungueltige-vorgangskennung",
                    "Ungueltige Vorgangskennung", "Die Vorgangskennung muss mit VG-T1- beginnen.");
        }

        // 3. Pruefung: gibt es den Vorgang schon?
        long anzahl = historyService.createHistoricProcessInstanceQuery()
                .processDefinitionKey("T1_RechnungErstattung")
                .processInstanceBusinessKey(vorgangId)
                .count();
        if (anzahl > 0) {
            throw FachlicherFehler.konflikt("Vorgang " + vorgangId + " existiert bereits.");
        }

        // 4. Nachricht an die Engine: neuer Vorgang
        runtimeService.createMessageCorrelation("DokumentEingegangen")
                .processInstanceBusinessKey(vorgangId)
                .setVariable("vorgangId", vorgangId)
                .setVariable("pflegehaushaltId", pflegehaushaltId)
                .setVariable("dokumentId", dokumentId)
                .setVariable("herkunft", herkunft)
                .correlateStartMessage();

        // 5. Antwort zurueckgeben
        return new VorgangGestartetAntwort(vorgangId, pflegehaushaltId, dokumentId, herkunft);
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
