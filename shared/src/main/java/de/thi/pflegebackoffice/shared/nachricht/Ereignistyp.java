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
     * Haben wir selbst ergaenzt, noch nicht abgestimmt (siehe docs/offene-punkte.md, OP-008).
     */
    // KI-GENERIERT ENDE (Claude, Anthropic)
    VORGANGSSTAND_GEAENDERT
}
// EIGENER CODE ENDE (@Johannes-01)
