/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @irinalozovskaya
 * Hauptautor: KI-generiert (Claude, Anthropic)
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.eingang.controller;

import de.thi.pflegebackoffice.shared.fehler.FachlicherFehler;
import de.thi.pflegebackoffice.team1.Team1Konstanten;
import de.thi.pflegebackoffice.team1.eingang.service.DokumentUploadService;
import jakarta.inject.Inject;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.multipart.FileUpload;

/**
 * Datei-Upload des Kundenportals: nimmt ein PDF entgegen, legt es unter der neuen Dokumentnummer ab
 * und startet damit den Dokumenteingang (Ereignis DOKUMENT_EINGEGANGEN, herkunft UPLOAD).
 */
@Path("/api/v1/team1")
@Tag(name = "Team 1 - Verwaltung und Erstattung")
@Produces(MediaType.APPLICATION_JSON)
public class DokumentUploadController {

    @Inject
    DokumentUploadService upload;

    @POST
    @Path("/dokumente/upload")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Operation(summary = "PDF hochladen: Dokumenteingang starten",
            description = "Multipart-Formular mit den Pflichtfeldern datei (PDF) und pflegehaushaltId; "
                    + "optional bezugVorgangId, wenn das Dokument zu einem Vorgang gehoert (z. B. nachgereichter Nachweis). "
                    + "Der Server vergibt die Dokumentnummer, legt die Datei ab und schickt das Ereignis "
                    + "DOKUMENT_EINGEGANGEN in die Queue team1.eingang.")
    @APIResponse(responseCode = "202", description = "Angenommen, wird asynchron verarbeitet")
    @APIResponse(responseCode = "400", description = "Datei oder Pflegehaushalt fehlt, Datei leer, zu gross oder kein PDF")
    public Response hochladen(@RestForm("datei") FileUpload datei,
                              @RestForm("pflegehaushaltId") @NotBlank
                              @Pattern(regexp = Team1Konstanten.HAUSHALT_MUSTER) String pflegehaushaltId,
                              @RestForm("bezugVorgangId")
                              @Pattern(regexp = Team1Konstanten.VORGANG_MUSTER) String bezugVorgangId) {
        if (datei == null || datei.uploadedFile() == null) {
            throw new FachlicherFehler(400, "datei-fehlt", "Datei fehlt",
                    "Das Formularfeld datei mit dem PDF fehlt.");
        }
        return Response.accepted(upload.annehmen(datei.uploadedFile(), datei.fileName(), pflegehaushaltId,
                bezugVorgangId)).build();
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
