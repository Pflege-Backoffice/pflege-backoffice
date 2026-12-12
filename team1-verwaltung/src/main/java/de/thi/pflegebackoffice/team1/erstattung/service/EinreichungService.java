/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Jackson085
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.erstattung.service;

import de.thi.pflegebackoffice.shared.fachmodell.Dokumentart;
import de.thi.pflegebackoffice.shared.fachmodell.Kennungen;
import de.thi.pflegebackoffice.shared.fachmodell.Vorgangszustand;
import de.thi.pflegebackoffice.shared.fehler.FachlicherFehler;
import de.thi.pflegebackoffice.team1.akte.model.Dokument;
import de.thi.pflegebackoffice.team1.akte.model.Vorgang;
import de.thi.pflegebackoffice.team1.erstattung.dto.AbgleichAnfrage;
import de.thi.pflegebackoffice.team1.erstattung.dto.EinreichungAnfrage;
import de.thi.pflegebackoffice.team1.erstattung.dto.EinreichungAntwort;
import de.thi.pflegebackoffice.team1.erstattung.dto.FreigabeAnfrage;
import de.thi.pflegebackoffice.team1.erstattung.dto.RueckmeldungAnfrage;
import de.thi.pflegebackoffice.team1.erstattung.dto.VersandAnfrage;
import de.thi.pflegebackoffice.team1.erstattung.dto.VersandStandAntwort;
import de.thi.pflegebackoffice.team1.erstattung.model.Abgleichstatus;
import de.thi.pflegebackoffice.team1.erstattung.model.Antworttyp;
import de.thi.pflegebackoffice.team1.erstattung.model.Einreichung;
import de.thi.pflegebackoffice.team1.erstattung.model.Ergebnisabgleich;
import de.thi.pflegebackoffice.team1.erstattung.model.Ergebnisart;
import de.thi.pflegebackoffice.team1.erstattung.model.Freigabeergebnis;
import de.thi.pflegebackoffice.team1.erstattung.model.Nachweisbedarf;
import de.thi.pflegebackoffice.team1.erstattung.model.Nachweisstatus;
import de.thi.pflegebackoffice.team1.erstattung.model.Rueckmeldung;
import de.thi.pflegebackoffice.team1.erstattung.model.Uebermittlungsweg;
import de.thi.pflegebackoffice.team1.erstattung.model.Versandstatus;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Einreichung, Rueckmeldung und Ergebnis in der Akte (Teamauftrag 1, Schritte 7-12 und Abschnitt 6).
 * Setzt dabei Zustand und naechste Aktion fuer die Vorgangsuebersicht.
 */
@ApplicationScoped
public class EinreichungService {

    // "Einreichung vorbereiten" (Schritt 7): Inhalt, Empfaenger, Anlagen und erwartete Folge
    @Transactional
    public EinreichungAntwort vorbereiten(String vorgangId, EinreichungAnfrage a) {
        Vorgang v = vorgang(vorgangId);
        List<Einreichung> bisher = Einreichung.fuerVorgang(v);
        Einreichung vorige = bisher.isEmpty() ? null : bisher.get(bisher.size() - 1);

        // 1. nach einem Aenderungswunsch dieselbe Runde, sonst eine neue
        Einreichung e = vorige != null && vorige.versandStatus == Versandstatus.NICHT_VERSANDT ? vorige : new Einreichung();
        if (e.vorgang == null) {
            e.vorgang = v;
            e.runde = bisher.size() + 1;
            e.korrelationsId = Kennungen.neueKorrelationsId();
            e.persist();
        }
        e.gegenstelle = a.gegenstelle();
        e.uebermittlungsweg = Uebermittlungsweg.vonWert(a.uebermittlungsweg());
        e.betragCent = a.betragCent();
        e.freigabe = null;
        e.freigabeKommentar = null;
        e.freigabeAm = null;

        // 2. Anlagen: zuerst Rechnung und Nachweis, als Nachreichung was seit dem letzten Versand kam
        Instant letzterVersand = bisher.stream().filter(b -> b.versandtAm != null).map(b -> b.versandtAm)
                .max(Instant::compareTo).orElse(null);
        e.anlagen.clear();
        if (letzterVersand == null) {
            e.anlagen.add(rechnung(v));
            Nachweisbedarf.fuerVorgang(v).stream()
                    .filter(n -> n.status == Nachweisstatus.VORHANDEN && n.nachweisDokument != null)
                    .forEach(n -> e.anlagen.add(n.nachweisDokument));
        } else {
            e.anlagen.addAll(Dokument.<Dokument>list("vorgang = ?1 and eingangAm > ?2", v, letzterVersand));
        }

        // 3. Texte fuer die Freigabe
        String anlagen = e.anlagen.stream().map(d -> (d.dokumentart == null ? "Dokument" : name(d.dokumentart)) + " " + d.dokumentId)
                .sorted().collect(Collectors.joining(", "));
        e.kundenZusammenfassung = (letzterVersand == null ? "Einreichung" : "Nachreichung zur Rueckfrage der Gegenstelle")
                + ": Wir senden " + anlagen + " an " + e.gegenstelle
                + (e.betragCent == null || e.betragCent <= 0 ? "." : " (Rechnungsbetrag " + euro(e.betragCent) + ").");
        boolean teil = Ergebnisart.TEILERSTATTUNG.wert().equals(a.erwartetesErgebnis());
        Long erwartet = a.erwarteterBetragCent() != null ? a.erwarteterBetragCent() : e.betragCent;
        e.erwarteteFolge = "Wir erwarten " + (teil ? "eine Teilerstattung" : "eine Erstattung")
                + (erwartet == null || erwartet <= 0 ? "" : " von " + euro(erwartet)) + " durch " + e.gegenstelle + ".";

        // 4. der Kunde ist dran (Freigabe ueber Team 2)
        v.zustandSetzen(Vorgangszustand.WARTET_AUF_KUNDE);
        v.naechsteAktion = "Kunde: Einreichung pruefen und freigeben";
        return new EinreichungAntwort(e.runde, e.kundenZusammenfassung, anlagen, e.erwarteteFolge, e.korrelationsId);
    }

    // "Freigabe festhalten" (Schritt 8): Freigabe, Ablehnung oder Aenderungswunsch
    @Transactional
    public void freigabe(String vorgangId, FreigabeAnfrage a) {
        Vorgang v = vorgang(vorgangId);
        Einreichung e = letzte(v);
        e.freigabe = Freigabeergebnis.vonWert(a.freigabe());
        e.freigabeKommentar = a.kommentar();
        e.freigabeAm = Instant.now();
        switch (e.freigabe) {
            case FREIGEGEBEN -> {
                v.zustandSetzen(Vorgangszustand.FREIGEGEBEN);
                v.naechsteAktion = "Team 3: Einreichung an " + e.gegenstelle + " uebermitteln";
            }
            case AENDERUNG -> {
                v.zustandSetzen(Vorgangszustand.IN_BEARBEITUNG);
                v.naechsteAktion = "Backoffice: Aenderungswunsch des Kunden umsetzen";
            }
            default -> v.naechsteAktion = "System: Vorgang schliessen";
        }
    }

    // "Uebermittlung protokollieren" (Schritt 9): Versandnachweis, sobald der Auftrag an Team 3 raus ist
    @Transactional
    public void versand(String vorgangId, VersandAnfrage a) {
        Vorgang v = vorgang(vorgangId);
        Einreichung e = letzte(v);
        Versandstatus status = Versandstatus.valueOf(a.versandStatus());
        boolean versandt = status == Versandstatus.VERSANDT;
        e.versandStatus = status;
        e.nachrichtId = a.nachrichtId();
        e.versandtAm = versandt ? Instant.now() : null;
        if (versandt) {
            v.zustandSetzen(Vorgangszustand.WARTET_AUF_GEGENSTELLE);
            v.naechsteAktion = "Gegenstelle: Antwort von " + e.gegenstelle + " abwarten (Team 3 fasst nach)";
        } else {
            v.naechsteAktion = "System: Vorgang an die Klaerungsstelle uebergeben";
        }
    }

    // "Kunde bricht ab": muss Team 3 eine Ruecknahme schicken?
    @Transactional
    public VersandStandAntwort versandStand(String vorgangId) {
        Vorgang v = vorgang(vorgangId);
        return new VersandStandAntwort(Einreichung.fuerVorgang(v).stream().anyMatch(e -> e.versandtAm != null));
    }

    // "Rueckmeldung festhalten" (Schritt 10)
    @Transactional
    public void rueckmeldung(String vorgangId, RueckmeldungAnfrage a) {
        Vorgang v = vorgang(vorgangId);
        Einreichung e = letzte(v);
        Rueckmeldung r = new Rueckmeldung();
        r.einreichung = e;
        r.antwortTyp = antworttyp(a.antwortTyp());
        r.text = a.text();
        r.nachfassAnzahl = a.nachfassAnzahl() == null ? 0 : a.nachfassAnzahl();
        r.korrelationsId = e.korrelationsId;
        r.persist();
        switch (r.antwortTyp) {
            case KEINE_ANTWORT, UNBEKANNT -> {
                v.zustandSetzen(Vorgangszustand.KLAERUNG_ERFORDERLICH);
                v.naechsteAktion = "Pruefstelle: Vorgang klaeren";
            }
            case RUECKFRAGE, NACHFORDERUNG -> {
                v.zustandSetzen(Vorgangszustand.IN_BEARBEITUNG);
                v.naechsteAktion = "Kunde: Unterlagen zur Rueckfrage der Gegenstelle nachreichen";
            }
            default -> {
                v.zustandSetzen(Vorgangszustand.IN_BEARBEITUNG);
                v.naechsteAktion = "Backoffice: Ergebnis festhalten und abgleichen";
            }
        }
    }

    // "Abgleich festhalten" (Schritt 12): erwartet, tatsaechlich, Abweichung
    @Transactional
    public void abgleich(String vorgangId, AbgleichAnfrage a) {
        Vorgang v = vorgang(vorgangId);
        Ergebnisabgleich g = Ergebnisabgleich.fuerVorgang(v).orElseGet(() -> {
            Ergebnisabgleich neu = new Ergebnisabgleich();
            neu.vorgang = v;
            return neu;
        });
        g.erwartetesErgebnis = Ergebnisart.vonWert(a.erwartetesErgebnis());
        g.erwarteterBetragCent = a.erwarteterBetragCent();
        g.tatsaechlichesErgebnis = Ergebnisart.vonWert(a.tatsaechlichesErgebnis());
        g.betragErstattetCent = a.betragErstattetCent();
        g.abgleichStatus = Abgleichstatus.vonWert(a.abgleichStatus());
        g.abweichungsText = a.abweichungsText();
        g.persist();
        v.naechsteAktion = "System: Vorgang schliessen";
    }

    private static Vorgang vorgang(String vorgangId) {
        return Vorgang.findeMitKennung(vorgangId)
                .orElseThrow(() -> FachlicherFehler.nichtGefunden("Vorgang " + vorgangId + " ist nicht in der Akte."));
    }

    private static Einreichung letzte(Vorgang v) {
        List<Einreichung> alle = Einreichung.fuerVorgang(v);
        if (alle.isEmpty()) {
            throw FachlicherFehler.nichtGefunden("Vorgang " + v.vorgangId + " hat keine Einreichung.");
        }
        return alle.get(alle.size() - 1);
    }

    private static Dokument rechnung(Vorgang v) {
        return Dokument.<Dokument>find("vorgang = ?1 and dokumentart = ?2 order by eingangAm", v, Dokumentart.RECHNUNG)
                .firstResultOptional()
                .orElseThrow(() -> FachlicherFehler.nichtGefunden("Vorgang " + v.vorgangId + " hat keine Rechnung."));
    }

    // unbekannte Werte von Team 3 klaert die Pruefstelle
    private static Antworttyp antworttyp(String wert) {
        try {
            return Antworttyp.vonWert(wert);
        } catch (IllegalArgumentException ex) {
            return Antworttyp.UNBEKANNT;
        }
    }

    private static String name(Dokumentart art) {
        return art == Dokumentart.RECHNUNG ? "Rechnung" : "Nachweis";
    }

    private static String euro(long cent) {
        return String.format("%d,%02d EUR", cent / 100, cent % 100);
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
