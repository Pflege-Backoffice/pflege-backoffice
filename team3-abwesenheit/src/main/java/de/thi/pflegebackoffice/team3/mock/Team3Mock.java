/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team3.mock;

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
import java.util.LinkedHashMap;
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
 * MOCK der Schnittstelle von Team 3 fuer Team 1, bis Team 3 sie selbst liefert (E-010, OP-014).
 * Team 1 ruft sie synchron aus den BPMN-Modellen per http-connector auf ({@code pflege.team3.api-basis-url});
 * die Antwort bestaetigt nur den Auftrag. Die Antwort der Gegenstelle schickt der Mock spaeter als
 * Ereignis ANTWORT_EINGEGANGEN per REST-Rueckruf an Team 1 (POST .../api/v1/team1/antworten), mit der korrelationsId des Auftrags, so wie es
 * Team 3 tun wird, wenn die Pflegekasse geantwortet hat. Jeder Aufruf wird gemerkt ({@link #aufrufe()}).
 */
@ApplicationScoped
@Path("/api/v1/team3")
@Tag(name = "Team 3 - MOCK fuer Team 1")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class Team3Mock {

    private static final Logger LOG = Logger.getLogger(Team3Mock.class);

    /** REST-Rueckruf von Team 1 fuer spaete Antworten (dort AntwortController, E-011). */
    static final String PFAD_ANTWORTEN = "/antworten";
    /** Eigener Vorgang des Mocks (vorgangId = Vorgang des Senders, OP-012). */
    static final String MOCK_VORGANG = "VG-T3-9001";
    static final String QUELLE = "team3-abwesenheit";

    /** Ein Aufruf von Team 1: Pfad ohne Basisadresse und JSON-Rumpf. */
    public record Aufruf(String pfad, Map<String, Object> rumpf) {
    }

    private final List<Aufruf> aufrufe = new CopyOnWriteArrayList<>();

    /** Basisadresse von Team 1 ({@code .../api/v1/team1}); dorthin geht der Rueckruf. */
    @ConfigProperty(name = "pflege.team1.api-basis-url")
    String team1;

    private final HttpClient http = HttpClient.newHttpClient();

    /** Antwort der Gegenstelle auf jede Einreichung (BESTAETIGUNG, TEILRESULTAT, ABLEHNUNG, RUECKFRAGE, ...). */
    @ConfigProperty(name = "pflege.team3.mock.antwort-typ", defaultValue = "BESTAETIGUNG")
    String antwortTyp;

    @ConfigProperty(name = "pflege.team3.mock.antwort-text", defaultValue = "MOCK Team 3: Erstattung bewilligt")
    String antwortText;

    /** Nach so vielen Sekunden kommt die Antwort; negativ = die Gegenstelle antwortet nie (Timer bei Team 1). */
    @ConfigProperty(name = "pflege.team3.mock.antwort-verzoegerung-s", defaultValue = "5")
    int verzoegerung;

    @POST
    @Path("/kommunikationsauftraege")
    @Operation(summary = "MOCK: Kommunikationsauftrag an die Gegenstelle annehmen",
            description = "Bestaetigt den Auftrag sofort. Bei auftrag einreichung kommt die Antwort der Gegenstelle "
                    + "nach pflege.team3.mock.antwort-verzoegerung-s Sekunden als ANTWORT_EINGEGANGEN per REST-Rueckruf an Team 1.")
    public Map<String, Object> auftragAnnehmen(Map<String, Object> rumpf) {
        Map<String, Object> inhalt = merken("/kommunikationsauftraege", rumpf);
        if ("einreichung".equals(inhalt.get("auftrag"))) {
            antwortSpaeterSenden(inhalt);
        }
        return Map.of("angenommen", true, "versandStatus", "VERSANDT");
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

    private void antwortSpaeterSenden(Map<String, Object> auftrag) {
        if (verzoegerung < 0) {
            LOG.infof("MOCK Team 3: Gegenstelle antwortet nie auf %s", auftrag.get("korrelationsId"));
            return;
        }
        Map<String, Object> nutzdaten = new LinkedHashMap<>();
        nutzdaten.put("antwortTyp", antwortTyp);
        nutzdaten.put("text", antwortText);
        nutzdaten.put("nachfassAnzahl", 0);
        nutzdaten.put("bezugVorgangId", auftrag.get("vorgangId"));
        Ereignis<Map<String, Object>> antwort = Ereignis.neu(Ereignistyp.ANTWORT_EINGEGANGEN, QUELLE,
                text(auftrag.get("pflegehaushaltId")), MOCK_VORGANG,
                text(auftrag.get("korrelationsId")), nutzdaten);
        CompletableFuture.delayedExecutor(verzoegerung, TimeUnit.SECONDS).execute(() -> {
            try {
                zurueckrufen(antwort);
                LOG.infof("MOCK Team 3: ANTWORT_EINGEGANGEN %s (%s) an Team 1 (REST-Rueckruf)", antwort.korrelationsId(), antwortTyp);
            } catch (IOException | InterruptedException | RuntimeException e) {
                LOG.errorf(e, "MOCK Team 3: Antwort %s nicht gesendet", antwort.korrelationsId());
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
        LOG.infof("MOCK Team 3 %s: %s", pfad, inhalt);
        aufrufe.add(new Aufruf(pfad, inhalt));
        return inhalt;
    }

    private static String text(Object wert) {
        return wert == null ? "" : wert.toString();
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
