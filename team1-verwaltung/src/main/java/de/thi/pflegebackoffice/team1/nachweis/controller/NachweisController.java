/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Jackson085
 * Hauptautor: @Jackson085 mit Co-Autor Claude Code (Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.nachweis.controller;

import de.thi.pflegebackoffice.team1.nachweis.dto.NachweisPruefenAnfrage;
import de.thi.pflegebackoffice.team1.nachweis.dto.NachweisPruefenAntwort;
import de.thi.pflegebackoffice.team1.nachweis.service.NachweisService;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

// Nachweis in der Akte pruefen (T1_NachweisePruefen), aufgerufen per HTTP-Connector
@Path("/api/v1/team1/vorgaenge")
@Tag(name = "Team 1 - Nachweis (vom BPMN aufgerufen)")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class NachweisController {

    @Inject
    NachweisService nachweis;

    @POST
    @Path("/{vorgangId}/nachweis-pruefen")
    @Operation(summary = "Nachweis in der Akte pruefen: beigefuegt, nachgereicht oder schon abgelegt?")
    public NachweisPruefenAntwort nachweisPruefen(@PathParam("vorgangId") String vorgangId, NachweisPruefenAnfrage anfrage) {
        return nachweis.pruefen(vorgangId, anfrage);
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
