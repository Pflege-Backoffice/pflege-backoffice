/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Fachlichkeit aus den DPE-Modellen ergaenzt
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Vorgang eroeffnen/schliessen
 * Geaendert: @irinalozovskaya (KI-generiert, Claude) – Konstanten fuer den Datei-Upload im Kundenportal
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1;

/** Namen von Team 1 an einer Stelle: Prozesse, BPMN-Nachrichten, Queues. */
public final class Team1Konstanten {

    /** So tritt Team 1 als Absender (quelle) in Ereignissen auf. */
    public static final String QUELLE = "team1-verwaltung";
    /** Absender (quelle) im Ereignisprotokoll, wenn Team 2 bzw. Team 3 ein Dokument uebergibt. */
    public static final String QUELLE_TEAM2 = "team2-material";
    public static final String QUELLE_TEAM3 = "team3-abwesenheit";
    // Verantwortlich: @irinalozovskaya
    /** Absender (quelle), wenn ein Dokument im Kundenportal hochgeladen wird. */
    public static final String QUELLE_PORTAL = "kundenportal";
    /** Erlaubte Form der Pflegehaushalt-Kennung (z. B. PH-0001), fuer die Pruefung im Upload. */
    public static final String HAUSHALT_MUSTER = "[A-Za-z0-9-]{1,50}";
    /** Erlaubte Form einer Team-1-Vorgangsnummer (z. B. VG-T1-0001). */
    public static final String VORGANG_MUSTER = "VG-T1-\\d{4,}";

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
    /** Zwischenereignis T1_Einreichen: Team 3 meldet die Antwort der Gegenstelle (ANTWORT_EINGEGANGEN). */
    public static final String NACHRICHT_ANTWORT_EINGEGANGEN = "AntwortEingegangen";
    /** Zwischenereignis T1_Kundenentscheidung: Team 2 meldet die Entscheidung (FREIGABE_ERTEILT_ODER_VERWEIGERT). */
    public static final String NACHRICHT_FREIGABE_EINGEGANGEN = "FreigabeEingegangen";
    /** Zwischenereignis T1_InformationAnfordern: Kunde meldet, die Unterlagen gibt es nicht. */
    public static final String NACHRICHT_UNTERLAGEN_NICHT_VORHANDEN = "UnterlagenNichtVorhanden";

    /** JMS: Nachrichten an Team 1 (Kundenportal/Backend, Posteingang), Ereignis als JSON. Team 2/3 nutzen REST. */
    public static final String QUEUE_EINGANG = "activemq:queue:team1.eingang";
    /** Camel: REST-Eingang von Team 2/3 (Dokumentuebergaben, spaete Antworten), als Ereignis synchron an die Korrelation. */
    public static final String DIREKT_TEAM_EREIGNIS = "direct:team1.ereignis";
    /** JMS: Nachrichten, die keinem Prozess zugeordnet werden konnten oder ungueltig sind. */
    public static final String QUEUE_EINGANG_FEHLER = "activemq:queue:team1.eingang.fehler";
    /** JMS: Fehler beim Weiterleiten der Nachrichten aus den Sendeaufgaben. */
    public static final String QUEUE_AUSGANG_FEHLER = "activemq:queue:team1.ausgang.fehler";

    /**
     * Nachrichten, die die Sendeaufgaben der Modelle in die Queue {@code team1_<Nachricht>} legen. Camel
     * verteilt sie nach der Routing-Tabelle T1_Nachrichtenrouting auf {@code team1_<Nachricht>_<Empfaenger>}.
     * Team 2 und 3 bekommen nichts ueber JMS: Die Modelle rufen sie synchron per REST auf (partnerApi).
     */
    public static final String AUSGANG_DOKUMENTENZUORDNUNG = "DokumentenzuordnungGemeldet";
    public static final String AUSGANG_NEUE_RECHNUNG = NACHRICHT_NEUE_RECHNUNG;

    /** Routing-Tabelle fuer die Nachrichten aus den Sendeaufgaben (Team-1-intern, JMS). */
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
