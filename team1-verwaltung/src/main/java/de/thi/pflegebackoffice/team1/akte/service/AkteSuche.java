/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – aus eingang/ nach akte/ verschoben
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Akte-Suche neu: Haushalt vor Dublette, Prozessbezug, Enum
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.akte.service;

import de.thi.pflegebackoffice.shared.fachmodell.Dokumentart;
import de.thi.pflegebackoffice.shared.fachmodell.Herkunft;
import de.thi.pflegebackoffice.shared.fachmodell.Vorgangszustand;
import de.thi.pflegebackoffice.shared.fachmodell.Zuordnungsstatus;
import de.thi.pflegebackoffice.shared.fehler.FachlicherFehler;
import de.thi.pflegebackoffice.team1.akte.model.Dokument;
import de.thi.pflegebackoffice.team1.akte.model.Person;
import de.thi.pflegebackoffice.team1.akte.model.Pflegehaushalt;
import de.thi.pflegebackoffice.team1.akte.model.Vorgang;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

/** Kleine Lese- und Umrechnungshilfen auf der Akte. */
public final class AkteSuche {

    private AkteSuche() {
    }

    public static boolean leer(String s) {
        return s == null || s.isBlank();
    }

    static String oderLeer(String s) {
        return s == null ? "" : s;
    }

    static Dokument dokument(String dokumentId) {
        return Dokument.findeMitKennung(dokumentId)
                .orElseThrow(() -> FachlicherFehler.nichtGefunden("Dokument " + dokumentId + " ist nicht in der Akte."));
    }

    static Optional<Pflegehaushalt> haushalt(String pflegehaushaltId) {
        return leer(pflegehaushaltId) ? Optional.empty() : Pflegehaushalt.findeMitKennung(pflegehaushaltId);
    }

    /** Pflegehaushalt ueber den Namen der Bezugsperson, nur wenn genau ein Haushalt passt. */
    static Optional<Pflegehaushalt> haushaltUeberBezugsperson(String bezugsperson) {
        if (leer(bezugsperson)) {
            return Optional.empty();
        }
        List<Pflegehaushalt> treffer = Person.<Person>list("lower(anzeigename) = lower(?1)", bezugsperson.trim())
                .stream().map(p -> p.pflegehaushalt).distinct().toList();
        return treffer.size() == 1 ? Optional.of(treffer.get(0)) : Optional.empty();
    }

    /** Ein Team-1-Vorgang, der noch laeuft. */
    public static Optional<Vorgang> offenerTeam1Vorgang(String vorgangId) {
        if (leer(vorgangId) || !vorgangId.startsWith("VG-T1-")) {
            return Optional.empty();
        }
        return Vorgang.findeMitKennung(vorgangId).filter(v -> !v.zustand.istEndzustand());
    }

    /**
     * Team-1-Vorgaenge des Haushalts, die gerade auf Unterlagen des Kunden warten. Bringt das Dokument einen
     * Prozessbezug mit (z. B. Bestellung VG-T2-...), zaehlen nur Vorgaenge mit demselben Bezug.
     */
    static List<Vorgang> wartendeVorgaenge(Pflegehaushalt haushalt, String bezugVorgangId) {
        return Vorgang.<Vorgang>list("pflegehaushalt = ?1 and zustand = ?2", haushalt, Vorgangszustand.WARTET_AUF_KUNDE)
                .stream()
                .filter(v -> v.vorgangId.startsWith("VG-T1-"))
                .filter(v -> leer(bezugVorgangId) || bezugVorgangId.equals(v.bezugVorgangId))
                .toList();
    }

    /** Anderes Dokument im selben Haushalt mit gleichem Absender, Datum und Betrag - und nicht schon verworfen. */
    static Optional<Dokument> dublette(Dokument d, Pflegehaushalt haushalt) {
        if (leer(d.daten.absender) || d.daten.dokumentdatum == null
                || d.daten.betragCent == null || d.daten.betragCent <= 0) {
            return Optional.empty();   // ohne Betrag (z. B. Nachweis) keine Dublettenpruefung
        }
        return Dokument.<Dokument>find("id <> ?1 and pflegehaushalt = ?2 and lower(daten.absender) = lower(?3)"
                                + " and daten.dokumentdatum = ?4 and daten.betragCent = ?5 and zuordnungsstatus <> ?6"
                                + " order by eingangAm",
                        d.id, haushalt, d.daten.absender.trim(), d.daten.dokumentdatum, d.daten.betragCent,
                        Zuordnungsstatus.VERWORFEN)
                .firstResultOptional();
    }

    /** BPMN-Wert ("Upload", "Team2", ...) -> Herkunft; unbekannt oder leer -> Upload. */
    static Herkunft herkunft(String wert) {
        try {
            return Herkunft.vonWert(wert);
        } catch (IllegalArgumentException unbekannt) {
            return Herkunft.UPLOAD;
        }
    }

    /** BPMN-Wert ("rechnung", "nachweis") -> Dokumentart; sonst null (unklar). */
    static Dokumentart dokumentart(String wert) {
        try {
            return Dokumentart.vonWert(wert);
        } catch (IllegalArgumentException unklar) {
            return null;
        }
    }

    /** Datum aus dem Formular (JJJJ-MM-TT); anderes Format -> null, der Text bleibt im Prozess. */
    static LocalDate datum(String wert) {
        if (leer(wert)) {
            return null;
        }
        try {
            return LocalDate.parse(wert.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
