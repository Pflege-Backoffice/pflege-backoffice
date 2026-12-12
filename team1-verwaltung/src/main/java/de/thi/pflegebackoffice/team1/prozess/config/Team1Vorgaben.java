/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt, Fristen der Vorgangsmodelle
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

    /** T1_RechnungErstattung: Auffangnetz, danach geht der Vorgang an die Klaerungsstelle. */
    @ConfigProperty(name = "pflege.team1.vorgaben.vorgang-frist", defaultValue = "P90D")
    String vorgangFrist;

    /** T1_NachweisePruefen, T1_RueckmeldungAuswerten: Frist fuer angeforderte Unterlagen. */
    @ConfigProperty(name = "pflege.team1.vorgaben.nachweis-frist", defaultValue = "P3D")
    String nachweisFrist;

    /** T1_Kundenentscheidung: Frist fuer die Freigabe durch den Kunden. */
    @ConfigProperty(name = "pflege.team1.vorgaben.freigabe-frist", defaultValue = "P7D")
    String freigabeFrist;

    /** T1_AufAntwortWarten: Frist fuer die Antwort der Gegenstelle. */
    @ConfigProperty(name = "pflege.team1.vorgaben.antwort-frist", defaultValue = "P7D")
    String antwortFrist;

    /** T1_ErgebnisAbgleichen: Frist fuer "Ergebnis festhalten". */
    @ConfigProperty(name = "pflege.team1.vorgaben.ergebnis-frist", defaultValue = "P7D")
    String ergebnisFrist;

    /** T1_AufAntwortWarten: so oft wird bei der Gegenstelle nachgefasst. */
    @ConfigProperty(name = "pflege.team1.vorgaben.max-nachfassen", defaultValue = "2")
    int maxNachfassen;

    /** T1_RueckmeldungAuswerten: Rueckfrage-Runden je Vorgang. */
    @ConfigProperty(name = "pflege.team1.vorgaben.max-rueckfragen", defaultValue = "2")
    int maxRueckfragen;

    /** T1_EinreichungFreigeben: Aenderungswuensche je Vorgang. */
    @ConfigProperty(name = "pflege.team1.vorgaben.max-aenderungen", defaultValue = "3")
    int maxAenderungen;

    /** T1_NachweisePruefen: so oft wird ein Nachweis angefordert. */
    @ConfigProperty(name = "pflege.team1.vorgaben.max-nachweis-anforderungen", defaultValue = "2")
    int maxNachweisAnforderungen;

    /** T1_RueckmeldungAuswerten: Klaerungsrunden der Pruefstelle je Vorgang. */
    @ConfigProperty(name = "pflege.team1.vorgaben.max-klaerungs-runden", defaultValue = "2")
    int maxKlaerungsRunden;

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

    public String getVorgangFrist() {
        return vorgangFrist;
    }

    public String getNachweisFrist() {
        return nachweisFrist;
    }

    public String getFreigabeFrist() {
        return freigabeFrist;
    }

    public String getAntwortFrist() {
        return antwortFrist;
    }

    public String getErgebnisFrist() {
        return ergebnisFrist;
    }

    public int getMaxNachfassen() {
        return maxNachfassen;
    }

    public int getMaxRueckfragen() {
        return maxRueckfragen;
    }

    public int getMaxAenderungen() {
        return maxAenderungen;
    }

    public int getMaxNachweisAnforderungen() {
        return maxNachweisAnforderungen;
    }

    public int getMaxKlaerungsRunden() {
        return maxKlaerungsRunden;
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
