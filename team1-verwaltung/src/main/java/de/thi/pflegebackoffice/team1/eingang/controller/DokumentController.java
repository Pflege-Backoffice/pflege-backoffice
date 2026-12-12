/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: Hendran Rajvela Manimaran
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 * Geaendert: @Johannes-01 (KI-generiert, Claude Code) – Ereignis-Rahmen; legt das Ereignis in die Queue
 *            team1.eingang (202) statt den Prozess selbst zu starten; Meldung "Unterlagen nicht vorhanden"
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.eingang.controller;

import de.thi.pflegebackoffice.team1.eingang.dto.DokumentEingangDaten;
import de.thi.pflegebackoffice.team1.eingang.dto.EreignisAngenommenAntwort;
import de.thi.pflegebackoffice.team1.eingang.dto.UnterlagenNichtVorhandenDaten;
import de.thi.pflegebackoffice.shared.fehler.FachlicherFehler;
import de.thi.pflegebackoffice.shared.nachricht.Ereignis;
import de.thi.pflegebackoffice.shared.nachricht.Ereignistyp;
import de.thi.pflegebackoffice.team1.Team1Konstanten;
import de.thi.pflegebackoffice.team1.camel.EreignisVersand;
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

/**
 * REST-Eingang von Team 1 fuer Oberflaechen (Kundenportal, Posteingang im Backoffice). Die Endpunkte
 * pruefen das {@link Ereignis} und legen es in die Queue {@code team1.eingang}; von dort startet Camel
 * den Dokumenteingang bzw. korreliert an das wartende Nachrichten-Zwischenereignis. Andere Systeme
 * und Teams schicken dieselben Ereignisse direkt in die Queue.
 */
@Path("/api/v1/team1")
@Tag(name = "Team 1 - Verwaltung und Erstattung")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class DokumentController {

    @Inject
    EreignisVersand versand;

    @POST
    @Path("/dokumente")
    @Operation(summary = "Dokument eingegangen: Dokumenteingang starten",
            description = "Upload im Kundenportal oder Erfassung im Posteingang. Erwartet der Eingang dieser "
                    + "Dokumentnummer gerade eine neue Kopie, setzt das Dokument die Anforderung fort.")
    @APIResponse(responseCode = "202", description = "Angenommen, wird asynchron verarbeitet")
    @APIResponse(responseCode = "400", description = "Ungueltige Anfrage")
    public Response dokumentAnnehmen(@Valid @NotNull Ereignis<DokumentEingangDaten> anfrage) {
        pruefeTyp(anfrage, Ereignistyp.DOKUMENT_EINGEGANGEN);
        return angenommen(anfrage, anfrage.nutzdaten().dokumentId());
    }

    @POST
    @Path("/unterlagen-nicht-vorhanden")
    @Operation(summary = "Kunde meldet: angeforderte Unterlagen nicht vorhanden",
            description = "Setzt die wartende Anforderung (Dokumenteingang oder Vorgang) fort.")
    @APIResponse(responseCode = "202", description = "Angenommen, wird asynchron verarbeitet")
    @APIResponse(responseCode = "400", description = "Ungueltige Anfrage")
    public Response unterlagenNichtVorhanden(@Valid @NotNull Ereignis<UnterlagenNichtVorhandenDaten> anfrage) {
        pruefeTyp(anfrage, Ereignistyp.UNTERLAGEN_NICHT_VORHANDEN);
        return angenommen(anfrage, anfrage.nutzdaten().dokumentId());
    }

    private Response angenommen(Ereignis<?> ereignis, String dokumentId) {
        versand.senden(Team1Konstanten.QUEUE_EINGANG, ereignis);
        return Response.accepted(new EreignisAngenommenAntwort(ereignis.ereignisId(), dokumentId)).build();
    }

    private static void pruefeTyp(Ereignis<?> ereignis, Ereignistyp erwartet) {
        if (ereignis.ereignistyp() != erwartet) {
            throw new FachlicherFehler(400, "falscher-ereignistyp", "Falscher Ereignistyp",
                    "Erwartet wird " + erwartet + ".");
        }
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
