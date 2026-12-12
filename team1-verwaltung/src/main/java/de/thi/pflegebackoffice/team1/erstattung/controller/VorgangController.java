/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Jackson085
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.erstattung.controller;

import de.thi.pflegebackoffice.team1.akte.dto.Erledigt;
import de.thi.pflegebackoffice.team1.erstattung.dto.AbgleichAnfrage;
import de.thi.pflegebackoffice.team1.erstattung.dto.EinreichungAnfrage;
import de.thi.pflegebackoffice.team1.erstattung.dto.EinreichungAntwort;
import de.thi.pflegebackoffice.team1.erstattung.dto.EroeffnenAnfrage;
import de.thi.pflegebackoffice.team1.erstattung.dto.FreigabeAnfrage;
import de.thi.pflegebackoffice.team1.erstattung.dto.RueckmeldungAnfrage;
import de.thi.pflegebackoffice.team1.erstattung.dto.VersandAnfrage;
import de.thi.pflegebackoffice.team1.erstattung.dto.VersandStandAntwort;
import de.thi.pflegebackoffice.team1.erstattung.service.EinreichungService;
import de.thi.pflegebackoffice.team1.erstattung.dto.NachweisPruefenAnfrage;
import de.thi.pflegebackoffice.team1.erstattung.dto.NachweisPruefenAntwort;
import de.thi.pflegebackoffice.team1.erstattung.service.NachweisService;
import de.thi.pflegebackoffice.team1.erstattung.dto.EroeffnenAntwort;
import de.thi.pflegebackoffice.team1.erstattung.dto.KlaerungsfallAnfrage;
import de.thi.pflegebackoffice.team1.erstattung.dto.KlaerungsfallAntwort;
import de.thi.pflegebackoffice.team1.erstattung.dto.SchliessenAnfrage;
import de.thi.pflegebackoffice.team1.erstattung.service.VorgangService;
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

/** Vorgang "Rechnung erstatten" als REST-Endpunkte, aufgerufen aus den BPMN-Modellen per HTTP-Connector. */
@Path("/api/v1/team1/vorgaenge")
@Tag(name = "Team 1 - Vorgang (vom BPMN aufgerufen)")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class VorgangController {

    @Inject
    VorgangService vorgang;

    @Inject
    NachweisService nachweis;

    @Inject
    EinreichungService einreichung;

    @POST
    @Operation(summary = "Vorgang eroeffnen: Vorgang zur Rechnung in der Akte anlegen")
    public EroeffnenAntwort eroeffnen(EroeffnenAnfrage anfrage) {
        return vorgang.eroeffnen(anfrage);
    }

    @POST
    @Path("/{vorgangId}/nachweis-pruefen")
    @Operation(summary = "Nachweis in der Akte pruefen: beigefuegt, nachgereicht oder schon abgelegt?")
    public NachweisPruefenAntwort nachweisPruefen(@PathParam("vorgangId") String vorgangId, NachweisPruefenAnfrage anfrage) {
        return nachweis.pruefen(vorgangId, anfrage);
    }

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

    @PUT
    @Path("/{vorgangId}/ergebnisabgleich")
    @Operation(summary = "Abgleich festhalten: erwartetes und tatsaechliches Ergebnis, Abweichung")
    public Erledigt abgleich(@PathParam("vorgangId") String vorgangId, AbgleichAnfrage anfrage) {
        einreichung.abgleich(vorgangId, anfrage);
        return Erledigt.JA;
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
