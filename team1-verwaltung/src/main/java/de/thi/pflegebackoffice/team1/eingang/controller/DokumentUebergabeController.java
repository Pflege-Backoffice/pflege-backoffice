/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 * Geaendert: @irinalozovskaya (KI-generiert, Claude) – PDF-Datei als multipart-Variante der Uebergabe
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.eingang.controller;

import de.thi.pflegebackoffice.shared.fachmodell.DokumentUebergabe;
import de.thi.pflegebackoffice.shared.fachmodell.Dokumentart;
import de.thi.pflegebackoffice.shared.fachmodell.Herkunft;
import de.thi.pflegebackoffice.shared.fehler.FachlicherFehler;
import de.thi.pflegebackoffice.shared.nachricht.Ereignis;
import de.thi.pflegebackoffice.shared.nachricht.Ereignistyp;
import de.thi.pflegebackoffice.shared.nachricht.NachrichtenFormate;
import de.thi.pflegebackoffice.team1.Team1Konstanten;
import de.thi.pflegebackoffice.team1.eingang.dto.UebergabeAngenommenAntwort;
import de.thi.pflegebackoffice.team1.eingang.service.UebergabeDateiService;
import jakarta.inject.Inject;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.util.Map;
import java.util.Set;
import org.apache.camel.CamelExecutionException;
import org.apache.camel.ProducerTemplate;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.multipart.FileUpload;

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

    // Verantwortlich: @irinalozovskaya
    @Inject
    UebergabeDateiService dateien;

    @Inject
    Validator validator;

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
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
            throw TeamEingangFehler.uebersetzen(ex, "ungueltige-uebergabe", "Ungueltige Uebergabe");
        }
        return new UebergabeAngenommenAntwort(uebergabe.dokumentId());
    }

    // Verantwortlich: @irinalozovskaya
    @POST
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Operation(summary = "Rechnung oder Nachweis von Team 2 oder Team 3 mit PDF-Datei uebergeben",
            description = "Multipart-Formular mit dem PDF im Feld datei. Pflicht: dokumentId, pflegehaushaltId, "
                    + "herkunft (TEAM2 oder TEAM3) und dokumentart (RECHNUNG oder NACHWEIS); optional: bezeichnung, "
                    + "bezugVorgangId, absenderVorgangId und dateiname. Team 1 legt die Datei als <dokumentId>.pdf ab. "
                    + "Existiert die Datei schon, wird sie nur ersetzt, wenn der Dokumenteingang auf eine neue Kopie "
                    + "wartet.")
    @APIResponse(responseCode = "200", description = "Vom Dokumenteingang angenommen")
    @APIResponse(responseCode = "400", description = "Ungueltige Uebergabe oder Datei fehlt, leer, zu gross, kein PDF")
    @APIResponse(responseCode = "409", description = "Fuer das Dokument laeuft schon ein Eingang, der keine neue Kopie erwartet, oder er ist abgeschlossen")
    public UebergabeAngenommenAntwort uebergebenMitDatei(
            @RestForm("datei") FileUpload datei,
            @RestForm("dokumentId") String dokumentId,
            @RestForm("pflegehaushaltId") String pflegehaushaltId,
            @RestForm("herkunft") String herkunft,
            @RestForm("dokumentart") String dokumentart,
            @RestForm("bezeichnung") String bezeichnung,
            @RestForm("bezugVorgangId") String bezugVorgangId,
            @RestForm("absenderVorgangId") String absenderVorgangId,
            @RestForm("dateiname") String dateiname) {
        if (datei == null || datei.uploadedFile() == null) {
            throw new FachlicherFehler(400, "datei-fehlt", "Datei fehlt",
                    "Das Formularfeld datei mit dem PDF fehlt.");
        }
        Herkunft herkunftWert = enumWert(Herkunft.class, "herkunft", herkunft);
        Dokumentart dokumentartWert = enumWert(Dokumentart.class, "dokumentart", dokumentart);
        String name = leerZuNull(dateiname) != null ? dateiname : datei.fileName();
        DokumentUebergabe uebergabe = new DokumentUebergabe(leerZuNull(dokumentId), pflegehaushaltId,
                herkunftWert, dokumentartWert, leerZuNull(bezeichnung), leerZuNull(bezugVorgangId),
                leerZuNull(absenderVorgangId), name);
        Set<ConstraintViolation<DokumentUebergabe>> verstoesse = validator.validate(uebergabe);
        if (!verstoesse.isEmpty()) {
            ConstraintViolation<DokumentUebergabe> v = verstoesse.iterator().next();
            throw new FachlicherFehler(400, "ungueltige-uebergabe", "Ungueltige Uebergabe",
                    v.getPropertyPath() + ": " + v.getMessage());
        }

        // Datei ablegen, bevor der Eingang startet (die Erkennung liest sie gleich danach).
        UebergabeDateiService.Ablage ablage = dateien.ablegen(datei.uploadedFile(), uebergabe.dokumentId());
        try {
            UebergabeAngenommenAntwort antwort = uebergeben(uebergabe);
            ablage.bestaetigen();
            return antwort;
        } catch (RuntimeException e) {
            ablage.zuruecknehmen();
            throw e;
        }
    }

    private static <E extends Enum<E>> E enumWert(Class<E> typ, String feld, String wert) {
        if (wert == null || wert.isBlank()) {
            return null; // fehlt: meldet die Bean Validation als Pflichtfeld
        }
        try {
            return Enum.valueOf(typ, wert.trim());
        } catch (IllegalArgumentException e) {
            throw new FachlicherFehler(400, "ungueltige-uebergabe", "Ungueltige Uebergabe",
                    feld + ": unbekannter Wert " + wert);
        }
    }

    private static String leerZuNull(String text) {
        return text == null || text.isBlank() ? null : text;
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
