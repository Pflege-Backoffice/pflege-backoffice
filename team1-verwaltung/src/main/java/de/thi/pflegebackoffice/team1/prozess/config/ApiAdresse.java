/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – aus eingang/ nach prozess/ verschoben
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.prozess.config;

import jakarta.inject.Named;
import jakarta.inject.Singleton;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * Basisadresse der Team-1-REST-API fuer die BPMN-Modelle: Service-Tasks rufen
 * {@code ${team1Api.basisUrl}/akte/...} per HTTP-Connector auf (E-008).
 * Konfiguriert in {@code pflege.team1.api-basis-url}.
 */
@Singleton
@Named("team1Api")
public class ApiAdresse {

    @ConfigProperty(name = "pflege.team1.api-basis-url")
    String basisUrl;

    public String getBasisUrl() {
        return basisUrl;
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
