/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.anforderung.controller;

import de.thi.pflegebackoffice.team1.anforderung.dto.AnforderungAbschlussAnfrage;
import de.thi.pflegebackoffice.team1.anforderung.dto.AnforderungAnfrage;
import de.thi.pflegebackoffice.team1.anforderung.dto.AnforderungAntwort;
import de.thi.pflegebackoffice.team1.anforderung.dto.ZustandAntwort;
import de.thi.pflegebackoffice.team1.anforderung.service.AnforderungService;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

// Unterlagen beim Kunden anfordern (T1_InformationAnfordern), aufgerufen per HTTP-Connector
@Path("/api/v1/team1/akte/anforderungen")
@Tag(name = "Team 1 - Akte (vom BPMN aufgerufen)")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AnforderungController {

    @Inject
    AnforderungService anforderung;

    @POST
    @Operation(summary = "Anforderung an den Kunden vermerken")
    public AnforderungAntwort anfordern(AnforderungAnfrage anfrage) {
        return anforderung.anfordern(anfrage);
    }

    @PUT
    @Path("/{anforderungId}/erfuellt")
    @Operation(summary = "Anforderung als erfuellt vermerken")
    public ZustandAntwort erfuellt(@PathParam("anforderungId") String anforderungId, AnforderungAbschlussAnfrage anfrage) {
        return new ZustandAntwort(anforderung.erfuellt(anfrage));
    }

    @PUT
    @Path("/{anforderungId}/nicht-beschaffbar")
    @Operation(summary = "Nichtbeschaffbarkeit dokumentieren")
    public ZustandAntwort nichtBeschaffbar(@PathParam("anforderungId") String anforderungId,
                                           AnforderungAbschlussAnfrage anfrage) {
        return new ZustandAntwort(anforderung.nichtBeschaffbar(anfrage));
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
