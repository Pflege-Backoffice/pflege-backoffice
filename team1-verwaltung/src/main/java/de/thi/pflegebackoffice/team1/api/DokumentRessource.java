/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: Hendran Rajvela Manimaran
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.api;

import de.thi.pflegebackoffice.shared.nachricht.Umschlag;
import de.thi.pflegebackoffice.team1.prozess.DokumentEingangDienst;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.net.URI;

/**
 * REST-Eingang von Team 1: ein eingegangenes Dokument startet einen neuen Vorgang.
 */
@Path("/api/v1/team1")
@Tag(name = "Team 1 - Verwaltung und Erstattung")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class DokumentRessource {

    @Inject
    DokumentEingangDienst dienst;

    @POST
    @Path("/dokumente")
    @Operation(summary = "Dokument eingegangen: neuen Vorgang starten")
    @APIResponse(responseCode = "201", description = "Vorgang gestartet")
    @APIResponse(responseCode = "400", description = "Ungueltige Anfrage")
    @APIResponse(responseCode = "409", description = "Vorgang existiert bereits")
    public Response dokumentAnnehmen(@Valid @NotNull Umschlag<DokumentEingangDaten> anfrage) {
        VorgangGestartetAntwort antwort = dienst.annehmen(anfrage);
        return Response.created(URI.create("/api/v1/team1/vorgaenge/" + antwort.vorgangId()))
                .entity(antwort)
                .build();
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
