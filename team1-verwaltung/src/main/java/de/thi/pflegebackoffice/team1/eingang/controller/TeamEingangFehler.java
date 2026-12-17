/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.eingang.controller;

import de.thi.pflegebackoffice.shared.fehler.FachlicherFehler;
import org.apache.camel.CamelExecutionException;
import org.cibseven.bpm.engine.MismatchingMessageCorrelationException;

/**
 * Uebersetzt Fehler der synchronen Korrelation (direct-Route) fuer die REST-Endpunkte von Team 2 und 3 in
 * Fehlerantworten: kein passender Prozess = 409, ungueltiger Inhalt = 400.
 */
final class TeamEingangFehler {

    private TeamEingangFehler() {
    }

    static RuntimeException uebersetzen(CamelExecutionException ex, String code, String titel) {
        Throwable fehler = ex.getCause() != null ? ex.getCause() : ex;
        if (fehler instanceof FachlicherFehler f) {
            return f;
        }
        if (fehler instanceof MismatchingMessageCorrelationException) {
            return FachlicherFehler.konflikt(fehler.getMessage());
        }
        if (fehler instanceof IllegalArgumentException) {
            return new FachlicherFehler(400, code, titel, fehler.getMessage());
        }
        return fehler instanceof RuntimeException r ? r : new IllegalStateException(fehler);
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
