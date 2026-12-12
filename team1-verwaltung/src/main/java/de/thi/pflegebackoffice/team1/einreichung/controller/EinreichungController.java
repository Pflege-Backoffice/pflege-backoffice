/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Jackson085
 * Hauptautor: @Jackson085 mit Co-Autor Claude Code (Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.einreichung.controller;

import de.thi.pflegebackoffice.team1.akte.dto.Erledigt;
import de.thi.pflegebackoffice.team1.einreichung.dto.EinreichungAnfrage;
import de.thi.pflegebackoffice.team1.einreichung.dto.EinreichungAntwort;
import de.thi.pflegebackoffice.team1.einreichung.dto.FreigabeAnfrage;
import de.thi.pflegebackoffice.team1.einreichung.dto.RueckmeldungAnfrage;
import de.thi.pflegebackoffice.team1.einreichung.dto.VersandAnfrage;
import de.thi.pflegebackoffice.team1.einreichung.dto.VersandStandAntwort;
import de.thi.pflegebackoffice.team1.einreichung.service.EinreichungService;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

// Einreichung vorbereiten, freigeben, uebermitteln, Rueckmeldung (T1_EinreichungFreigeben, T1_Einreichen)
@Path("/api/v1/team1/vorgaenge")
@Tag(name = "Team 1 - Einreichung (vom BPMN aufgerufen)")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EinreichungController {

    @Inject
    EinreichungService einreichung;

    @POST
    @Path("/{vorgangId}/einreichungen")
    @Operation(summary = "Einreichung vorbereiten: Inhalt, Empfaenger, Anlagen und erwartete Folge fuer die Freigabe")
    public EinreichungAntwort einreichungVorbereiten(@PathParam("vorgangId") String vorgangId, EinreichungAnfrage anfrage) {
        return einreichung.vorbereiten(vorgangId, anfrage);
    }

    @PUT
    @Path("/{vorgangId}/einreichung/freigabe")
    @Operation(summary = "Freigabe festhalten: Entscheidung des Kunden zur letzten Einreichung")
    public Erledigt freigabe(@PathParam("vorgangId") String vorgangId, FreigabeAnfrage anfrage) {
        einreichung.freigabe(vorgangId, anfrage);
        return Erledigt.JA;
    }

    @PUT
    @Path("/{vorgangId}/einreichung/versand")
    @Operation(summary = "Uebermittlung protokollieren: Einreichung ist an Team 3 raus")
    public Erledigt versand(@PathParam("vorgangId") String vorgangId, VersandAnfrage anfrage) {
        einreichung.versand(vorgangId, anfrage);
        return Erledigt.JA;
    }

    @GET
    @Path("/{vorgangId}/einreichung/versand")
    @Operation(summary = "Versandstand: ist schon eine Einreichung an Team 3 raus (fuer die Ruecknahme beim Abbruch)")
    public VersandStandAntwort versandStand(@PathParam("vorgangId") String vorgangId) {
        return einreichung.versandStand(vorgangId);
    }

    @POST
    @Path("/{vorgangId}/rueckmeldungen")
    @Operation(summary = "Rueckmeldung festhalten: Antwort der Gegenstelle oder keine Antwort trotz Nachfassen")
    public Erledigt rueckmeldung(@PathParam("vorgangId") String vorgangId, RueckmeldungAnfrage anfrage) {
        einreichung.rueckmeldung(vorgangId, anfrage);
        return Erledigt.JA;
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
