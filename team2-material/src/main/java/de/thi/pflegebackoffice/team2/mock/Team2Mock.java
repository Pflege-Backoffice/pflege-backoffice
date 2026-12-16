/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team2.mock;

import de.thi.pflegebackoffice.shared.nachricht.Ereignis;
import de.thi.pflegebackoffice.shared.nachricht.Ereignistyp;
import de.thi.pflegebackoffice.shared.nachricht.NachrichtenFormate;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.jboss.logging.Logger;

/**
 * MOCK der Schnittstelle von Team 2 fuer Team 1, bis Team 2 sie selbst liefert (E-010, OP-014). Team 1 ruft
 * sie synchron aus den BPMN-Modellen per http-connector auf ({@code pflege.team2.api-basis-url}). Die
 * Kundenentscheidung bestaetigt der Mock nur und schickt sie spaeter als FREIGABE_ERTEILT_ODER_VERWEIGERT mit
 * einem REST-Rueckruf an Team 1 (POST .../api/v1/team1/antworten, mit der korrelationsId der Anforderung). Jeder Aufruf wird gemerkt ({@link #aufrufe()}).
 */
@ApplicationScoped
@Path("/api/v1/team2")
@Tag(name = "Team 2 - MOCK fuer Team 1")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class Team2Mock {

    private static final Logger LOG = Logger.getLogger(Team2Mock.class);

    /** REST-Rueckruf von Team 1 fuer spaete Antworten (dort AntwortController, E-011). */
    static final String PFAD_ANTWORTEN = "/antworten";
    /** Eigener Vorgang des Mocks (vorgangId = Vorgang des Senders, OP-012). */
    static final String MOCK_VORGANG = "VG-T2-9001";
    static final String QUELLE = "team2-material";

    /** Ein Aufruf von Team 1: Pfad ohne Basisadresse und JSON-Rumpf. */
    public record Aufruf(String pfad, Map<String, Object> rumpf) {
    }

    private final List<Aufruf> aufrufe = new CopyOnWriteArrayList<>();

    /** Basisadresse von Team 1 ({@code .../api/v1/team1}); dorthin geht der Rueckruf. */
    @ConfigProperty(name = "pflege.team1.api-basis-url")
    String team1;

    private final HttpClient http = HttpClient.newHttpClient();

    /** Entscheidung, die der Mock jeder Kundenentscheidung gibt (FREIGEGEBEN, AENDERUNG, ABGELEHNT, ...). */
    @ConfigProperty(name = "pflege.team2.mock.freigabe", defaultValue = "FREIGEGEBEN")
    String freigabe;

    /** Nach so vielen Sekunden kommt die Entscheidung; negativ = der Kunde entscheidet nie (Timer bei Team 1). */
    @ConfigProperty(name = "pflege.team2.mock.freigabe-verzoegerung-s", defaultValue = "5")
    int verzoegerung;

    @POST
    @Path("/benachrichtigungen")
    @Operation(summary = "MOCK: Kundin oder Kunden benachrichtigen",
            description = "Anlass, Bezug und Texte von Team 1; Team 2 formuliert und verschickt die Nachricht.")
    public Map<String, Object> benachrichtigen(Map<String, Object> rumpf) {
        merken("/benachrichtigungen", rumpf);
        return Map.of("benachrichtigt", true);
    }

    @POST
    @Path("/kundenentscheidungen")
    @Operation(summary = "MOCK: Kundenentscheidung zur Einreichung anfordern",
            description = "Bestaetigt die Anforderung sofort; die Entscheidung (pflege.team2.mock.freigabe) kommt nach "
                    + "pflege.team2.mock.freigabe-verzoegerung-s Sekunden als FREIGABE_ERTEILT_ODER_VERWEIGERT per REST-Rueckruf an Team 1.")
    public Map<String, Object> kundenentscheidungAnfordern(Map<String, Object> rumpf) {
        Map<String, Object> inhalt = merken("/kundenentscheidungen", rumpf);
        entscheidungSpaeterSenden(inhalt);
        return Map.of("angenommen", true);
    }

    @POST
    @Path("/meldungen")
    @Operation(summary = "MOCK: Meldung von Team 1 annehmen",
            description = "DOKUMENTENZUORDNUNG_GEMELDET, VORGANG_GESCHLOSSEN (Feld ereignistyp).")
    public Map<String, Object> meldungAnnehmen(Map<String, Object> rumpf) {
        merken("/meldungen", rumpf);
        return Map.of("angenommen", true);
    }

    @GET
    @Path("/mock/aufrufe")
    @Operation(summary = "MOCK: bisherige Aufrufe von Team 1 ansehen",
            description = "Nur zum Testen und Vorfuehren: alle Aufrufe seit dem Start, aelteste zuerst.")
    public List<Aufruf> aufrufeAnsehen() {
        return aufrufe();
    }

    /** Alle bisherigen Aufrufe, aelteste zuerst. */
    public List<Aufruf> aufrufe() {
        return List.copyOf(aufrufe);
    }

    private void entscheidungSpaeterSenden(Map<String, Object> anforderung) {
        if (verzoegerung < 0) {
            LOG.infof("MOCK Team 2: Kunde entscheidet nie ueber %s", anforderung.get("korrelationsId"));
            return;
        }
        Ereignis<Map<String, Object>> entscheidung = Ereignis.neu(Ereignistyp.FREIGABE_ERTEILT_ODER_VERWEIGERT, QUELLE,
                text(anforderung.get("pflegehaushaltId")), MOCK_VORGANG,
                text(anforderung.get("korrelationsId")),
                Map.of("freigabe", freigabe, "kommentar", "MOCK Team 2", "bezugVorgangId", text(anforderung.get("vorgangId"))));
        CompletableFuture.delayedExecutor(verzoegerung, TimeUnit.SECONDS).execute(() -> {
            try {
                zurueckrufen(entscheidung);
                LOG.infof("MOCK Team 2: FREIGABE_ERTEILT_ODER_VERWEIGERT %s (%s) an Team 1 (REST-Rueckruf)",
                        entscheidung.korrelationsId(), freigabe);
            } catch (IOException | InterruptedException | RuntimeException e) {
                LOG.errorf(e, "MOCK Team 2: Entscheidung %s nicht gesendet", entscheidung.korrelationsId());
            }
        });
    }

    /** Spaete Antwort per REST an Team 1 ({@code POST <team1>/antworten}); Team 1 korreliert ueber die korrelationsId. */
    private void zurueckrufen(Ereignis<Map<String, Object>> antwort) throws IOException, InterruptedException {
        HttpRequest anfrage = HttpRequest.newBuilder(URI.create(team1 + PFAD_ANTWORTEN))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(NachrichtenFormate.JSON_MAPPER.writeValueAsString(antwort)))
                .build();
        HttpResponse<String> ergebnis = http.send(anfrage, HttpResponse.BodyHandlers.ofString());
        if (ergebnis.statusCode() / 100 != 2) {
            throw new IllegalStateException("Team 1 antwortet " + ergebnis.statusCode() + ": " + ergebnis.body());
        }
    }

    private Map<String, Object> merken(String pfad, Map<String, Object> rumpf) {
        Map<String, Object> inhalt = rumpf == null ? Map.of() : rumpf;
        LOG.infof("MOCK Team 2 %s: %s", pfad, inhalt);
        aufrufe.add(new Aufruf(pfad, inhalt));
        return inhalt;
    }

    private static String text(Object wert) {
        return wert == null ? "" : wert.toString();
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
