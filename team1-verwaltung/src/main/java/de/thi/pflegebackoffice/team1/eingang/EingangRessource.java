/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.eingang;

import de.thi.pflegebackoffice.shared.nachricht.Ereignis;
import de.thi.pflegebackoffice.team1.Team1Konstanten;
import de.thi.pflegebackoffice.team1.camel.EreignisVersand;
import de.thi.pflegebackoffice.team1.eingang.EingangNachrichten.AnforderungAbschlussAnfrage;
import de.thi.pflegebackoffice.team1.eingang.EingangNachrichten.AnforderungAnfrage;
import de.thi.pflegebackoffice.team1.eingang.EingangNachrichten.AnforderungAntwort;
import de.thi.pflegebackoffice.team1.eingang.EingangNachrichten.DokumentenzuordnungGemeldet;
import de.thi.pflegebackoffice.team1.eingang.EingangNachrichten.ErfassenAnfrage;
import de.thi.pflegebackoffice.team1.eingang.EingangNachrichten.ErfassenAntwort;
import de.thi.pflegebackoffice.team1.eingang.EingangNachrichten.Erledigt;
import de.thi.pflegebackoffice.team1.eingang.EingangNachrichten.EskalationAnfrage;
import de.thi.pflegebackoffice.team1.eingang.EingangNachrichten.NachweisAnfrage;
import de.thi.pflegebackoffice.team1.eingang.EingangNachrichten.SuchenAnfrage;
import de.thi.pflegebackoffice.team1.eingang.EingangNachrichten.SuchenAntwort;
import de.thi.pflegebackoffice.team1.eingang.EingangNachrichten.UebergabeAnfrage;
import de.thi.pflegebackoffice.team1.eingang.EingangNachrichten.UebergabeAntwort;
import de.thi.pflegebackoffice.team1.eingang.EingangNachrichten.UnterlagenAnfrage;
import de.thi.pflegebackoffice.team1.eingang.EingangNachrichten.UnterlagenAntwort;
import de.thi.pflegebackoffice.team1.eingang.EingangNachrichten.VorgangAnhaengenAnfrage;
import de.thi.pflegebackoffice.team1.eingang.EingangNachrichten.ZuordnungMeldenAnfrage;
import de.thi.pflegebackoffice.team1.eingang.EingangNachrichten.ZustandAntwort;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.cibseven.bpm.engine.TaskService;
import org.cibseven.bpm.engine.task.Task;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.Map;

/**
 * Prozessschritte von Team 1 als REST-Endpunkte. Aufgerufen werden sie aus den BPMN-Modellen per
 * HTTP-Connector (Service- und Sendeaufgaben, E-008), nicht von Benutzern. Jeder Endpunkt antwortet mit
 * JSON; die Modelle lesen die Felder mit {@code S(response).prop(...)}.
 */
@Path("/api/v1/team1")
@Tag(name = "Team 1 - Prozessschritte (vom BPMN aufgerufen)")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EingangRessource {

    @Inject
    EingangDienst eingang;

    @Inject
    AnforderungDienst anforderung;

    @Inject
    EreignisVersand versand;

    @Inject
    TaskService taskService;

    @POST
    @Path("/eingaenge")
    @Operation(summary = "Eingang erfassen: Dokument in der Akte anlegen")
    public ErfassenAntwort erfassen(ErfassenAnfrage anfrage) {
        return eingang.erfassen(anfrage);
    }

    @POST
    @Path("/eingaenge/{dokumentId}/zuordnung-suchen")
    @Operation(summary = "Dokumentdaten speichern, Kandidaten und Dubletten in der Akte suchen")
    public SuchenAntwort zuordnungSuchen(@PathParam("dokumentId") String dokumentId, SuchenAnfrage anfrage) {
        return eingang.suchen(dokumentId, anfrage);
    }

    @PUT
    @Path("/eingaenge/{dokumentId}/vorgang")
    @Operation(summary = "Dokument einem laufenden Vorgang in der Akte hinzufuegen")
    public Erledigt vorgangAnhaengen(@PathParam("dokumentId") String dokumentId, VorgangAnhaengenAnfrage anfrage) {
        eingang.vorgangAnhaengen(dokumentId, anfrage);
        return Erledigt.JA;
    }

    @PUT
    @Path("/eingaenge/{dokumentId}/nachweis")
    @Operation(summary = "Nachweis in der Akte ablegen")
    public Erledigt nachweisAblegen(@PathParam("dokumentId") String dokumentId, NachweisAnfrage anfrage) {
        eingang.nachweisAblegen(dokumentId, anfrage);
        return Erledigt.JA;
    }

    @PUT
    @Path("/eingaenge/{dokumentId}/uebergabe")
    @Operation(summary = "Eingang an die Klaerungsstelle uebergeben")
    public UebergabeAntwort uebergeben(@PathParam("dokumentId") String dokumentId, UebergabeAnfrage anfrage) {
        return new UebergabeAntwort(eingang.uebergeben(dokumentId, anfrage.abschlussgrund()));
    }

    @POST
    @Path("/eingaenge/{dokumentId}/zuordnung-melden")
    @Operation(summary = "Ergebnis festhalten und DOKUMENTENZUORDNUNG_GEMELDET an alle Teams senden")
    public Erledigt zuordnungMelden(@PathParam("dokumentId") String dokumentId, ZuordnungMeldenAnfrage anfrage) {
        Ereignis<DokumentenzuordnungGemeldet> ereignis = eingang.zuordnungFesthalten(dokumentId, anfrage);
        versand.senden(Team1Konstanten.TOPIC_DOKUMENTENZUORDNUNG, ereignis);
        return Erledigt.JA;
    }

    @POST
    @Path("/eingaenge/{dokumentId}/rechnung-uebergeben")
    @Operation(summary = "Zugeordnete Rechnung an den Vorgang Rechnung erstatten uebergeben",
            description = "Startet T1_RechnungErstattung ueber die Nachricht NeueRechnungZugeordnet; "
                    + "die Prozessvariablen kommen als JSON-Objekt.")
    public Map<String, Object> rechnungUebergeben(@PathParam("dokumentId") String dokumentId,
                                                  Map<String, Object> variablen) {
        return Map.of("prozessinstanzId", eingang.rechnungUebergeben(dokumentId, variablen));
    }

    @POST
    @Path("/vorgaenge/{vorgangId}/unterlagen")
    @Operation(summary = "Nachgereichte Unterlage an die wartende Anforderung des Vorgangs melden")
    public UnterlagenAntwort unterlagenNachreichen(@PathParam("vorgangId") String vorgangId, UnterlagenAnfrage anfrage) {
        return eingang.unterlagenNachreichen(vorgangId, anfrage);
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

    @POST
    @Path("/aufgaben/eskalation")
    @Operation(summary = "Ueberfaellige Benutzeraufgabe an eine weitere Gruppe geben und hoeher priorisieren")
    public Erledigt eskalieren(EskalationAnfrage anfrage) {
        Task aufgabe = taskService.createTaskQuery()
                .processInstanceId(anfrage.prozessinstanzId())
                .taskDefinitionKey(anfrage.aufgabe())
                .singleResult();
        if (aufgabe == null) {
            return new Erledigt(false);
        }
        taskService.addCandidateGroup(aufgabe.getId(), anfrage.gruppe());
        if (anfrage.prioritaet() != null) {
            taskService.setPriority(aufgabe.getId(), anfrage.prioritaet());
        }
        return Erledigt.JA;
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
