/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Jackson085
 * Hauptautor: @Jackson085 mit Co-Autor Claude Code (Anthropic)
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 * Geaendert: @irinalozovskaya (KI-generiert, Claude) – eigener Ordner fuer hochgeladene Dokumente
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.erkennung.service;

import de.thi.pflegebackoffice.team1.erkennung.dto.Erkennungsauftrag;
import de.thi.pflegebackoffice.team1.erkennung.dto.Erkennungsergebnis;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import de.thi.pflegebackoffice.shared.nachricht.NachrichtenFormate;
import jakarta.enterprise.context.ApplicationScoped;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.jboss.logging.Logger;

import javax.imageio.ImageIO;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpConnectTimeoutException;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import static de.thi.pflegebackoffice.team1.Texte.leer;

/**
 * KI-Dienst der Erkennung: fragt ein lokales Bildsprachmodell (z. B. Qwen-VL) ueber die Ollama-API.
 * Schnelle Stoerungen werfen {@link Gestoert} (wird wiederholt), Timeouts {@link Abgebrochen} (nicht wiederholt);
 * beide zaehlen fuer den Circuit Breaker. Alles andere ist ein Ergebnis.
 */
@ApplicationScoped
public class KiErkennung {

    private static final Logger LOG = Logger.getLogger(KiErkennung.class);
    private static final Pattern DOKUMENT_ID = Pattern.compile("[A-Za-z0-9-]+");
    private static final Pattern DATUM = Pattern.compile("\\d{4}-\\d{2}-\\d{2}");
    private static final int MAX_SEITEN = 3;
    private static final int DPI = 150;
    private static final Set<String> DOKUMENTARTEN = Set.of("RECHNUNG", "NACHWEIS");
    private static final Set<String> LEISTUNGSARTEN =
            Set.of("ENTLASTUNGSLEISTUNG", "VERHINDERUNGSPFLEGE", "PFLEGEHILFSMITTEL", "SONSTIGE");

    private static final String PROMPT = """
            Du liest ein deutsches Dokument aus der Pflege (Rechnung oder Leistungsnachweis) fuer eine Pflegekasse.
            Antworte nur mit JSON nach dem vorgegebenen Schema. Erfinde nichts: Was du nicht sicher lesen kannst,
            laesst du leer und nennst es in "unsicherheit".
            - lesbar: false, wenn das Dokument unscharf, abgeschnitten oder ohne erkennbaren Text ist
            - dokumentart: "RECHNUNG" (mit Betrag) oder "NACHWEIS" (Leistungsnachweis ohne Betrag)
            - absender: Name des Ausstellers (Pflegedienst, Sanitaetshaus …)
            - datum: Rechnungs- bzw. Ausstellungsdatum als JJJJ-MM-TT
            - betragCent: Gesamtbetrag in Cent (124,50 EUR = 12450), 0 wenn kein Betrag
            - zeitraum: Leistungszeitraum, wie er auf dem Dokument steht
            - bezugsperson: pflegebeduerftige Person, fuer die die Leistung erbracht wurde
            - leistungsart: ENTLASTUNGSLEISTUNG (§ 45b), VERHINDERUNGSPFLEGE (§ 39), PFLEGEHILFSMITTEL (§ 40) oder SONSTIGE
            - nachweisBeigefuegt: true, wenn einer Rechnung ein Leistungsnachweis beiliegt
            """;

    private static final String SCHEMA = """
            {"type":"object","required":["lesbar","dokumentart","absender","datum","betragCent","zeitraum",
              "bezugsperson","leistungsart","nachweisBeigefuegt","unsicherheit"],
             "properties":{
              "lesbar":{"type":"boolean"},
              "dokumentart":{"type":"string","enum":["RECHNUNG","NACHWEIS"]},
              "absender":{"type":"string"},
              "datum":{"type":"string"},
              "betragCent":{"type":"integer"},
              "zeitraum":{"type":"string"},
              "bezugsperson":{"type":"string"},
              "leistungsart":{"type":"string",
                "enum":["ENTLASTUNGSLEISTUNG","VERHINDERUNGSPFLEGE","PFLEGEHILFSMITTEL","SONSTIGE"]},
              "nachweisBeigefuegt":{"type":"boolean"},
              "unsicherheit":{"type":"string"}}}
            """;

    @ConfigProperty(name = "pflege.team1.erkennung.aktiv", defaultValue = "true")
    boolean aktiv;

    @ConfigProperty(name = "pflege.team1.erkennung.modell")
    String modell;

    @ConfigProperty(name = "pflege.team1.erkennung.ollama-url", defaultValue = "http://localhost:11434")
    String ollamaUrl;

    // Verantwortlich: @irinalozovskaya – hochgeladene Dokumente werden zuerst gesucht
    @ConfigProperty(name = "pflege.team1.upload.dokumente", defaultValue = "../data/dokumente")
    Path hochgeladen;

    @ConfigProperty(name = "pflege.team1.erkennung.dokumente", defaultValue = "../beispieldaten/dokumente")
    Path dokumente;

    @ConfigProperty(name = "pflege.team1.erkennung.timeout-s", defaultValue = "180")
    long timeoutSekunden;

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    @Retry(maxRetries = 2, delay = 5000, retryOn = Gestoert.class, abortOn = Abgebrochen.class)
    public Erkennungsergebnis erkennen(Erkennungsauftrag auftrag) {
        String dokumentId = auftrag.dokumentId();
        // abgeschaltet: sofort antworten, statt den Prozess bis zum Timeout warten zu lassen
        if (!aktiv) {
            return Erkennungsergebnis.ohneDaten(dokumentId, "NICHT_VERFUEGBAR", "Automatische Erkennung ist abgeschaltet.");
        }
        Path datei = DOKUMENT_ID.matcher(dokumentId).matches() ? pdfSuchen(dokumentId) : null;
        if (datei == null || !Files.isRegularFile(datei)) {
            LOG.warnf("Erkennung: keine Datei fuer %s in %s", dokumentId,
                    hochgeladen.toAbsolutePath() + " / " + dokumente.toAbsolutePath());
            return Erkennungsergebnis.ohneDaten(dokumentId, "NICHT_VERFUEGBAR", "Dokumentdatei nicht gefunden.");
        }

        List<String> bilder;
        try {
            bilder = alsBilder(datei);
        } catch (IOException e) {
            LOG.warnf(e, "Erkennung: %s ist kein lesbares PDF", datei);
            return Erkennungsergebnis.ohneDaten(dokumentId, "NICHT_MASCHINENLESBAR", "Datei ist kein lesbares PDF.");
        }

        HttpResponse<String> antwort;
        try {
            antwort = http.send(anfrage(bilder), HttpResponse.BodyHandlers.ofString());
        } catch (HttpConnectTimeoutException e) {
            throw new Gestoert("Ollama nicht erreichbar: " + e, e);
        } catch (HttpTimeoutException e) {
            // bis zu timeout-s: Wiederholen liefe ueber den Timeout des Prozesses (PT15M)
            throw new Abgebrochen("Ollama zu langsam: " + e, e);
        } catch (IOException e) {
            throw new Gestoert("Ollama nicht erreichbar: " + e, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new Abgebrochen("Erkennung unterbrochen", e);
        }
        if (antwort.statusCode() >= 500) {
            throw new Gestoert("Ollama antwortet mit " + antwort.statusCode() + ": " + antwort.body(), null);
        }
        if (antwort.statusCode() != 200) {
            // z. B. 404: Modell nicht installiert -> Konfigurationsfehler, wird durch Wiederholen nicht besser
            LOG.errorf("Erkennung: Ollama antwortet mit %d: %s", antwort.statusCode(), antwort.body());
            return Erkennungsergebnis.ohneDaten(dokumentId, "NICHT_VERFUEGBAR",
                    "Automatische Erkennung falsch eingerichtet.");
        }
        return auswerten(dokumentId, antwort.body());
    }

    // Verantwortlich: @irinalozovskaya
    /** Zuerst im Ordner der hochgeladenen Dokumente, dann bei den Beispieldokumenten. */
    private Path pdfSuchen(String dokumentId) {
        Path hochgeladeneDatei = hochgeladen.resolve(dokumentId + ".pdf");
        return Files.isRegularFile(hochgeladeneDatei) ? hochgeladeneDatei : dokumente.resolve(dokumentId + ".pdf");
    }

    private static List<String> alsBilder(Path datei) throws IOException {
        List<String> bilder = new ArrayList<>();
        try (PDDocument pdf = Loader.loadPDF(datei.toFile())) {
            PDFRenderer renderer = new PDFRenderer(pdf);
            for (int seite = 0; seite < Math.min(pdf.getNumberOfPages(), MAX_SEITEN); seite++) {
                ByteArrayOutputStream png = new ByteArrayOutputStream();
                ImageIO.write(renderer.renderImageWithDPI(seite, DPI, ImageType.RGB), "png", png);
                bilder.add(Base64.getEncoder().encodeToString(png.toByteArray()));
            }
        }
        return bilder;
    }

    private HttpRequest anfrage(List<String> bilder) throws JsonProcessingException {
        Map<String, Object> rumpf = Map.of(
                "model", modell,
                "stream", false,
                "format", NachrichtenFormate.JSON_MAPPER.readTree(SCHEMA),
                "options", Map.of("temperature", 0),
                "messages", List.of(Map.of("role", "user", "content", PROMPT, "images", bilder)));
        return HttpRequest.newBuilder(URI.create(ollamaUrl + "/api/chat"))
                .timeout(Duration.ofSeconds(timeoutSekunden))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(NachrichtenFormate.JSON_MAPPER.writeValueAsString(rumpf)))
                .build();
    }

    private Erkennungsergebnis auswerten(String dokumentId, String antwort) {
        ModellAntwort a;
        try {
            JsonNode inhalt = NachrichtenFormate.JSON_MAPPER.readTree(antwort).path("message").path("content");
            a = NachrichtenFormate.JSON_MAPPER.readValue(inhalt.asText(), ModellAntwort.class);
        } catch (JsonProcessingException e) {
            LOG.warnf("Erkennung: Antwort des Modells fuer %s unbrauchbar: %s", dokumentId, antwort);
            return Erkennungsergebnis.ohneDaten(dokumentId, "NICHT_MASCHINENLESBAR", "Antwort des Modells unbrauchbar.");
        }
        String unsicher = leer(a.unsicherheit()) ? "" : " Unsicher: " + a.unsicherheit();
        if (!Boolean.TRUE.equals(a.lesbar())) {
            return Erkennungsergebnis.ohneDaten(dokumentId, "NICHT_MASCHINENLESBAR",
                    "Modell konnte das Dokument nicht lesen." + unsicher);
        }
        return new Erkennungsergebnis(dokumentId, "VORSCHLAG",
                a.absender(),
                a.datum() != null && DATUM.matcher(a.datum()).matches() ? a.datum() : null,
                a.betragCent() != null && a.betragCent() > 0 ? a.betragCent() : null,
                a.zeitraum(),
                DOKUMENTARTEN.contains(a.dokumentart()) ? a.dokumentart() : null,
                a.bezugsperson(),
                LEISTUNGSARTEN.contains(a.leistungsart()) ? a.leistungsart() : "SONSTIGE",
                a.nachweisBeigefuegt(),
                "Vorschlag von " + modell + ": alle Werte mit dem Dokument vergleichen." + unsicher);
    }

    /** Ollama nicht erreichbar oder 5xx: kurz wiederholen. */
    public static class Gestoert extends RuntimeException {
        Gestoert(String meldung, Throwable ursache) {
            super(meldung, ursache);
        }
    }

    /** Timeout oder Unterbrechung: nicht wiederholen. */
    public static class Abgebrochen extends RuntimeException {
        Abgebrochen(String meldung, Throwable ursache) {
            super(meldung, ursache);
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record ModellAntwort(Boolean lesbar, String dokumentart, String absender, String datum, Long betragCent,
                         String zeitraum, String bezugsperson, String leistungsart, Boolean nachweisBeigefuegt,
                         String unsicherheit) {
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
