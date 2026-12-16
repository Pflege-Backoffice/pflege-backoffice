/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.eingang.camel;

import de.thi.pflegebackoffice.team1.Team1Konstanten;
import de.thi.pflegebackoffice.team1.eingang.service.EingangKorrelation;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.apache.camel.builder.RouteBuilder;

/**
 * Eingang von Team 2 und 3 per REST ({@code POST /api/v1/team1/dokumentuebergaben}, {@code /antworten}): synchron (direct) an die
 * Korrelation. Bewusst ohne Fehler-Queue: Ein Fehler geht an den Aufrufer zurueck, der REST-Endpunkt
 * uebersetzt ihn in eine Fehlerantwort.
 */
@ApplicationScoped
public class TeamEingangRouten extends RouteBuilder {

    @Inject
    EingangKorrelation korrelation;

    @Override
    public void configure() {
        from(Team1Konstanten.DIREKT_TEAM_EREIGNIS).routeId("team1-eingang-rest")
                .log("REST-Eingang von ${body.quelle}: ${body.ereignistyp} ${body.ereignisId}")
                .bean(korrelation, "verarbeiten");
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
