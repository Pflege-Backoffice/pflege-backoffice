/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @irinalozovskaya
 * Hauptautor: KI-generiert (Claude, Anthropic)
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.portal.controller;

import de.thi.pflegebackoffice.team1.Team1Konstanten;
import de.thi.pflegebackoffice.team1.portal.dto.PortalVorgang;
import de.thi.pflegebackoffice.team1.portal.dto.PortalVorgangDetail;
import de.thi.pflegebackoffice.team1.portal.service.PortalService;
import jakarta.inject.Inject;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.List;

/** Lesende Schnittstelle des Kundenportals: Vorgaenge eines Pflegehaushalts ansehen. */
@Path("/api/v1/team1/portal")
@Tag(name = "Team 1 - Kundenportal")
@Produces(MediaType.APPLICATION_JSON)
public class PortalController {

    @Inject
    PortalService portal;

    @GET
    @Path("/vorgaenge")
    @Operation(summary = "Vorgaenge eines Pflegehaushalts auflisten (neueste zuerst)")
    @APIResponse(responseCode = "200", description = "Liste, kann leer sein")
    @APIResponse(responseCode = "400", description = "pflegehaushaltId fehlt oder ist ungueltig")
    @APIResponse(responseCode = "404", description = "Pflegehaushalt unbekannt")
    public List<PortalVorgang> vorgaenge(
            @QueryParam("pflegehaushaltId") @NotBlank
            @Pattern(regexp = Team1Konstanten.HAUSHALT_MUSTER) String pflegehaushaltId) {
        return portal.vorgaenge(pflegehaushaltId);
    }

    @GET
    @Path("/vorgaenge/{vorgangId}")
    @Operation(summary = "Ein Vorgang mit Dokumenten und offenem Nachweis")
    @APIResponse(responseCode = "200", description = "Vorgang gefunden")
    @APIResponse(responseCode = "404", description = "Vorgang oder Pflegehaushalt unbekannt, oder der Vorgang gehoert nicht zum Haushalt")
    public PortalVorgangDetail vorgang(
            @PathParam("vorgangId") @Pattern(regexp = Team1Konstanten.VORGANG_MUSTER) String vorgangId,
            @QueryParam("pflegehaushaltId") @NotBlank
            @Pattern(regexp = Team1Konstanten.HAUSHALT_MUSTER) String pflegehaushaltId) {
        return portal.vorgang(pflegehaushaltId, vorgangId);
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
