/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @hendranrm
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.vorgang.controller;

import de.thi.pflegebackoffice.shared.fachmodell.VorgangsuebersichtEintrag;
import de.thi.pflegebackoffice.team1.vorgang.service.VorgangsuebersichtService;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.List;

/** Gemeinsame Vorgangsuebersicht, nur lesend: fuer Oberflaechen und die anderen Teams. */
@Path("/api/v1/team1/vorgaenge")
@Tag(name = "Team 1 - Vorgangsuebersicht (lesend)")
@Produces(MediaType.APPLICATION_JSON)
public class VorgangsuebersichtController {

    @Inject
    VorgangsuebersichtService uebersicht;

    @GET
    @Operation(summary = "Vorgaenge auflisten, optional nur die eines Pflegehaushalts")
    public List<VorgangsuebersichtEintrag> liste(@QueryParam("pflegehaushaltId") String pflegehaushaltId) {
        return uebersicht.liste(pflegehaushaltId);
    }

    @GET
    @Path("/{vorgangId}")
    @Operation(summary = "Stand eines Vorgangs: Zustand, naechste Aktion, Frist und Ergebnis")
    public VorgangsuebersichtEintrag eintrag(@PathParam("vorgangId") String vorgangId) {
        return uebersicht.eintrag(vorgangId);
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
