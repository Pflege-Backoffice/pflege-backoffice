/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @irinalozovskaya
 * Hauptautor: KI-generiert (Claude, Anthropic)
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.backoffice.service;

import de.thi.pflegebackoffice.shared.fachmodell.Kennungen;
import de.thi.pflegebackoffice.shared.fehler.FachlicherFehler;
import jakarta.enterprise.context.ApplicationScoped;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/** Liefert die PDF-Datei eines Dokuments (<dokumentId>.pdf aus dem Ablageordner) zur Ansicht im Backoffice. */
@ApplicationScoped
public class DokumentDateiService {

    /** Hochgeladene Dokumente (zuerst gesucht) und Beispieldokumente. */
    @ConfigProperty(name = "pflege.team1.upload.dokumente", defaultValue = "../data/dokumente")
    Path hochgeladen;

    @ConfigProperty(name = "pflege.team1.erkennung.dokumente", defaultValue = "../beispieldaten/dokumente")
    Path beispiele;

    public Path datei(String dokumentId) {
        // Kennung ist per Muster geprueft; zusaetzlich nie ausserhalb der Ablageordner lesen.
        if (dokumentId == null || !Kennungen.DOKUMENT_MUSTER.matcher(dokumentId).matches()) {
            throw FachlicherFehler.nichtGefunden("Dokument " + dokumentId + " nicht gefunden.");
        }
        for (Path ablage : List.of(hochgeladen, beispiele)) {
            Path ordner = ablage.toAbsolutePath().normalize();
            Path pdf = ordner.resolve(dokumentId + ".pdf").normalize();
            if (pdf.startsWith(ordner) && Files.isRegularFile(pdf)) {
                return pdf;
            }
        }
        throw FachlicherFehler.nichtGefunden("Zu " + dokumentId + " gibt es keine PDF-Datei.");
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
