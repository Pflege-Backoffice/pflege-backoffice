/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @irinalozovskaya
 * Hauptautor: KI-generiert (Claude, Anthropic)
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.eingang.model;

import de.thi.pflegebackoffice.team1.akte.model.AkteEntitaet;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.Optional;

/**
 * Merkt sich den SHA-256-Hash jeder hochgeladenen Datei je Pflegehaushalt, damit dieselbe Datei
 * nicht zweimal angenommen wird. Die Datenbank sichert das ueber den Unique-Schluessel auch bei
 * gleichzeitigen Uploads.
 */
@Entity
@Table(name = "t1_hochgeladene_datei",
        uniqueConstraints = @UniqueConstraint(name = "uk_t1_datei_haushalt_hash",
                columnNames = {"pflegehaushaltId", "dateiHash"}))
public class HochgeladeneDatei extends AkteEntitaet {

    @Column(nullable = false, length = 50)
    public String pflegehaushaltId;

    /** SHA-256 des Dateiinhalts, 64 Hex-Zeichen. */
    @Column(nullable = false, length = 64)
    public String dateiHash;

    /** Nummer, unter der die Datei angenommen wurde (DK-...). */
    @Column(nullable = false, length = 64)
    public String dokumentId;

    public static Optional<HochgeladeneDatei> finde(String pflegehaushaltId, String dateiHash) {
        return find("pflegehaushaltId = ?1 and dateiHash = ?2", pflegehaushaltId, dateiHash).firstResultOptional();
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
