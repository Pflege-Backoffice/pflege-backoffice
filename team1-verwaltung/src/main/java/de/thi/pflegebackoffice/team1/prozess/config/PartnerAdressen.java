/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Jackson085
 * Hauptautor: @Jackson085 mit Co-Autor Claude Code (Anthropic)
 * Geaendert: @Johannes-01 (KI-generiert, Claude Code) – Empfaenger von Meldungen aus T1_Teamempfaenger (ersetzt TeamAdressen)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.prozess.config;

import de.thi.pflegebackoffice.team1.Team1Konstanten;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.inject.Singleton;
import java.util.List;
import org.cibseven.bpm.engine.DecisionService;
import org.cibseven.bpm.engine.variable.Variables;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * REST-Adressen von Team 2 und Team 3 fuer die Service-Tasks: {@code ${partnerApi.team2}/vorgaenge/eroeffnet}.
 * Team 2/3 gelten fuer Team 1 als interne Dienste (Vorgabe Prof.), daher direkter Aufruf (Vorlesung 07, Fall 1).
 * Meldungen an mehrere Teams laufen als Mehrfachinstanz ueber {@code ${partnerApi.empfaenger('<EREIGNISTYP>')}};
 * welche Teams eine Meldung bekommen, steht in der Tabelle T1_Teamempfaenger.
 */
@Singleton
@Named("partnerApi")
public class PartnerAdressen {

    @ConfigProperty(name = "pflege.team2.api-basis-url")
    String team2;

    @ConfigProperty(name = "pflege.team3.api-basis-url")
    String team3;

    @Inject
    DecisionService decisionService;

    public String getTeam2() {
        return team2;
    }

    public String getTeam3() {
        return team3;
    }

    /** Basisadressen der Teams, die die Meldung bekommen (leer, wenn keines). */
    public List<String> empfaenger(String ereignistyp) {
        return decisionService.evaluateDecisionTableByKey(Team1Konstanten.DMN_TEAMEMPFAENGER,
                        Variables.putValue("ereignistyp", ereignistyp))
                .collectEntries("team").stream()
                .map(team -> switch (String.valueOf(team)) {
                    case "TEAM2" -> team2;
                    case "TEAM3" -> team3;
                    default -> throw new IllegalStateException("Unbekanntes Team " + team + " in "
                            + Team1Konstanten.DMN_TEAMEMPFAENGER);
                })
                .toList();
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
