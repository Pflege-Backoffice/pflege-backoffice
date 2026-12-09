/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.erkennung;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.Map;

/** "Erkennungsdienst erreichbar pruefen" in T1_DokumentdatenErkennen (per HTTP-Connector). */
@Path("/api/v1/team1/erkennung")
@Tag(name = "Team 1 - Prozessschritte (vom BPMN aufgerufen)")
@Produces(MediaType.APPLICATION_JSON)
public class ErkennungRessource {

    @ConfigProperty(name = "pflege.team1.erkennung.aktiv", defaultValue = "true")
    boolean aktiv;

    @GET
    @Path("/verfuegbarkeit")
    @Operation(summary = "Ist die automatische Dokumenterkennung erreichbar?")
    public Map<String, Boolean> verfuegbarkeit() {
        return Map.of("verfuegbar", aktiv);
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
