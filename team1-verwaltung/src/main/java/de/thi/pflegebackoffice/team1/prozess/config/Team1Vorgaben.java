/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.prozess.config;

import jakarta.inject.Named;
import jakarta.inject.Singleton;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * Fristen und Grenzen der Team-1-Modelle (Projektannahmen). Die Modelle lesen sie direkt, z. B.
 * {@code ${team1Vorgaben.eingangFrist}} in einem Timer, statt sie beim Start als Prozessvariablen zu setzen.
 * Konfiguriert unter {@code pflege.team1.vorgaben.*}; Dauern im ISO-8601-Format.
 */
@Singleton
@Named("team1Vorgaben")
public class Team1Vorgaben {

    /** T1_Dokumenteingang: Auffangnetz, danach geht der Eingang an die Klaerungsstelle. */
    @ConfigProperty(name = "pflege.team1.vorgaben.eingang-frist", defaultValue = "P30D")
    String eingangFrist;

    /** T1_Dokumenteingang: Frist fuer eine lesbare Kopie. */
    @ConfigProperty(name = "pflege.team1.vorgaben.bereitstellung-frist", defaultValue = "P3D")
    String bereitstellungFrist;

    /** T1_Dokumenteingang: so oft wird hoechstens eine neue Kopie angefordert. */
    @ConfigProperty(name = "pflege.team1.vorgaben.max-bereitstellungen", defaultValue = "2")
    int maxBereitstellungen;

    /** T1_Dokumenteingang: Erinnerungen je Anforderung einer neuen Kopie. */
    @ConfigProperty(name = "pflege.team1.vorgaben.max-info-erinnerungen", defaultValue = "1")
    int maxInfoErinnerungen;

    /** T1_DokumentZuordnen: Frist fuer "Zuordnung klaeren" und "Dublette pruefen". */
    @ConfigProperty(name = "pflege.team1.vorgaben.zuordnung-frist", defaultValue = "P3D")
    String zuordnungFrist;

    /** T1_DokumentdatenErkennen: Frist fuer "Dokumentdaten pruefen und erfassen". */
    @ConfigProperty(name = "pflege.team1.vorgaben.erfassung-frist", defaultValue = "P2D")
    String erfassungFrist;

    /** T1_DokumentdatenErkennen: so lange wartet das Modell auf das Erkennungsergebnis. */
    @ConfigProperty(name = "pflege.team1.vorgaben.erkennung-timeout", defaultValue = "PT5M")
    String erkennungTimeout;

    public String getEingangFrist() {
        return eingangFrist;
    }

    public String getBereitstellungFrist() {
        return bereitstellungFrist;
    }

    public int getMaxBereitstellungen() {
        return maxBereitstellungen;
    }

    public int getMaxInfoErinnerungen() {
        return maxInfoErinnerungen;
    }

    public String getZuordnungFrist() {
        return zuordnungFrist;
    }

    public String getErfassungFrist() {
        return erfassungFrist;
    }

    public String getErkennungTimeout() {
        return erkennungTimeout;
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
