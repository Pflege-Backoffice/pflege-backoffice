/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Jackson085
 * Hauptautor: @Jackson085 mit Co-Autor Claude Code (Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.prozess.config;

import jakarta.inject.Named;
import jakarta.inject.Singleton;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * REST-Adressen von Team 2 und Team 3 fuer die Service-Tasks: {@code ${partnerApi.team2}/vorgaenge/eroeffnet}.
 * Team 2/3 gelten fuer Team 1 als interne Dienste (Vorgabe Prof.), daher direkter Aufruf (Vorlesung 07, Fall 1).
 */
@Singleton
@Named("partnerApi")
public class PartnerAdressen {

    @ConfigProperty(name = "pflege.team2.api-basis-url")
    String team2;

    @ConfigProperty(name = "pflege.team3.api-basis-url")
    String team3;

    public String getTeam2() {
        return team2;
    }

    public String getTeam3() {
        return team3;
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
