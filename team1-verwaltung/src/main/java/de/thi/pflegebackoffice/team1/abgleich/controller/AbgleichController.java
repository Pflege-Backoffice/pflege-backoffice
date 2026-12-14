/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Jackson085
 * Hauptautor: @Jackson085 mit Co-Autor Claude Code (Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.abgleich.controller;

import de.thi.pflegebackoffice.team1.abgleich.dto.AbgleichAnfrage;
import de.thi.pflegebackoffice.team1.abgleich.service.AbgleichService;
import de.thi.pflegebackoffice.team1.akte.dto.Erledigt;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

// Ergebnis abgleichen (T1_ErgebnisAbgleichen), aufgerufen per HTTP-Connector
@Path("/api/v1/team1/vorgaenge")
@Tag(name = "Team 1 - Ergebnisabgleich (vom BPMN aufgerufen)")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AbgleichController {

    @Inject
    AbgleichService abgleich;

    @PUT
    @Path("/{vorgangId}/ergebnisabgleich")
    @Operation(summary = "Abgleich festhalten: erwartetes und tatsaechliches Ergebnis, Abweichung")
    public Erledigt abgleich(@PathParam("vorgangId") String vorgangId, AbgleichAnfrage anfrage) {
        abgleich.abgleich(vorgangId, anfrage);
        return Erledigt.JA;
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
