/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: Hendran Rajvela Manimaran
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 * Geaendert: @Johannes-01 (KI-generiert, Claude Code) – Ereignis-Rahmen, startet T1_Dokumenteingang
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.api;

import de.thi.pflegebackoffice.shared.nachricht.Ereignis;
import de.thi.pflegebackoffice.shared.fehler.FachlicherFehler;
import de.thi.pflegebackoffice.shared.nachricht.Ereignistyp;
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
 * REST-Eingang von Team 1: ein eingegangenes Dokument startet einen Dokumenteingang (T1_Dokumenteingang).
 * Rahmen ist das {@link Ereignis} mit Typ DOKUMENT_EINGEGANGEN (vorgangId darf fehlen).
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
    // KI-GENERIERT START (Claude Code, Anthropic) – @Johannes-01: Ereignis statt Umschlag, Eingang statt Vorgang
    @Operation(summary = "Dokument eingegangen: Dokumenteingang starten")
    @APIResponse(responseCode = "201", description = "Dokumenteingang gestartet")
    @APIResponse(responseCode = "400", description = "Ungueltige Anfrage")
    @APIResponse(responseCode = "409", description = "Fuer das Dokument gibt es schon einen Eingang")
    public Response dokumentAnnehmen(@Valid @NotNull Ereignis<DokumentEingangDaten> anfrage) {
        if (anfrage.ereignistyp() != Ereignistyp.DOKUMENT_EINGEGANGEN) {
            throw new FachlicherFehler(400, "falscher-ereignistyp", "Falscher Ereignistyp",
                    "Erwartet wird DOKUMENT_EINGEGANGEN.");
        }
        EingangGestartetAntwort antwort = dienst.annehmen(anfrage);
        return Response.created(URI.create("/api/v1/team1/dokumente/" + antwort.dokumentId()))
                .entity(antwort)
                .build();
    }
    // KI-GENERIERT ENDE (Claude Code, Anthropic)
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
