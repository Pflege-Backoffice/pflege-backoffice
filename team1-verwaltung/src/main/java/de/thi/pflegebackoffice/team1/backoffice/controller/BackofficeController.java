/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @irinalozovskaya
 * Hauptautor: KI-generiert (Claude, Anthropic)
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.backoffice.controller;

import de.thi.pflegebackoffice.team1.backoffice.dto.AbschlussAnfrage;
import de.thi.pflegebackoffice.team1.backoffice.dto.AufgabeDetail;
import de.thi.pflegebackoffice.team1.backoffice.dto.AufgabeKurz;
import de.thi.pflegebackoffice.team1.backoffice.dto.BackofficeVorgang;
import de.thi.pflegebackoffice.team1.backoffice.dto.BackofficeVorgangDetail;
import de.thi.pflegebackoffice.team1.backoffice.dto.UebernahmeAnfrage;
import de.thi.pflegebackoffice.team1.backoffice.service.AufgabenService;
import de.thi.pflegebackoffice.team1.backoffice.service.BackofficeVorgangService;
import de.thi.pflegebackoffice.team1.backoffice.service.DokumentDateiService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.io.File;
import java.util.List;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

/** Schnittstelle des Backoffice-UI (Sachbearbeiter): Aufgaben und Vorgangsuebersicht. */
@Path("/api/v1/team1/backoffice")
@Tag(name = "Team 1 - Backoffice (Sachbearbeiter-UI)")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BackofficeController {

    @Inject
    AufgabenService aufgaben;

    @Inject
    BackofficeVorgangService vorgaenge;

    @Inject
    DokumentDateiService dateien;

    @GET
    @Path("/aufgaben")
    @Operation(summary = "Offene Benutzeraufgaben")
    public List<AufgabeKurz> aufgaben() {
        return aufgaben.offene();
    }

    @GET
    @Path("/aufgaben/{aufgabeId}")
    @Operation(summary = "Aufgabe mit Formularfeldern")
    public AufgabeDetail aufgabe(@PathParam("aufgabeId") String aufgabeId) {
        return aufgaben.detail(aufgabeId);
    }

    @POST
    @Path("/aufgaben/{aufgabeId}/uebernahme")
    @Operation(summary = "Aufgabe uebernehmen")
    public Response uebernehmen(@PathParam("aufgabeId") String aufgabeId, @Valid UebernahmeAnfrage anfrage) {
        aufgaben.uebernehmen(aufgabeId, anfrage.bearbeiter());
        return Response.noContent().build();
    }

    @POST
    @Path("/aufgaben/{aufgabeId}/freigabe")
    @Operation(summary = "Uebernahme zurueckgeben")
    public Response freigeben(@PathParam("aufgabeId") String aufgabeId) {
        aufgaben.freigeben(aufgabeId);
        return Response.noContent().build();
    }

    @POST
    @Path("/aufgaben/{aufgabeId}/abschluss")
    @Operation(summary = "Aufgabe mit den Formulareingaben abschliessen")
    public Response abschliessen(@PathParam("aufgabeId") String aufgabeId, AbschlussAnfrage anfrage) {
        aufgaben.abschliessen(aufgabeId, anfrage);
        return Response.noContent().build();
    }

    @GET
    @Path("/vorgaenge")
    @Operation(summary = "Alle Team-1-Vorgaenge")
    public List<BackofficeVorgang> vorgaenge() {
        return vorgaenge.alle();
    }

    @GET
    @Path("/vorgaenge/{vorgangId}")
    @Operation(summary = "Vorgang mit Dokumenten, Nachweisen und offenen Aufgaben")
    public BackofficeVorgangDetail vorgang(@PathParam("vorgangId") String vorgangId) {
        return vorgaenge.detail(vorgangId);
    }

    @GET
    @Path("/dokumente/{dokumentId}/datei")
    @Produces("application/pdf")
    @Operation(summary = "PDF-Datei des Dokuments (zur Ansicht im Browser)")
    public Response datei(@PathParam("dokumentId") String dokumentId) {
        File pdf = dateien.datei(dokumentId).toFile();
        return Response.ok(pdf, "application/pdf")
                .header("Content-Disposition", "inline; filename=\"" + dokumentId + ".pdf\"")
                .build();
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
