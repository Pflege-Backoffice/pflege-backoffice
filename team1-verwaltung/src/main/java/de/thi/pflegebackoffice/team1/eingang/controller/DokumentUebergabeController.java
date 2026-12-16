/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.eingang.controller;

import de.thi.pflegebackoffice.shared.fachmodell.DokumentUebergabe;
import de.thi.pflegebackoffice.shared.fachmodell.Herkunft;
import de.thi.pflegebackoffice.shared.fehler.FachlicherFehler;
import de.thi.pflegebackoffice.shared.nachricht.Ereignis;
import de.thi.pflegebackoffice.shared.nachricht.Ereignistyp;
import de.thi.pflegebackoffice.shared.nachricht.NachrichtenFormate;
import de.thi.pflegebackoffice.team1.Team1Konstanten;
import de.thi.pflegebackoffice.team1.eingang.dto.UebergabeAngenommenAntwort;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.util.Map;
import org.apache.camel.CamelExecutionException;
import org.apache.camel.ProducerTemplate;
import org.cibseven.bpm.engine.MismatchingMessageCorrelationException;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

/**
 * REST-Eingang fuer Team 2 und Team 3 (E-010): Sie uebergeben Team 1 synchron eine Rechnung oder einen
 * Nachweis, als schlichtes {@link DokumentUebergabe}-Objekt ohne Ereignisrahmen. Team 1 legt den Rahmen
 * selbst an (fuer Ereignisprotokoll und Korrelation) und gibt ihn ueber Camel (direct) an die Korrelation;
 * die Antwort sagt, ob der Dokumenteingang die Uebergabe angenommen hat.
 */
@Path("/api/v1/team1/dokumentuebergaben")
@Tag(name = "Team 1 - Eingang von Team 2/3")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class DokumentUebergabeController {

    @Inject
    ProducerTemplate producer;

    @POST
    @Operation(summary = "Rechnung oder Nachweis von Team 2 oder Team 3 uebergeben",
            description = "Startet den Dokumenteingang oder liefert die neue Kopie, auf die ein laufender "
                    + "Eingang wartet. herkunft ist TEAM2 oder TEAM3 und nennt den Absender.")
    @APIResponse(responseCode = "200", description = "Vom Dokumenteingang angenommen")
    @APIResponse(responseCode = "400", description = "Ungueltige Uebergabe")
    @APIResponse(responseCode = "409", description = "Fuer das Dokument laeuft schon ein Eingang oder er ist abgeschlossen")
    public UebergabeAngenommenAntwort uebergeben(@Valid @NotNull DokumentUebergabe uebergabe) {
        String quelle = switch (uebergabe.herkunft()) {
            case TEAM2 -> Team1Konstanten.QUELLE_TEAM2;
            case TEAM3 -> Team1Konstanten.QUELLE_TEAM3;
            default -> throw new FachlicherFehler(400, "falsche-herkunft", "Falsche Herkunft",
                    "Erlaubt: " + Herkunft.TEAM2 + ", " + Herkunft.TEAM3 + ".");
        };
        @SuppressWarnings("unchecked")
        Map<String, Object> nutzdaten = NachrichtenFormate.JSON_MAPPER.convertValue(uebergabe, Map.class);
        Ereignis<Map<String, Object>> ereignis = Ereignis.neu(Ereignistyp.RECHNUNG_ODER_NACHWEIS_UEBERGEBEN,
                quelle, uebergabe.pflegehaushaltId(), uebergabe.absenderVorgangId(), null, nutzdaten);
        try {
            producer.requestBody(Team1Konstanten.DIREKT_TEAM_EREIGNIS, ereignis);
        } catch (CamelExecutionException ex) {
            throw uebersetzen(ex.getCause() != null ? ex.getCause() : ex);
        }
        return new UebergabeAngenommenAntwort(uebergabe.dokumentId());
    }

    private static RuntimeException uebersetzen(Throwable fehler) {
        if (fehler instanceof FachlicherFehler f) {
            return f;
        }
        if (fehler instanceof MismatchingMessageCorrelationException) {
            return FachlicherFehler.konflikt(fehler.getMessage());
        }
        if (fehler instanceof IllegalArgumentException) {
            return new FachlicherFehler(400, "ungueltige-uebergabe", "Ungueltige Uebergabe", fehler.getMessage());
        }
        return fehler instanceof RuntimeException r ? r : new IllegalStateException(fehler);
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
