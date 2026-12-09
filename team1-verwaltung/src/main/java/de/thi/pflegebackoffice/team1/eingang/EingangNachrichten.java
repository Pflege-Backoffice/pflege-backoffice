/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.eingang;

/**
 * Anfragen und Antworten der REST-Endpunkte, die die BPMN-Modelle des Dokumenteingangs aufrufen.
 * Leere Texte statt {@code null} in Antworten: Die Modelle vergleichen mit {@code ''}.
 */
public final class EingangNachrichten {

    private EingangNachrichten() {
    }

    /** Einfache Bestaetigung; das BPMN liest {@code erledigt}. */
    public record Erledigt(boolean erledigt) {
        public static final Erledigt JA = new Erledigt(true);
    }

    /** T1_Dokumenteingang, "Eingang erfassen". */
    public record ErfassenAnfrage(String dokumentId, String herkunft, String pflegehaushaltId,
                                  String bezugVorgangId, String dateiname, String prozessinstanzId) {
    }

    public record ErfassenAntwort(String dokumentId, String zustand) {
    }

    /** T1_DokumentZuordnen, "Kandidaten und Dubletten in der Akte suchen": erkannte Daten + Hinweise. */
    public record SuchenAnfrage(String pflegehaushaltId, String bezugVorgangId, String bestehenderVorgangId,
                                String dokumentart, Boolean lesbar, String erkennungStatus, String absender,
                                String datum, Long betragCent, String zeitraum, String bezugsperson,
                                String leistungsart, Boolean nachweisBeigefuegt) {
    }

    /**
     * @param zuordnung eindeutig, bestehend, dublette oder unklar (Werte des Gateways "Zuordnung?")
     */
    public record SuchenAntwort(String zuordnung, String pflegehaushaltId, String bestehenderVorgangId,
                                String zuordnungsHinweis, String dublettenHinweis) {
    }

    /** "Dokument dem Vorgang in der Akte hinzufuegen". */
    public record VorgangAnhaengenAnfrage(String vorgangId, String pflegehaushaltId) {
    }

    /** "Nachweis in der Akte ablegen". */
    public record NachweisAnfrage(String pflegehaushaltId, String bezugVorgangId) {
    }

    /** "Eingang an Klaerungsstelle uebergeben" (Eingangsfrist). */
    public record UebergabeAnfrage(String abschlussgrund) {
    }

    public record UebergabeAntwort(String uebergebenAn) {
    }

    /** "Dokumentenzuordnung an alle Teams melden". */
    public record ZuordnungMeldenAnfrage(String eingangErgebnis, String abschlussgrund, String herkunft,
                                         String pflegehaushaltId, String bezugVorgangId,
                                         String bestehenderVorgangId, String uebergebenAn) {
    }

    /**
     * Nutzdaten von DOKUMENTENZUORDNUNG_GEMELDET (Vorschlag, OP-011).
     *
     * @param vorgangId Team-1-Vorgang, dem das Dokument angehaengt wurde, sonst {@code null}
     */
    public record DokumentenzuordnungGemeldet(String dokumentId, String herkunft, String eingangErgebnis,
                                              String zuordnungsstatus, String abschlussgrund,
                                              String bezugVorgangId, String vorgangId, String uebergebenAn) {
    }

    /** "Wartende Anforderung fortsetzen". */
    public record UnterlagenAnfrage(String dokumentId, String dokumentart, String leistungsart) {
    }

    /**
     * @param anforderungFortgesetzt eine wartende Anforderung wurde getroffen
     * @param anforderungLaeuft      nicht getroffen, aber fuer den Vorgang laeuft noch eine Anforderung
     *                               (z. B. gerade beim Erinnern) - der Eingang versucht es spaeter erneut
     */
    public record UnterlagenAntwort(boolean anforderungFortgesetzt, boolean anforderungLaeuft) {
    }

    /** T1_InformationAnfordern, "Anforderung ... erzeugen". */
    public record AnforderungAnfrage(String vorgangId, String pflegehaushaltId, String dokumentId,
                                     String fehlendeInfo, String anforderungZweck, String anforderungFrist) {
    }

    public record AnforderungAntwort(String anforderungId, String zustand) {
    }

    /** "Anforderung als erfuellt vermerken" / "Nichtbeschaffbarkeit dokumentieren". */
    public record AnforderungAbschlussAnfrage(String vorgangId, String pflegehaushaltId, String grund) {
    }

    public record ZustandAntwort(String zustand) {
    }

    /** "An Pruefstelle eskalieren": Gruppe und Prioritaet einer offenen Benutzeraufgabe aendern. */
    public record EskalationAnfrage(String prozessinstanzId, String aufgabe, String gruppe, Integer prioritaet) {
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
