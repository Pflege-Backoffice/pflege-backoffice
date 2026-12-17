/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.eingang.controller;

import de.thi.pflegebackoffice.shared.fehler.FachlicherFehler;
import de.thi.pflegebackoffice.shared.nachricht.Ereignis;
import de.thi.pflegebackoffice.shared.nachricht.Ereignistyp;
import de.thi.pflegebackoffice.team1.Team1Konstanten;
import de.thi.pflegebackoffice.team1.eingang.dto.AntwortAngenommenAntwort;
import jakarta.inject.Inject;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.util.Map;
import org.apache.camel.CamelExecutionException;
import org.apache.camel.ProducerTemplate;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

/**
 * REST-Rueckruf von Team 2 und Team 3 fuer spaete Antworten auf einen Auftrag von Team 1 (E-011): Team 2
 * meldet FREIGABE_ERTEILT_ODER_VERWEIGERT, Team 3 ANTWORT_EINGEGANGEN, jeweils als Ereignis (Integrationspaket
 * 6.5) mit der korrelationsId aus dem Auftrag. Camel korreliert synchron mit dem wartenden Prozess
 * (T1_Kundenentscheidung bzw. T1_Einreichen); wartet keiner, antwortet der Endpunkt 409.
 */
@Path("/api/v1/team1/antworten")
@Tag(name = "Team 1 - Eingang von Team 2/3")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AntwortController {

    /** Welches Team welche Antwort schickt. */
    private static final Map<Ereignistyp, String> ERLAUBT = Map.of(
            Ereignistyp.FREIGABE_ERTEILT_ODER_VERWEIGERT, Team1Konstanten.QUELLE_TEAM2,
            Ereignistyp.ANTWORT_EINGEGANGEN, Team1Konstanten.QUELLE_TEAM3);

    @Inject
    ProducerTemplate producer;

    @POST
    @Operation(summary = "Spaete Antwort von Team 2 oder Team 3 auf einen Auftrag zustellen",
            description = "Ereignis mit korrelationsId aus dem Auftrag. Team 2: FREIGABE_ERTEILT_ODER_VERWEIGERT "
                    + "(nutzdaten freigabe, kommentar); Team 3: ANTWORT_EINGEGANGEN (nutzdaten antwortTyp, text, "
                    + "nachfassAnzahl). Eine schon zugestellte ereignisId wird ohne Fehler uebersprungen.")
    @APIResponse(responseCode = "200", description = "Dem wartenden Prozess zugestellt")
    @APIResponse(responseCode = "400", description = "Ungueltige Antwort (Typ, Absender, korrelationsId, Nutzdaten)")
    @APIResponse(responseCode = "409", description = "Kein Prozess wartet auf diese korrelationsId")
    public AntwortAngenommenAntwort zustellen(@NotNull Ereignis<Map<String, Object>> antwort) {
        String quelle = antwort.ereignistyp() == null ? null : ERLAUBT.get(antwort.ereignistyp());
        if (quelle == null) {
            throw new FachlicherFehler(400, "falscher-ereignistyp", "Falscher Ereignistyp",
                    "Erlaubt: " + ERLAUBT.keySet() + ".");
        }
        if (!quelle.equals(antwort.quelle())) {
            throw new FachlicherFehler(400, "falsche-quelle", "Falsche Quelle",
                    antwort.ereignistyp() + " kommt von " + quelle + ".");
        }
        try {
            producer.requestBody(Team1Konstanten.DIREKT_TEAM_EREIGNIS, antwort);
        } catch (CamelExecutionException ex) {
            throw TeamEingangFehler.uebersetzen(ex, "ungueltige-antwort", "Ungueltige Antwort");
        }
        return new AntwortAngenommenAntwort(antwort.ereignisId(), antwort.korrelationsId());
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
