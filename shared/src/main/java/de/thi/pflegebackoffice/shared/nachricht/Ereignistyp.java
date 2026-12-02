/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude, Anthropic)
 * Eigener Code (@Johannes-01): Enum-Werte, markiert mit EIGENER CODE
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.shared.nachricht;

/**
 * Welche Ereignisse sich die Teams gegenseitig schicken koennen.
 * Noch ein Vorschlag, mit den anderen Teams nicht abgestimmt.
 */
public enum Ereignistyp {
    // EIGENER CODE START (@Johannes-01)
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
    // EIGENER CODE ENDE (@Johannes-01)
    /**
     * Team 2 oder 3 meldet den aktuellen Stand eines Vorgangs fuer die gemeinsame Uebersicht.
     * Haben wir selbst ergaenzt, noch nicht abgestimmt (siehe docs/offene-punkte.md, OP-008).
     */
    // EIGENER CODE START (@Johannes-01)
    VORGANGSSTAND_GEAENDERT
    // EIGENER CODE ENDE (@Johannes-01)
}
// KI-GENERIERT ENDE (Claude, Anthropic)
