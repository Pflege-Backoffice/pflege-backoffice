/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.eingang.service;

import de.thi.pflegebackoffice.shared.fachmodell.Herkunft;
import de.thi.pflegebackoffice.shared.nachricht.Ereignis;
import de.thi.pflegebackoffice.team1.Team1Konstanten;
import de.thi.pflegebackoffice.team1.akte.model.Ereignisprotokoll;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.cibseven.bpm.engine.MismatchingMessageCorrelationException;
import org.cibseven.bpm.engine.RuntimeService;
import org.cibseven.bpm.engine.runtime.MessageCorrelationBuilder;
import org.jboss.logging.Logger;

import java.util.HashMap;
import java.util.Map;

/**
 * Ordnet eine Nachricht aus der Queue {@code team1.eingang} dem passenden Prozess zu. Immer
 * {@code correlateWithResult}: Genau ein Prozess muss passen, sonst geht die Nachricht in die Fehler-Queue.
 * <ul>
 *   <li>DOKUMENT_EINGEGANGEN (Kundenportal, Posteingang; auch ueber {@code POST /api/v1/team1/dokumente}):
 *       T1_Dokumenteingang starten. Wartet der Eingang dieser Dokumentnummer auf eine neue Kopie, ist es
 *       diese Kopie -> Nachricht UnterlagenEingegangen an die wartende Anforderung (E-T1-018).</li>
 *   <li>RECHNUNG_ODER_NACHWEIS_UEBERGEBEN (Team 2/3) -> ebenso.</li>
 *   <li>UNTERLAGEN_NICHT_VORHANDEN (Kunde; auch ueber {@code POST /api/v1/team1/unterlagen-nicht-vorhanden}) -> Nachricht UnterlagenNichtVorhanden an die wartende
 *       Anforderung (ueber {@code dokumentId} oder {@code bezugVorgangId} in den Nutzdaten).</li>
 * </ul>
 * Jedes verarbeitete Ereignis kommt ins Ereignisprotokoll; ein schon bekanntes wird uebersprungen.
 */
@ApplicationScoped
public class EingangKorrelation {

    private static final Logger LOG = Logger.getLogger(EingangKorrelation.class);

    @Inject
    RuntimeService runtimeService;

    @Inject
    EingangStart eingangStart;

    @Transactional
    public void verarbeiten(Ereignis<?> e) {
        if (e.ereignisId() == null || e.ereignistyp() == null) {
            throw new IllegalArgumentException("ereignisId und ereignistyp sind Pflicht");
        }
        if (Ereignisprotokoll.istBekannt(e.ereignisId())) {
            LOG.infof("Ereignis %s ist schon verarbeitet - uebersprungen", e.ereignisId());
            return;
        }
        switch (e.ereignistyp()) {
            case DOKUMENT_EINGEGANGEN -> dokumentEingegangen(e);
            case RECHNUNG_ODER_NACHWEIS_UEBERGEBEN -> dokumentUebergeben(e);
            case UNTERLAGEN_NICHT_VORHANDEN -> unterlagenNichtVorhanden(e);
            default -> throw new IllegalArgumentException(e.ereignistyp() + " ist keine Nachricht an Team 1");
        }
        if (e.pflegehaushaltId() != null && !e.pflegehaushaltId().isBlank()) {
            Ereignisprotokoll.ausEreignis(e).persist();
        }
    }

    private void dokumentEingegangen(Ereignis<?> e) {
        Map<String, Object> weitere = new HashMap<>();
        weitere.put("dateiname", text(e, "dateiname"));
        String herkunft = text(e, "herkunft");
        eingangStart.annehmen(Team1Konstanten.NACHRICHT_DOKUMENT_EINGEGANGEN, pflicht(e, "dokumentId"),
                herkunft == null ? Herkunft.UPLOAD.wert() : herkunft, e.pflegehaushaltId(), null, weitere);
    }

    private void dokumentUebergeben(Ereignis<?> e) {
        Map<String, Object> weitere = new HashMap<>();
        weitere.put("dateiname", text(e, "dateiname"));
        weitere.put("bezeichnung", text(e, "bezeichnung"));
        String art = text(e, "dokumentart");
        if (art != null) {
            weitere.put("dokumentart", art.toLowerCase());   // JSON: RECHNUNG -> BPMN: rechnung
        }
        String herkunft = text(e, "herkunft");               // JSON: TEAM2 -> BPMN: Team2
        String bpmnHerkunft = herkunft == null ? quellTeam(e) : herkunftWert(herkunft);
        // vorgangId ist der Vorgang des Senders (Team 2/3) -> fuer uns der Bezugsvorgang (OP-012)
        String bezug = text(e, "bezugVorgangId") != null ? text(e, "bezugVorgangId") : e.vorgangId();
        eingangStart.annehmen(Team1Konstanten.NACHRICHT_DOKUMENT_UEBERGEBEN, pflicht(e, "dokumentId"),
                bpmnHerkunft, e.pflegehaushaltId(), bezug, weitere);
    }

    private void unterlagenNichtVorhanden(Ereignis<?> e) {
        MessageCorrelationBuilder nachricht =
                runtimeService.createMessageCorrelation(Team1Konstanten.NACHRICHT_UNTERLAGEN_NICHT_VORHANDEN)
                        .setVariable("nichtVorhandenGrund", text(e, "grund"));
        String dokumentId = text(e, "dokumentId");
        if (dokumentId != null) {
            nachricht.processInstanceVariableEquals("dokumentId", dokumentId);
        } else {
            nachricht.processInstanceVariableEquals("vorgangId", pflicht(e, "bezugVorgangId"));
        }
        nachricht.correlateWithResult();
    }

    /**
     * Nachricht UnterlagenEingegangen aus der Sendeaufgabe "Wartende Anforderung fortsetzen": setzt die
     * Anforderung des Vorgangs fort, die gerade am Nachrichten-Zwischenereignis wartet (genau eine,
     * {@code correlateWithResult}). Laeuft fuer den Vorgang eine Anforderung, die gerade nicht wartet
     * (z. B. waehrend der Erinnerung), wirft die Methode {@link AnforderungWartetNicht}; Camel stellt die
     * Nachricht dann spaeter erneut zu. Laeuft keine, gibt es nichts fortzusetzen.
     */
    public void unterlagenEingegangen(Map<String, Object> nachricht) {
        String vorgangId = String.valueOf(nachricht.get("vorgangId"));
        try {
            runtimeService.createMessageCorrelation(Team1Konstanten.NACHRICHT_UNTERLAGEN_EINGEGANGEN)
                    .processInstanceVariableEquals("vorgangId", vorgangId)
                    .setVariable("nachgereichteDokumentId", nachricht.get("dokumentId"))
                    .setVariable("nachgereichteDokumentart", nachricht.get("dokumentart"))
                    .setVariable("nachgereichteLeistungsart", nachricht.get("leistungsart"))
                    .correlateWithResult();
        } catch (MismatchingMessageCorrelationException e) {
            long laufend = runtimeService.createProcessInstanceQuery()
                    .processDefinitionKey(Team1Konstanten.PROZESS_INFORMATION_ANFORDERN)
                    .variableValueEquals("vorgangId", vorgangId)
                    .count();
            if (laufend > 0) {
                throw new AnforderungWartetNicht("Anforderung fuer " + vorgangId + " wartet gerade nicht");
            }
            LOG.infof("Fuer %s wartet keine Anforderung - Dokument %s liegt nur in der Akte",
                    vorgangId, nachricht.get("dokumentId"));
        }
    }

    /** Eine Anforderung laeuft, wartet aber gerade nicht auf Unterlagen: spaeter erneut zustellen. */
    public static class AnforderungWartetNicht extends RuntimeException {
        public AnforderungWartetNicht(String nachricht) {
            super(nachricht);
        }
    }

    /** Akzeptiert den Konstantennamen (TEAM2) und den BPMN-Wert (Team2). */
    private static String herkunftWert(String herkunft) {
        for (Herkunft h : Herkunft.values()) {
            if (h.name().equalsIgnoreCase(herkunft) || h.wert().equalsIgnoreCase(herkunft)) {
                return h.wert();
            }
        }
        throw new IllegalArgumentException("Unbekannte Herkunft " + herkunft);
    }

    private static String quellTeam(Ereignis<?> e) {
        String quelle = e.quelle() == null ? "" : e.quelle();
        return quelle.startsWith("team3") ? Herkunft.TEAM3.wert() : Herkunft.TEAM2.wert();
    }

    private static String text(Ereignis<?> e, String feld) {
        Object wert = e.nutzdatenFeld(feld);
        return wert == null || wert.toString().isBlank() ? null : wert.toString();
    }

    private static String pflicht(Ereignis<?> e, String feld) {
        String wert = text(e, feld);
        if (wert == null) {
            throw new IllegalArgumentException("Nutzdatenfeld " + feld + " fehlt in " + e.ereignistyp());
        }
        return wert;
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
