/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: @Johannes-01
 * KI-Code (Claude, Anthropic): Javadoc, markiert mit KI-GENERIERT
 */
// EIGENER CODE START (@Johannes-01)
package de.thi.pflegebackoffice.shared.nachricht;

// KI-GENERIERT START (Claude, Anthropic)
/**
 * Welche Ereignisse sich die Teams gegenseitig schicken koennen.
 * Noch ein Vorschlag, mit den anderen Teams nicht abgestimmt.
 */
// KI-GENERIERT ENDE (Claude, Anthropic)
public enum Ereignistyp {
    DOKUMENT_EINGEGANGEN,
    VORGANG_EROEFFNET,
    UNTERLAGEN_FEHLEN,
    KUNDENENTSCHEIDUNG_ANGEFORDERT,
    FREIGABE_ERTEILT_ODER_VERWEIGERT,
    NACHRICHT_VERSANDT,
    ANTWORT_EINGEGANGEN,
    FRIST_ABGELAUFEN,
    BESTELLUNG_AUSGELOEST,
    LIEFERUNG_BESTAETIGT_ODER_BEANSTANDET,
    ABWESENHEIT_ANGEKUENDIGT,
    ERSATZVERSORGUNG_BESTAETIGT_ODER_ABGELEHNT,
    RECHNUNG_ODER_NACHWEIS_UEBERGEBEN,
    ERGEBNIS_BESTAETIGT,
    VORGANG_GESCHLOSSEN,
    // KI-GENERIERT START (Claude, Anthropic)
    /**
     * Team 2 oder 3 meldet den aktuellen Stand eines Vorgangs fuer die gemeinsame Uebersicht.
     * Haben wir selbst ergaenzt, noch nicht abgestimmt.
     */
    // KI-GENERIERT ENDE (Claude, Anthropic)
    VORGANGSSTAND_GEAENDERT,
    // KI-GENERIERT START (Claude, Anthropic)
    /**
     * Team 1 an alle: was aus einem Dokument geworden ist, wenn der Eingang ohne neuen Vorgang endet.
     * Haben wir selbst ergaenzt, noch nicht abgestimmt.
     */
    // KI-GENERIERT ENDE (Claude, Anthropic)
    DOKUMENTENZUORDNUNG_GEMELDET,
    // KI-GENERIERT START (Claude, Anthropic)
    /** Kundin/Kunde meldet, dass angeforderte Unterlagen nicht vorhanden sind. */
    // KI-GENERIERT ENDE (Claude, Anthropic)
    UNTERLAGEN_NICHT_VORHANDEN,
    // KI-GENERIERT START (Claude, Anthropic)
    /** Ruecknahme einer versandten Einreichung an die Gegenstelle. */
    // KI-GENERIERT ENDE (Claude, Anthropic)
    EINREICHUNG_ZURUECKGENOMMEN;
    // EIGENER CODE ENDE (@Johannes-01)

    // KI-GENERIERT START (Claude, Anthropic)
    /**
     * Ob das Ereignis ohne vorgangId kommen darf: bei Dokumenten, die noch keinem Vorgang zugeordnet
     * sind (dann reicht die dokumentId in den Nutzdaten), und bei der Kundenmeldung, dass Unterlagen
     * nicht vorhanden sind, weil die Kundin/der Kunde keinen eigenen Vorgang hat.
     */
    public boolean ohneVorgangMoeglich() {
        return this == DOKUMENT_EINGEGANGEN || this == DOKUMENTENZUORDNUNG_GEMELDET
                || this == UNTERLAGEN_NICHT_VORHANDEN;
    }
    // KI-GENERIERT ENDE (Claude, Anthropic)
    // EIGENER CODE START (@Johannes-01)
}
// EIGENER CODE ENDE (@Johannes-01)
