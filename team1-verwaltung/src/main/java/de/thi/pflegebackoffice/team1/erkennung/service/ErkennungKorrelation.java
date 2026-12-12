/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Jackson085
 * Hauptautor: @Jackson085 mit Co-Autor Claude Code (Anthropic)
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.erkennung.service;

import de.thi.pflegebackoffice.team1.erkennung.dto.Erkennungsergebnis;
import de.thi.pflegebackoffice.team1.Team1Konstanten;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.cibseven.bpm.engine.RuntimeService;
import org.jboss.logging.Logger;

import java.util.HashMap;
import java.util.Map;

/** Meldet das Ergebnis als ErkennungAbgeschlossen an den wartenden Prozess (ueber dokumentId). */
@ApplicationScoped
public class ErkennungKorrelation {

    private static final Logger LOG = Logger.getLogger(ErkennungKorrelation.class);

    @Inject
    RuntimeService runtimeService;

    @Transactional
    public void korrelieren(Erkennungsergebnis ergebnis) {
        if (ergebnis.dokumentId() == null || ergebnis.erkennungStatus() == null) {
            throw new IllegalArgumentException("dokumentId und erkennungStatus sind Pflicht");
        }
        String status = status(ergebnis.erkennungStatus());
        Map<String, Object> variablen = new HashMap<>();
        variablen.put("erkennungStatus", status);
        setzeWennVorhanden(variablen, "absender", ergebnis.absender());
        setzeWennVorhanden(variablen, "datum", ergebnis.datum());
        setzeWennVorhanden(variablen, "betragCent", ergebnis.betragCent());
        setzeWennVorhanden(variablen, "zeitraum", ergebnis.zeitraum());
        setzeWennVorhanden(variablen, "dokumentart", ergebnis.dokumentart());
        setzeWennVorhanden(variablen, "bezugsperson", ergebnis.bezugsperson());
        setzeWennVorhanden(variablen, "leistungsart", ergebnis.leistungsart());
        setzeWennVorhanden(variablen, "nachweisBeigefuegt", ergebnis.nachweisBeigefuegt());
        variablen.put("erkennungHinweis", hinweis(status, ergebnis.erkennungHinweis()));

        runtimeService.createMessageCorrelation(Team1Konstanten.NACHRICHT_ERKENNUNG_ABGESCHLOSSEN)
                .processInstanceVariableEquals("dokumentId", ergebnis.dokumentId())
                .setVariables(variablen)
                .correlateWithResult();
        LOG.infof("Erkennungsergebnis %s fuer Dokument %s gemeldet", ergebnis.erkennungStatus(), ergebnis.dokumentId());
    }

    /** Unbekannte Werte gelten als NICHT_VERFUEGBAR (Vertrag des Zwischenereignisses). */
    static String status(String erkennungStatus) {
        return "VORSCHLAG".equals(erkennungStatus) || "NICHT_MASCHINENLESBAR".equals(erkennungStatus)
                ? erkennungStatus : "NICHT_VERFUEGBAR";
    }

    /** Hinweis fuer die Pruefaufgabe; ein Vorschlag behaelt den Hinweis des KI-Dienstes. */
    static String hinweis(String status, String hinweisDienst) {
        return switch (status) {
            case "VORSCHLAG" -> hinweisDienst == null || hinweisDienst.isBlank()
                    ? "Vorschlag der automatischen Erkennung: alle Werte mit dem Dokument vergleichen. Unleserliche Angaben leer lassen."
                    : hinweisDienst;
            case "NICHT_MASCHINENLESBAR" -> "Die automatische Erkennung konnte das Dokument nicht lesen (z. B. handschriftlich"
                    + " oder Foto ohne erkennbaren Text) - bitte manuell erfassen. Ist es auch fuer Sie nicht lesbar,"
                    + " Frage nach der Lesbarkeit verneinen.";
            default -> "Automatische Erkennung nicht verfuegbar - bitte alle Daten manuell aus dem Dokument erfassen.";
        };
    }

    private static void setzeWennVorhanden(Map<String, Object> variablen, String name, Object wert) {
        if (wert != null) {
            variablen.put(name, wert);
        }
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
