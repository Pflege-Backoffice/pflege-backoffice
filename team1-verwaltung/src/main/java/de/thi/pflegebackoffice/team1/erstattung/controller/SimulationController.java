/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Jackson085
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.erstattung.controller;

import de.thi.pflegebackoffice.shared.fehler.FachlicherFehler;
import de.thi.pflegebackoffice.shared.nachricht.Ereignis;
import de.thi.pflegebackoffice.shared.nachricht.Ereignistyp;
import de.thi.pflegebackoffice.team1.Team1Konstanten;
import de.thi.pflegebackoffice.team1.camel.EreignisVersand;
import de.thi.pflegebackoffice.team1.eingang.dto.EreignisAngenommenAntwort;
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
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.Map;
import java.util.Set;

/**
 * SIMULATION (Integrationspaket 7.5): Antworten von Team 2 und Team 3 von Hand einspielen, solange es deren
 * Bausteine nicht gibt. Das Ereignis geht in dieselbe Queue team1.eingang wie spaeter die echten Antworten;
 * die Modelle bleiben beim Austausch unveraendert.
 */
@Path("/api/v1/team1/simulation")
@Tag(name = "Team 1 - Simulation Team 2/3")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SimulationController {

    private static final Set<Ereignistyp> ERLAUBT = Set.of(Ereignistyp.FREIGABE_ERTEILT_ODER_VERWEIGERT,
            Ereignistyp.NACHRICHT_VERSANDT, Ereignistyp.ANTWORT_EINGEGANGEN, Ereignistyp.FRIST_ABGELAUFEN);

    @Inject
    EreignisVersand versand;

    @POST
    @Path("/ereignisse")
    @Operation(summary = "SIMULATION: Antwort von Team 2 oder Team 3 einspielen",
            description = "FREIGABE_ERTEILT_ODER_VERWEIGERT {freigabe, kommentar}; NACHRICHT_VERSANDT {versandStatus, nachrichtId}; "
                    + "ANTWORT_EINGEGANGEN {antwortTyp, text, nachfassAnzahl}; FRIST_ABGELAUFEN {nachfassAnzahl}. Korrelation ueber vorgangId.")
    public Response einspielen(@Valid @NotNull Ereignis<Map<String, Object>> ereignis) {
        if (!ERLAUBT.contains(ereignis.ereignistyp())) {
            throw new FachlicherFehler(400, "falscher-ereignistyp", "Falscher Ereignistyp", "Erlaubt: " + ERLAUBT + ".");
        }
        versand.senden(Team1Konstanten.QUEUE_EINGANG, ereignis);
        return Response.accepted(new EreignisAngenommenAntwort(ereignis.ereignisId(), null)).build();
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
