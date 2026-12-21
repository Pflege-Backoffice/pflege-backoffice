/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @hendranrm
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.abgleich.controller;

import de.thi.pflegebackoffice.team1.abgleich.dto.Abschlussansicht;
import de.thi.pflegebackoffice.team1.abgleich.service.AbschlussansichtService;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

// Abschlussansicht: liest, was der BPMN-Schritt "Abgleich festhalten" per PUT geschrieben hat
@Path("/api/v1/team1/vorgaenge")
@Tag(name = "Team 1 - Vorgangsuebersicht (lesend)")
@Produces(MediaType.APPLICATION_JSON)
public class AbschlussansichtController {

    @Inject
    AbschlussansichtService abschluss;

    @GET
    @Path("/{vorgangId}/ergebnisabgleich")
    @Operation(summary = "Abschlussansicht: erwartetes und tatsaechliches Ergebnis eines Vorgangs")
    public Abschlussansicht ansicht(@PathParam("vorgangId") String vorgangId) {
        return abschluss.ansicht(vorgangId);
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
