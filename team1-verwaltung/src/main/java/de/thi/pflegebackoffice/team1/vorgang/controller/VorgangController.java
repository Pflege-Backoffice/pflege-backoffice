/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Jackson085
 * Hauptautor: @Jackson085 mit Co-Autor Claude Code (Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.vorgang.controller;

import de.thi.pflegebackoffice.team1.akte.dto.Erledigt;
import de.thi.pflegebackoffice.team1.vorgang.dto.EroeffnenAnfrage;
import de.thi.pflegebackoffice.team1.vorgang.dto.EroeffnenAntwort;
import de.thi.pflegebackoffice.team1.vorgang.dto.KlaerungsfallAnfrage;
import de.thi.pflegebackoffice.team1.vorgang.dto.KlaerungsfallAntwort;
import de.thi.pflegebackoffice.team1.vorgang.dto.SchliessenAnfrage;
import de.thi.pflegebackoffice.team1.vorgang.service.VorgangService;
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

/** Vorgang "Rechnung erstatten" eroeffnen, schliessen, uebergeben; aufgerufen aus den BPMN-Modellen per HTTP-Connector. */
@Path("/api/v1/team1/vorgaenge")
@Tag(name = "Team 1 - Vorgang (vom BPMN aufgerufen)")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class VorgangController {

    @Inject
    VorgangService vorgang;

    @POST
    @Operation(summary = "Vorgang eroeffnen: Vorgang zur Rechnung in der Akte anlegen")
    public EroeffnenAntwort eroeffnen(EroeffnenAnfrage anfrage) {
        return vorgang.eroeffnen(anfrage);
    }

    @PUT
    @Path("/{vorgangId}/schliessen")
    @Operation(summary = "Vorgang in der Akte schliessen: Endzustand und Grund festhalten")
    public Erledigt schliessen(@PathParam("vorgangId") String vorgangId, SchliessenAnfrage anfrage) {
        vorgang.schliessen(vorgangId, anfrage);
        return Erledigt.JA;
    }

    @PUT
    @Path("/{vorgangId}/klaerungsfall")
    @Operation(summary = "Klaerungsfall an die Klaerungsstelle uebergeben")
    public KlaerungsfallAntwort uebergeben(@PathParam("vorgangId") String vorgangId, KlaerungsfallAnfrage anfrage) {
        return vorgang.uebergeben(vorgangId, anfrage);
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
