/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – aus eingang/EingangRessource; Pfade unter /akte, Eskalation in prozess/AufgabenController
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Fachlichkeit aus den DPE-Modellen ergaenzt
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.akte.controller;

import de.thi.pflegebackoffice.team1.akte.service.AkteService;
import de.thi.pflegebackoffice.team1.akte.service.AnforderungService;
import de.thi.pflegebackoffice.team1.akte.dto.AnforderungAbschlussAnfrage;
import de.thi.pflegebackoffice.team1.akte.dto.AnforderungAnfrage;
import de.thi.pflegebackoffice.team1.akte.dto.AnforderungAntwort;
import de.thi.pflegebackoffice.team1.akte.dto.ErfassenAnfrage;
import de.thi.pflegebackoffice.team1.akte.dto.ErfassenAntwort;
import de.thi.pflegebackoffice.team1.akte.dto.Erledigt;
import de.thi.pflegebackoffice.team1.akte.dto.GeschlossenerVorgangAnfrage;
import de.thi.pflegebackoffice.team1.akte.dto.GeschlossenerVorgangAntwort;
import de.thi.pflegebackoffice.team1.akte.dto.HinweisAnfrage;
import de.thi.pflegebackoffice.team1.akte.dto.HinweisAntwort;
import de.thi.pflegebackoffice.team1.akte.dto.NachweisAnfrage;
import de.thi.pflegebackoffice.team1.akte.dto.SuchenAnfrage;
import de.thi.pflegebackoffice.team1.akte.dto.SuchenAntwort;
import de.thi.pflegebackoffice.team1.akte.dto.UebergabeAnfrage;
import de.thi.pflegebackoffice.team1.akte.dto.UebergabeAntwort;
import de.thi.pflegebackoffice.team1.akte.dto.VorgangAnhaengenAnfrage;
import de.thi.pflegebackoffice.team1.akte.dto.ZustandAntwort;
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


/**
 * Akte-Service von Team 1: Dokumente und Anforderungen als REST-Endpunkte. Aufgerufen werden sie aus den
 * BPMN-Modellen per HTTP-Connector (Serviceaufgaben, E-008), nicht von Benutzern. Jeder Endpunkt antwortet
 * mit JSON; die Modelle lesen die Felder mit {@code S(response).prop(...)}.
 */
@Path("/api/v1/team1/akte")
@Tag(name = "Team 1 - Akte (vom BPMN aufgerufen)")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AkteController {

    @Inject
    AkteService akte;

    @Inject
    AnforderungService anforderung;

    @POST
    @Path("/dokumente")
    @Operation(summary = "Eingang erfassen: Dokument in der Akte anlegen")
    public ErfassenAntwort erfassen(ErfassenAnfrage anfrage) {
        return akte.erfassen(anfrage);
    }

    @POST
    @Path("/dokumente/{dokumentId}/zuordnung-suchen")
    @Operation(summary = "Dokumentdaten speichern, Kandidaten und Dubletten in der Akte suchen")
    public SuchenAntwort zuordnungSuchen(@PathParam("dokumentId") String dokumentId, SuchenAnfrage anfrage) {
        return akte.suchen(dokumentId, anfrage);
    }

    @PUT
    @Path("/dokumente/{dokumentId}/vorgang")
    @Operation(summary = "Dokument einem laufenden Vorgang in der Akte hinzufuegen")
    public Erledigt vorgangAnhaengen(@PathParam("dokumentId") String dokumentId, VorgangAnhaengenAnfrage anfrage) {
        akte.vorgangAnhaengen(dokumentId, anfrage);
        return Erledigt.JA;
    }

    @PUT
    @Path("/dokumente/{dokumentId}/nachweis")
    @Operation(summary = "Nachweis in der Akte ablegen")
    public Erledigt nachweisAblegen(@PathParam("dokumentId") String dokumentId, NachweisAnfrage anfrage) {
        akte.nachweisAblegen(dokumentId, anfrage);
        return Erledigt.JA;
    }

    @PUT
    @Path("/dokumente/{dokumentId}/uebergabe")
    @Operation(summary = "Eingang an die Klaerungsstelle uebergeben")
    public UebergabeAntwort uebergeben(@PathParam("dokumentId") String dokumentId, UebergabeAnfrage anfrage) {
        return new UebergabeAntwort(akte.uebergeben(dokumentId, anfrage.abschlussgrund()));
    }

    @POST
    @Path("/dokumente/{dokumentId}/geschlossener-vorgang")
    @Operation(summary = "Vorgang suchen, der wegen des fehlenden Nachweises schon geschlossen wurde")
    public GeschlossenerVorgangAntwort geschlossenerVorgang(@PathParam("dokumentId") String dokumentId,
                                                           GeschlossenerVorgangAnfrage anfrage) {
        return akte.geschlossenenVorgangSuchen(dokumentId, anfrage);
    }

    @PUT
    @Path("/vorgaenge/{vorgangId}/hinweis")
    @Operation(summary = "Hinweis fuer die Sachbearbeitung im laufenden Vorgang setzen")
    public HinweisAntwort hinweis(@PathParam("vorgangId") String vorgangId, HinweisAnfrage anfrage) {
        return new HinweisAntwort(akte.hinweisSetzen(vorgangId, anfrage));
    }

    @POST
    @Path("/anforderungen")
    @Operation(summary = "Anforderung an den Kunden vermerken")
    public AnforderungAntwort anfordern(AnforderungAnfrage anfrage) {
        return anforderung.anfordern(anfrage);
    }

    @PUT
    @Path("/anforderungen/{anforderungId}/erfuellt")
    @Operation(summary = "Anforderung als erfuellt vermerken")
    public ZustandAntwort erfuellt(@PathParam("anforderungId") String anforderungId, AnforderungAbschlussAnfrage anfrage) {
        return new ZustandAntwort(anforderung.erfuellt(anfrage));
    }

    @PUT
    @Path("/anforderungen/{anforderungId}/nicht-beschaffbar")
    @Operation(summary = "Nichtbeschaffbarkeit dokumentieren")
    public ZustandAntwort nichtBeschaffbar(@PathParam("anforderungId") String anforderungId,
                                           AnforderungAbschlussAnfrage anfrage) {
        return new ZustandAntwort(anforderung.nichtBeschaffbar(anfrage));
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
