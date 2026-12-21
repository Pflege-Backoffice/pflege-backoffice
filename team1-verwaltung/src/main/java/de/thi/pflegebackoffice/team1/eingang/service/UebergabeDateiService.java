/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @irinalozovskaya
 * Hauptautor: KI-generiert (Claude, Anthropic)
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.eingang.service;

import de.thi.pflegebackoffice.shared.fachmodell.Kennungen;
import de.thi.pflegebackoffice.shared.fehler.FachlicherFehler;
import de.thi.pflegebackoffice.team1.Team1Konstanten;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import org.cibseven.bpm.engine.RuntimeService;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

/**
 * Legt die PDF-Datei einer Uebergabe von Team 2/3 unter der mitgeschickten Dokumentnummer ab
 * ({@code <dokumentId>.pdf}, dieselbe Ordner-Einstellung wie beim Upload des Kundenportals).
 * Eine vorhandene Datei wird nur ersetzt, wenn fuer die dokumentId ein Dokumenteingang laeuft
 * (neue Kopie); sonst bleibt sie unveraendert und der Aufruf scheitert mit 409.
 */
@ApplicationScoped
public class UebergabeDateiService {

    private static final Logger LOG = Logger.getLogger(UebergabeDateiService.class);

    @ConfigProperty(name = "pflege.team1.upload.dokumente", defaultValue = "../data/dokumente")
    Path ablage;

    @Inject
    DokumentUploadService upload;

    @Inject
    RuntimeService runtimeService;

    /** Abgelegte Datei; bis {@link #bestaetigen()} oder {@link #zuruecknehmen()} bleibt die alte Datei erhalten. */
    public static final class Ablage {
        private final Path ziel;
        private final Path alt; // null, wenn keine Datei ersetzt wurde

        Ablage(Path ziel, Path alt) {
            this.ziel = ziel;
            this.alt = alt;
        }

        /** Der Aufruf war erfolgreich: die alte Datei wird nicht mehr gebraucht. */
        public void bestaetigen() {
            try {
                if (alt != null) {
                    Files.deleteIfExists(alt);
                }
            } catch (IOException e) {
                LOG.warnf(e, "Alte Datei %s konnte nicht entfernt werden", alt);
            }
        }

        /** Der Aufruf ist fehlgeschlagen: die neue Datei wird entfernt, die alte kommt zurueck. */
        public void zuruecknehmen() {
            try {
                if (alt != null) {
                    Files.move(alt, ziel, StandardCopyOption.REPLACE_EXISTING);
                } else {
                    Files.deleteIfExists(ziel);
                }
            } catch (IOException e) {
                LOG.warnf(e, "Datei %s konnte nicht zurueckgenommen werden", ziel);
            }
        }
    }

    /**
     * @param datei      die vom Server zwischengespeicherte Upload-Datei
     * @param dokumentId Dokumentnummer des Absenders (vom Controller schon auf Pflicht geprueft)
     * @throws FachlicherFehler 400 bei ungueltiger Datei oder Nummer, 409 wenn die Datei schon da ist und
     *                          kein Dokumenteingang laeuft
     */
    public Ablage ablegen(Path datei, String dokumentId) {
        if (!Kennungen.DOKUMENT_MUSTER.matcher(dokumentId).matches()) {
            throw new FachlicherFehler(400, "ungueltige-uebergabe", "Ungueltige Uebergabe",
                    "dokumentId: erwartet DK-nnnn");
        }
        upload.pruefeDatei(datei);
        Path ziel = ablage.resolve(dokumentId + ".pdf");
        Path zwischen = ablage.resolve(dokumentId + ".upload");
        Path alt = ablage.resolve(dokumentId + ".alt");
        try {
            Files.createDirectories(ablage);
            Files.copy(datei, zwischen, StandardCopyOption.REPLACE_EXISTING);
            if (!Files.exists(ziel)) {
                Files.move(zwischen, ziel);
                return new Ablage(ziel, null);
            }
            boolean eingangLaeuft = runtimeService.createProcessInstanceQuery()
                    .processDefinitionKey(Team1Konstanten.PROZESS_DOKUMENTEINGANG)
                    .processInstanceBusinessKey(dokumentId)
                    .count() > 0;
            if (!eingangLaeuft) {
                Files.deleteIfExists(zwischen);
                throw FachlicherFehler.konflikt("Fuer Dokument " + dokumentId
                        + " gibt es schon eine Datei und keinen laufenden Eingang.");
            }
            Files.move(ziel, alt, StandardCopyOption.REPLACE_EXISTING);
            Files.move(zwischen, ziel);
            return new Ablage(ziel, alt);
        } catch (IOException e) {
            throw new IllegalStateException("Datei konnte nicht abgelegt werden in " + ablage.toAbsolutePath(), e);
        }
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
