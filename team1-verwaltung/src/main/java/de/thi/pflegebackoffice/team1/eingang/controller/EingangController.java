/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Jackson085
 * Hauptautor: @Jackson085 mit Co-Autor Claude Code (Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.eingang.controller;

import de.thi.pflegebackoffice.team1.eingang.dto.FortsetzenAnfrage;
import de.thi.pflegebackoffice.team1.eingang.dto.FortsetzenAntwort;
import de.thi.pflegebackoffice.team1.eingang.service.EingangKorrelation;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

/** Schritte des Dokumenteingangs, die eine Antwort brauchen (Serviceaufgabe, Folie 07 Fall 1). */
@Path("/api/v1/team1/eingang")
@Tag(name = "Team 1 - Eingang (vom BPMN aufgerufen)")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EingangController {

    @Inject
    EingangKorrelation korrelation;

    @POST
    @Path("/vorgaenge/{vorgangId}/fortsetzen")
    @Operation(summary = "Wartende Anforderung des Vorgangs mit dem nachgereichten Dokument fortsetzen")
    public FortsetzenAntwort fortsetzen(@PathParam("vorgangId") String vorgangId, FortsetzenAnfrage anfrage) {
        return new FortsetzenAntwort(korrelation.anforderungFortsetzen(vorgangId, anfrage));
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
