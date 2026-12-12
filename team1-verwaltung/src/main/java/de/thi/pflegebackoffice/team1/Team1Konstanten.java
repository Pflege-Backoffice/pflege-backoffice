/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Fachlichkeit aus den DPE-Modellen ergaenzt
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Vorgang eroeffnen/schliessen
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1;

/** Namen von Team 1 an einer Stelle: Prozesse, BPMN-Nachrichten, Queues. */
public final class Team1Konstanten {

    /** So tritt Team 1 als Absender (quelle) in Ereignissen auf. */
    public static final String QUELLE = "team1-verwaltung";

    public static final String PROZESS_DOKUMENTEINGANG = "T1_Dokumenteingang";
    public static final String PROZESS_INFORMATION_ANFORDERN = "T1_InformationAnfordern";

    /** Startnachricht T1_Dokumenteingang: Upload oder Erfassung im Posteingang. */
    public static final String NACHRICHT_DOKUMENT_EINGEGANGEN = "DokumentEingegangen";
    /** Startnachricht T1_Dokumenteingang: Team 2/3 gibt eine Rechnung oder einen Nachweis ab. */
    public static final String NACHRICHT_DOKUMENT_UEBERGEBEN = "RechnungOderNachweisUebergeben";
    /** Startnachricht T1_RechnungErstattung, gesendet am Ende des Dokumenteingangs. */
    public static final String NACHRICHT_NEUE_RECHNUNG = "NeueRechnungZugeordnet";
    /** Zwischenereignis T1_InformationAnfordern: angeforderte Unterlagen sind da. */
    public static final String NACHRICHT_UNTERLAGEN_EINGEGANGEN = "UnterlagenEingegangen";
    /** Zwischenereignis T1_InformationAnfordern: Kunde meldet, die Unterlagen gibt es nicht. */
    public static final String NACHRICHT_UNTERLAGEN_NICHT_VORHANDEN = "UnterlagenNichtVorhanden";
    // Antworten von Team 2/3 an den Erstattungsvorgang (Korrelation ueber vorgangId)
    public static final String NACHRICHT_FREIGABE_EINGEGANGEN = "FreigabeEingegangen";
    public static final String NACHRICHT_VERSANDSTATUS_EINGEGANGEN = "VersandstatusEingegangen";
    public static final String NACHRICHT_ANTWORT_EINGEGANGEN = "AntwortEingegangen";
    public static final String NACHRICHT_KEINE_ANTWORT = "KeineAntwortGemeldet";

    /** JMS: Nachrichten an Team 1 (Kundenportal/Backend, Team 2, Team 3), Ereignis als JSON. */
    public static final String QUEUE_EINGANG = "activemq:queue:team1.eingang";
    /** JMS: Nachrichten, die keinem Prozess zugeordnet werden konnten oder ungueltig sind. */
    public static final String QUEUE_EINGANG_FEHLER = "activemq:queue:team1.eingang.fehler";
    /** JMS: Fehler beim Weiterleiten der Nachrichten aus den Sendeaufgaben. */
    public static final String QUEUE_AUSGANG_FEHLER = "activemq:queue:team1.ausgang.fehler";

    /**
     * Nachrichten, die die Sendeaufgaben der Modelle in die Queue {@code team1_<Nachricht>} legen. Camel
     * verteilt sie nach der Routing-Tabelle T1_Nachrichtenrouting auf {@code team1_<Nachricht>_<Empfaenger>}.
     */
    public static final String AUSGANG_DOKUMENTENZUORDNUNG = "DokumentenzuordnungGemeldet";
    public static final String AUSGANG_KUNDE_INFORMIEREN = "KundeInformieren";
    public static final String AUSGANG_NEUE_RECHNUNG = NACHRICHT_NEUE_RECHNUNG;
    public static final String AUSGANG_VORGANG_EROEFFNET = "VorgangEroeffnetGemeldet";
    public static final String AUSGANG_VORGANG_GESCHLOSSEN = "VorgangGeschlossen";
    public static final String AUSGANG_KUNDENENTSCHEIDUNG = "KundenentscheidungAnfordern";
    public static final String AUSGANG_KOMMUNIKATIONSAUFTRAG = "Kommunikationsauftrag";

    /** Routing-Tabelle fuer die Nachrichten aus den Sendeaufgaben. */
    public static final String DMN_NACHRICHTENROUTING = "T1_Nachrichtenrouting";

    // KI-GENERIERT START (Claude Code, Anthropic) – @Jackson085: Erkennung ueber Queue und Camel (E-T1-020)
    /** Zwischenereignis T1_DokumentdatenErkennen. */
    public static final String NACHRICHT_ERKENNUNG_ABGESCHLOSSEN = "ErkennungAbgeschlossen";
    /** JMS: Auftraege an den KI-Dienst. */
    public static final String QUEUE_ERKENNUNGSAUFTRAG = "activemq:queue:team1.erkennungsauftrag";
    /** JMS: Ergebnisse des KI-Dienstes. */
    public static final String QUEUE_ERKENNUNGSERGEBNIS = "activemq:queue:team1.erkennungsergebnis";
    // KI-GENERIERT ENDE (Claude Code, Anthropic)

    public static final String KLAERUNGSSTELLE = "Klaerungsstelle Pflege-Backoffice";

    private Team1Konstanten() {
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
