/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Akte-Logik nach akte/AkteService verschoben
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Fachlichkeit aus den DPE-Modellen ergaenzt
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.eingang.service;

import de.thi.pflegebackoffice.team1.eingang.dto.DokumentenzuordnungGemeldet;
import de.thi.pflegebackoffice.shared.fehler.FachlicherFehler;
import de.thi.pflegebackoffice.shared.nachricht.Ereignis;
import de.thi.pflegebackoffice.shared.nachricht.Ereignistyp;
import de.thi.pflegebackoffice.team1.Team1Konstanten;
import de.thi.pflegebackoffice.team1.akte.service.AkteService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.cibseven.bpm.engine.MismatchingMessageCorrelationException;
import org.cibseven.bpm.engine.RuntimeService;
import org.jboss.logging.Logger;

import java.util.HashMap;
import java.util.Map;

/**
 * Nachrichten aus T1_Dokumenteingang an andere Prozesse und Teams: Ereignis DOKUMENTENZUORDNUNG_GEMELDET
 * bauen und den Vorgang Rechnung erstatten starten (immer {@code correlateWithResult}, E-008).
 */
@ApplicationScoped
public class EingangService {

    private static final Logger LOG = Logger.getLogger(EingangService.class);

    @Inject
    AkteService akte;

    @Inject
    RuntimeService runtimeService;

    /**
     * Datentransformation fuer die Route der Sendeaufgabe "Dokumentenzuordnung melden": Fachnachricht aus
     * dem Modell (dokumentId, abschlussgrund, herkunft, pflegehaushaltId, bezugVorgangId,
     * bestehenderVorgangId) -> gemeinsames Ereignis DOKUMENTENZUORDNUNG_GEMELDET. Das Eingangsergebnis
     * folgt aus dem Abschlussgrund. Liest und schreibt die Akte nicht.
     */
    public Ereignis<DokumentenzuordnungGemeldet> zuordnungAlsEreignis(Map<String, Object> nachricht) {
        String dokumentId = text(nachricht, "dokumentId");
        String abschlussgrund = text(nachricht, "abschlussgrund");
        String ergebnis = eingangErgebnis(abschlussgrund);
        String vorgangId = "BESTEHENDER_VORGANG".equals(ergebnis) ? text(nachricht, "bestehenderVorgangId") : null;
        return Ereignis.neu(Ereignistyp.DOKUMENTENZUORDNUNG_GEMELDET, Team1Konstanten.QUELLE,
                text(nachricht, "pflegehaushaltId"), vorgangId, dokumentId,
                new DokumentenzuordnungGemeldet(dokumentId, text(nachricht, "herkunft"), ergebnis,
                        AkteService.zuordnungsstatus(ergebnis).name(), abschlussgrund, text(nachricht, "bezugVorgangId"),
                        vorgangId, "UEBERGEBEN".equals(ergebnis) ? Team1Konstanten.KLAERUNGSSTELLE : null));
    }

    /** Ergebnis des Eingangs (fuer die anderen Teams) aus dem Abschlussgrund des Modells. */
    static String eingangErgebnis(String abschlussgrund) {
        return switch (abschlussgrund == null ? "" : abschlussgrund) {
            case "NACHWEIS_ABGELEGT", "NACHWEIS_ZU_GESCHLOSSENEM_VORGANG" -> "NACHWEIS_ABGELEGT";
            case "DEM_BESTEHENDEN_VORGANG_ZUGEORDNET" -> "BESTEHENDER_VORGANG";
            case "DUBLETTE_VERWORFEN" -> "VERWORFEN";
            default -> "UEBERGEBEN";
        };
    }

    /**
     * Nachricht NeueRechnungZugeordnet aus dem Nachrichten-Endereignis "Rechnung zur Erstattung uebergeben":
     * vermerkt die Rechnung in der Akte und startet T1_RechnungErstattung mit den Daten der Nachricht.
     * Wird die Nachricht erneut zugestellt, startet kein zweiter Vorgang.
     */
    @Transactional
    public void rechnungUebergeben(Map<String, Object> nachricht) {
        String dokumentId = text(nachricht, "dokumentId");
        if (!akte.rechnungVermerken(dokumentId, text(nachricht, "pflegehaushaltId"))) {
            LOG.infof("Rechnung %s wurde bereits uebergeben - kein zweiter Vorgang", dokumentId);
            return;
        }
        Map<String, Object> variablen = new HashMap<>();
        nachricht.forEach((name, wert) -> variablen.put(name, wert instanceof Integer i ? Long.valueOf(i) : wert));
        try {
            runtimeService.createMessageCorrelation(Team1Konstanten.NACHRICHT_NEUE_RECHNUNG)
                    .setVariables(variablen)
                    .correlateWithResult();
        } catch (MismatchingMessageCorrelationException e) {
            throw new FachlicherFehler(409, "kein-erstattungsprozess", "Erstattungsprozess nicht verfuegbar",
                    "Kein Prozess startet mit " + Team1Konstanten.NACHRICHT_NEUE_RECHNUNG + " (T1_RechnungErstattung deployt?).");
        }
    }

    private static String text(Map<String, Object> nachricht, String feld) {
        Object wert = nachricht.get(feld);
        return wert == null || wert.toString().isBlank() ? null : wert.toString();
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
