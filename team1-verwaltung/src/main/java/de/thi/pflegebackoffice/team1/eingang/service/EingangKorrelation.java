/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Fachlichkeit aus den DPE-Modellen ergaenzt
 * Geaendert: @Johannes-01 (KI-generiert, Claude Code) – Team 2/3 per REST; spaete Antworten ueber korrelationsId
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.eingang.service;

import de.thi.pflegebackoffice.shared.fachmodell.Dokumentart;
import de.thi.pflegebackoffice.shared.fachmodell.Herkunft;
import de.thi.pflegebackoffice.shared.nachricht.Ereignis;
import de.thi.pflegebackoffice.team1.Team1Konstanten;
import de.thi.pflegebackoffice.team1.akte.model.Ereignisprotokoll;
import de.thi.pflegebackoffice.team1.eingang.dto.FortsetzenAnfrage;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.cibseven.bpm.engine.RuntimeService;
import org.cibseven.bpm.engine.runtime.MessageCorrelationBuilder;
import org.jboss.logging.Logger;

import java.util.HashMap;
import java.util.Map;
import static de.thi.pflegebackoffice.team1.Texte.text;

/**
 * Ordnet eine Nachricht dem passenden Prozess zu: aus der Queue team1.eingang (Kundenportal, Posteingang)
 * oder synchron aus {@code POST /api/v1/team1/dokumentuebergaben} und {@code /antworten} (Team 2/3). Genau ein
 * Prozess muss passen, sonst
 * geht die Nachricht in die Fehler-Queue bzw. der Aufruf scheitert.
 * - DOKUMENT_EINGEGANGEN (Kunde, Posteingang) und RECHNUNG_ODER_NACHWEIS_UEBERGEBEN (Team 2/3) starten
 *   T1_Dokumenteingang; wartet der Eingang derselben Dokumentnummer auf eine neue Kopie, setzt das
 *   Dokument stattdessen diese Anforderung fort.
 * - UNTERLAGEN_NICHT_VORHANDEN geht an die wartende Anforderung (ueber dokumentId oder bezugVorgangId).
 * - ANTWORT_EINGEGANGEN (Team 3) und FREIGABE_ERTEILT_ODER_VERWEIGERT (Team 2) sind die spaeten Antworten auf
 *   einen REST-Auftrag von Team 1 (REST-Rueckruf, E-011); sie gehen an den Prozess, der mit derselben
 *   korrelationsId wartet.
 * Jedes Ereignis kommt ins Ereignisprotokoll; ein schon bekanntes wird uebersprungen.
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
            case ANTWORT_EINGEGANGEN -> antwortAnAuftrag(e, Team1Konstanten.NACHRICHT_ANTWORT_EINGEGANGEN,
                    Map.of("antwortTyp", textOder(e, "antwortTyp", "UNBEKANNT"), "rueckfrageText", textOder(e, "text", ""),
                            "nachfassAnzahl", zahl(e, "nachfassAnzahl")));
            case FREIGABE_ERTEILT_ODER_VERWEIGERT -> antwortAnAuftrag(e, Team1Konstanten.NACHRICHT_FREIGABE_EINGEGANGEN,
                    Map.of("freigabe", pflicht(e, "freigabe"), "kommentar", textOder(e, "kommentar", "")));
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
                herkunft == null ? Herkunft.UPLOAD.name() : Herkunft.vonWert(herkunft).name(), e.pflegehaushaltId(),
                text(e, "bezugVorgangId"), weitere);
    }

    private void dokumentUebergeben(Ereignis<?> e) {
        Map<String, Object> weitere = new HashMap<>();
        weitere.put("dateiname", text(e, "dateiname"));
        weitere.put("bezeichnung", text(e, "bezeichnung"));
        String art = text(e, "dokumentart");
        if (art != null) {
            weitere.put("dokumentart", Dokumentart.vonWert(art).name());
        }
        String herkunft = text(e, "herkunft");
        String bpmnHerkunft = herkunft == null ? quellTeam(e) : Herkunft.vonWert(herkunft).name();
        // vorgangId ist der Vorgang des Senders (Team 2/3) -> fuer uns der Bezugsvorgang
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
     * "Wartende Anforderung fortsetzen": Nachricht UnterlagenEingegangen an die Anforderung des Vorgangs.
     * Die Anforderung wartet waehrend ihrer ganzen Laufzeit (Empfangsaufgabe, Erinnerung parallel),
     * eine erneute Zustellung ist deshalb nicht noetig. Wartet keine, liefert die Methode false.
     */
    public boolean anforderungFortsetzen(String vorgangId, FortsetzenAnfrage a) {
        return !runtimeService.createMessageCorrelation(Team1Konstanten.NACHRICHT_UNTERLAGEN_EINGEGANGEN)
                .processInstanceVariableEquals("vorgangId", vorgangId)
                .setVariable("nachgereichteDokumentId", a.dokumentId())
                .setVariable("nachgereichteDokumentart", a.dokumentart())
                .setVariable("nachgereichteLeistungsart", a.leistungsart())
                .correlateAllWithResult().isEmpty();
    }

    /** Spaete Antwort von Team 2/3 an den Prozess, der mit derselben korrelationsId wartet. */
    private void antwortAnAuftrag(Ereignis<?> e, String nachricht, Map<String, Object> variablen) {
        if (e.korrelationsId() == null || e.korrelationsId().isBlank()) {
            throw new IllegalArgumentException("korrelationsId fehlt in " + e.ereignistyp());
        }
        runtimeService.createMessageCorrelation(nachricht)
                .processInstanceVariableEquals("korrelationsId", e.korrelationsId())
                .setVariables(variablen)
                .correlateWithResult();
    }

    private static String textOder(Ereignis<?> e, String feld, String sonst) {
        String wert = text(e, feld);
        return wert == null ? sonst : wert;
    }

    private static Long zahl(Ereignis<?> e, String feld) {
        String wert = text(e, feld);
        try {
            return wert == null ? 0L : Long.valueOf(wert);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Nutzdatenfeld " + feld + " ist keine Zahl: " + wert, ex);
        }
    }

    private static String quellTeam(Ereignis<?> e) {
        String quelle = e.quelle() == null ? "" : e.quelle();
        return quelle.startsWith("team3") ? Herkunft.TEAM3.name() : Herkunft.TEAM2.name();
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
