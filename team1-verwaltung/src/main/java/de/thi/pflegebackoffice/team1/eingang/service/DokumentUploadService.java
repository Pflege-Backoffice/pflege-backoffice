/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @irinalozovskaya
 * Hauptautor: KI-generiert (Claude, Anthropic)
 * Geaendert: @irinalozovskaya (KI-generiert, Claude) – pruefeDatei fuer die Dokumentuebergabe sichtbar
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.eingang.service;

import de.thi.pflegebackoffice.shared.fachmodell.Kennungen;
import de.thi.pflegebackoffice.shared.fehler.FachlicherFehler;
import de.thi.pflegebackoffice.shared.nachricht.Ereignis;
import de.thi.pflegebackoffice.shared.nachricht.Ereignistyp;
import de.thi.pflegebackoffice.team1.Team1Konstanten;
import de.thi.pflegebackoffice.team1.akte.model.Dokument;
import de.thi.pflegebackoffice.team1.eingang.model.HochgeladeneDatei;
import de.thi.pflegebackoffice.team1.akte.service.KennungsService;
import de.thi.pflegebackoffice.team1.camel.EreignisVersand;
import de.thi.pflegebackoffice.team1.eingang.dto.DokumentEingangDaten;
import de.thi.pflegebackoffice.team1.eingang.dto.EreignisAngenommenAntwort;
import io.quarkus.narayana.jta.QuarkusTransaction;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.HexFormat;

/**
 * Nimmt ein hochgeladenes PDF an: prueft es, vergibt die Dokumentnummer, legt die Datei als
 * {@code <dokumentId>.pdf} in der Ablage ab (dieselbe Ordner-Einstellung, aus der die KI-Erkennung liest)
 * und schickt danach das Ereignis DOKUMENT_EINGEGANGEN in die Queue team1.eingang.
 */
@ApplicationScoped
public class DokumentUploadService {

    private static final Logger LOG = Logger.getLogger(DokumentUploadService.class);

    private static final byte[] PDF_KOPF = "%PDF-".getBytes(StandardCharsets.US_ASCII);
    private static final int MAX_VERSUCHE = 50;

    // Ordner fuer hochgeladene Dokumente (getrennt von den Beispieldokumenten der Erkennung)
    @ConfigProperty(name = "pflege.team1.upload.dokumente", defaultValue = "../data/dokumente")
    Path ablage;

    @ConfigProperty(name = "pflege.team1.upload.max-bytes", defaultValue = "10485760")
    long maxBytes;

    @Inject
    KennungsService kennungen;

    @Inject
    EreignisVersand versand;

    /**
     * @param hochgeladen  die vom Server zwischengespeicherte Upload-Datei
     * @param dateiname    Name der Datei beim Kunden (nur Information, nie als Pfad benutzt)
     * @param haushaltId   Pflegehaushalt; vom Controller schon geprueft (Pflicht, Muster)
     * @param bezugVorgangId Vorgang, zu dem das Dokument gehoert (z. B. nachgereichter Nachweis); darf null sein
     */
    public EreignisAngenommenAntwort annehmen(Path hochgeladen, String dateiname, String haushaltId,
                                                String bezugVorgangId) {
        pruefeDatei(hochgeladen);

        // Dieselbe Datei im selben Haushalt nicht noch einmal annehmen.
        String hash = hashVon(hochgeladen);
        if (QuarkusTransaction.requiringNew().call(() -> HochgeladeneDatei.finde(haushaltId, hash).isPresent())) {
            throw bereitsHochgeladen();
        }

        String dokumentId = dateiAblegen(hochgeladen);
        hashMerken(haushaltId, hash, dokumentId);
        Ereignis<DokumentEingangDaten> ereignis = Ereignis.neu(Ereignistyp.DOKUMENT_EINGEGANGEN,
                Team1Konstanten.QUELLE_PORTAL, haushaltId, null, null,
                new DokumentEingangDaten(dokumentId, "UPLOAD", sauberer(dateiname), bezugVorgangId));
        try {
            versand.senden(Team1Konstanten.QUEUE_EINGANG, ereignis);
        } catch (RuntimeException e) {
            // Kein Ereignis, kein Dokument: die abgelegte Datei und den Hash wieder entfernen.
            QuarkusTransaction.requiringNew().run(() -> HochgeladeneDatei.delete("dokumentId", dokumentId));
            try {
                Files.deleteIfExists(ablage.resolve(dokumentId + ".pdf"));
            } catch (IOException ioe) {
                LOG.warnf(ioe, "Datei fuer %s konnte nicht entfernt werden", dokumentId);
            }
            throw e;
        }
        LOG.infof("Upload angenommen: %s (%s) fuer %s", dokumentId, sauberer(dateiname), haushaltId);
        return new EreignisAngenommenAntwort(ereignis.ereignisId(), dokumentId);
    }

    /** Speichert den Hash; bei einem gleichzeitigen Upload derselben Datei verliert der zweite (409). */
    private void hashMerken(String haushaltId, String hash, String dokumentId) {
        try {
            QuarkusTransaction.requiringNew().run(() -> {
                HochgeladeneDatei h = new HochgeladeneDatei();
                h.pflegehaushaltId = haushaltId;
                h.dateiHash = hash;
                h.dokumentId = dokumentId;
                h.persist();
            });
        } catch (RuntimeException e) {
            try {
                Files.deleteIfExists(ablage.resolve(dokumentId + ".pdf"));
            } catch (IOException ioe) {
                LOG.warnf(ioe, "Datei fuer %s konnte nicht entfernt werden", dokumentId);
            }
            if (QuarkusTransaction.requiringNew().call(() -> HochgeladeneDatei.finde(haushaltId, hash).isPresent())) {
                throw bereitsHochgeladen();
            }
            throw e;
        }
    }

    private static FachlicherFehler bereitsHochgeladen() {
        return new FachlicherFehler(409, "dokument-bereits-hochgeladen", "Dokument bereits hochgeladen",
                "Dieses Dokument haben Sie bereits hochgeladen.");
    }

    private static String hashVon(Path datei) {
        try (InputStream in = Files.newInputStream(datei)) {
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            byte[] puffer = new byte[8192];
            int n;
            while ((n = in.read(puffer)) > 0) {
                sha.update(puffer, 0, n);
            }
            return HexFormat.of().formatHex(sha.digest());
        } catch (IOException | NoSuchAlgorithmException e) {
            throw new IllegalStateException("Hash der Upload-Datei nicht berechenbar: " + datei, e);
        }
    }

    // Verantwortlich: @irinalozovskaya (package-private, damit UebergabeDateiService die Pruefung nutzt)
    void pruefeDatei(Path datei) {
        try {
            long groesse = Files.size(datei);
            if (groesse == 0) {
                throw new FachlicherFehler(400, "datei-leer", "Datei ist leer", "Die Datei enthaelt keine Daten.");
            }
            if (groesse > maxBytes) {
                throw new FachlicherFehler(400, "datei-zu-gross", "Datei zu gross",
                        "Erlaubt sind hoechstens " + (maxBytes / (1024 * 1024)) + " MB.");
            }
            byte[] kopf = new byte[PDF_KOPF.length];
            try (InputStream in = Files.newInputStream(datei)) {
                int gelesen = in.readNBytes(kopf, 0, kopf.length);
                if (gelesen < PDF_KOPF.length || !Arrays.equals(kopf, PDF_KOPF)) {
                    throw new FachlicherFehler(400, "kein-pdf", "Keine PDF-Datei",
                            "Die Datei ist kein PDF.");
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Upload-Datei nicht lesbar: " + datei, e);
        }
    }

    /** Vergibt die naechste freie Dokumentnummer und legt die Datei darunter ab; ueberschreibt nie etwas. */
    private String dateiAblegen(Path hochgeladen) {
        try {
            Files.createDirectories(ablage);
            for (int versuch = 0; versuch < MAX_VERSUCHE; versuch++) {
                String dokumentId = QuarkusTransaction.requiringNew().call(() -> {
                    String id = kennungen.naechste(Kennungen.DOKUMENT);
                    return Dokument.findeMitKennung(id).isPresent() ? null : id;
                });
                if (dokumentId == null) {
                    continue; // Nummer ist in der Akte schon vergeben
                }
                Path ziel = ablage.resolve(dokumentId + ".pdf");
                Path zwischen = ablage.resolve(dokumentId + ".upload");
                if (Files.exists(ziel)) {
                    continue; // z. B. ein Beispieldokument DK-0001 ... DK-0005
                }
                try {
                    Files.copy(hochgeladen, zwischen);
                    Files.move(zwischen, ziel);
                    return dokumentId;
                } catch (FileAlreadyExistsException schonDa) {
                    Files.deleteIfExists(zwischen);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Datei konnte nicht abgelegt werden in " + ablage.toAbsolutePath(), e);
        }
        throw new IllegalStateException("Keine freie Dokumentnummer gefunden");
    }

    /** Nur der Dateiname ohne Pfadteile, hoechstens 255 Zeichen (Feld dateiname des Ereignisses). */
    private static String sauberer(String dateiname) {
        if (dateiname == null || dateiname.isBlank()) {
            return null;
        }
        String name = dateiname.substring(Math.max(dateiname.lastIndexOf('/'), dateiname.lastIndexOf('\\')) + 1);
        return name.length() > 255 ? name.substring(0, 255) : name;
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
