/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Jackson085
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.erstattung.service;

import de.thi.pflegebackoffice.shared.fachmodell.Abschlussinformation;
import de.thi.pflegebackoffice.shared.fachmodell.Kennungen;
import de.thi.pflegebackoffice.shared.fachmodell.Prozessbereich;
import de.thi.pflegebackoffice.shared.fachmodell.Vorgangszustand;
import de.thi.pflegebackoffice.shared.fehler.FachlicherFehler;
import de.thi.pflegebackoffice.shared.nachricht.Ereignis;
import de.thi.pflegebackoffice.shared.nachricht.Ereignistyp;
import de.thi.pflegebackoffice.team1.Team1Konstanten;
import de.thi.pflegebackoffice.team1.akte.model.Dokument;
import de.thi.pflegebackoffice.team1.akte.model.Pflegehaushalt;
import de.thi.pflegebackoffice.team1.akte.model.Prozessinstanz;
import de.thi.pflegebackoffice.team1.akte.model.Vorgang;
import de.thi.pflegebackoffice.team1.akte.service.KennungsService;
import de.thi.pflegebackoffice.team1.erstattung.dto.EroeffnenAnfrage;
import de.thi.pflegebackoffice.team1.erstattung.dto.EroeffnenAntwort;
import de.thi.pflegebackoffice.team1.erstattung.dto.KlaerungsfallAnfrage;
import de.thi.pflegebackoffice.team1.erstattung.dto.KlaerungsfallAntwort;
import de.thi.pflegebackoffice.team1.erstattung.dto.SchliessenAnfrage;
import de.thi.pflegebackoffice.team1.erstattung.dto.SchliessenAntwort;
import de.thi.pflegebackoffice.team1.erstattung.dto.VorgangEroeffnetGemeldet;
import de.thi.pflegebackoffice.team1.prozess.config.Team1Vorgaben;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;

/**
 * Der Vorgang "Rechnung erstatten" in der Akte: eroeffnen, schliessen, an die Klaerungsstelle uebergeben.
 * Aufgerufen aus T1_RechnungErstattung und T1_VorgangSchliessen ueber {@code VorgangController}.
 */
@ApplicationScoped
public class VorgangService {

    static final String VORGANGSART = "RECHNUNG_ERSTATTEN";

    @Inject
    KennungsService kennungsDienst;

    @Inject
    Team1Vorgaben vorgaben;

    /** "Vorgang eroeffnen" - ein Vorgang je Rechnung. */
    @Transactional
    public EroeffnenAntwort eroeffnen(EroeffnenAnfrage a) {
        Dokument rechnung = Dokument.findeMitKennung(a.dokumentId())
                .orElseThrow(() -> FachlicherFehler.nichtGefunden("Rechnung " + a.dokumentId() + " ist nicht in der Akte."));

        // 1. schon eroeffnet? -> derselbe Vorgang (Schritt wird wiederholt)
        if (rechnung.vorgang != null) {
            return new EroeffnenAntwort(rechnung.vorgang.vorgangId);
        }

        // 2. Haushalt muss in der Akte sein
        Pflegehaushalt haushalt = Pflegehaushalt.findeMitKennung(a.pflegehaushaltId())
                .orElseThrow(() -> FachlicherFehler.nichtGefunden("Pflegehaushalt " + a.pflegehaushaltId() + " ist nicht in der Akte."));

        // 3. Vorgang anlegen, Frist = Vorgangsfrist
        Vorgang v = new Vorgang();
        v.vorgangId = kennungsDienst.naechste(Kennungen.VORGANG_TEAM1);
        v.pflegehaushalt = haushalt;
        v.prozessbereich = Prozessbereich.TEAM1_ERSTATTUNG;
        v.vorgangsart = VORGANGSART;
        v.bezugVorgangId = leer(a.bezugVorgangId()) ? null : a.bezugVorgangId();
        v.frist = Instant.now().plus(Duration.parse(vorgaben.getVorgangFrist()));
        v.naechsteAktion = "Backoffice: Bearbeitungsziel und Gegenstelle festlegen";
        v.naechsteAktionRolle = "backoffice";
        v.persist();

        // 4. Rechnung und Prozessinstanz an den Vorgang haengen
        rechnung.vorgang = v;
        Prozessinstanz pi = new Prozessinstanz();
        pi.prozessinstanzId = Kennungen.prozessinstanzId(v.vorgangId, 1);
        pi.vorgang = v;
        pi.engineInstanzId = a.prozessinstanzId();
        pi.prozessdefinitionKey = Team1Konstanten.PROZESS_RECHNUNG_ERSTATTUNG;
        pi.persist();
        return new EroeffnenAntwort(v.vorgangId);
    }

    /** "Vorgang in der Akte schliessen" - Endzustand und Grund festhalten. */
    @Transactional
    public SchliessenAntwort schliessen(String vorgangId, SchliessenAnfrage a) {
        Vorgang v = vorgang(vorgangId);

        // 1. schon geschlossen? -> nichts aendern (Schritt wird wiederholt)
        if (v.zustand.istEndzustand()) {
            return new SchliessenAntwort(nutzen(v.zustand));
        }

        // 2. nur ein Endzustand schliesst den Vorgang
        Vorgangszustand endzustand = Vorgangszustand.vonWert(a.endzustand());
        if (endzustand == null || !endzustand.istEndzustand()) {
            throw new FachlicherFehler(400, "kein-endzustand", "Kein Endzustand",
                    "Ein Vorgang schliesst nur mit einem Endzustand, nicht mit " + a.endzustand() + ".");
        }

        // 3. schliessen
        v.zustandSetzen(endzustand);
        v.abschlussgrund = leer(a.abschlussgrund()) ? null : a.abschlussgrund();
        v.naechsteAktion = "Keine - Vorgang abgeschlossen";
        v.naechsteAktionRolle = null;
        v.offeneKundenaufgabe = null;
        v.frist = null;
        return new SchliessenAntwort(nutzen(endzustand));
    }

    /** "Klaerungsfall an Klaerungsstelle uebergeben" - die Klaerungsstelle sieht ihn als naechste Aktion. */
    @Transactional
    public KlaerungsfallAntwort uebergeben(String vorgangId, KlaerungsfallAnfrage a) {
        Vorgang v = vorgang(vorgangId);
        v.naechsteAktion = "Klaerungsstelle: Klaerungsfall uebernehmen";
        v.naechsteAktionRolle = "klaerungsstelle";
        v.hinweis = leer(a.uebergabeHinweis()) ? v.hinweis : a.uebergabeHinweis();
        return new KlaerungsfallAntwort(Team1Konstanten.KLAERUNGSSTELLE);
    }

    /** Sendeaufgabe "Vorgang eroeffnet an alle Teams melden" -> gemeinsames Ereignis VORGANG_EROEFFNET. */
    public Ereignis<VorgangEroeffnetGemeldet> eroeffnetAlsEreignis(Map<String, Object> nachricht) {
        String vorgangId = text(nachricht, "vorgangId");
        String dokumentId = text(nachricht, "dokumentId");
        return Ereignis.neu(Ereignistyp.VORGANG_EROEFFNET, Team1Konstanten.QUELLE,
                text(nachricht, "pflegehaushaltId"), vorgangId, dokumentId,
                new VorgangEroeffnetGemeldet(vorgangId, dokumentId, text(nachricht, "bezugVorgangId"), text(nachricht, "herkunft")));
    }

    /** Sendeaufgabe "Abschlussinformation an alle Teams senden" -> gemeinsames Ereignis VORGANG_GESCHLOSSEN. */
    public Ereignis<Abschlussinformation> geschlossenAlsEreignis(Map<String, Object> nachricht) {
        String vorgangId = text(nachricht, "vorgangId");
        return Ereignis.neu(Ereignistyp.VORGANG_GESCHLOSSEN, Team1Konstanten.QUELLE,
                text(nachricht, "pflegehaushaltId"), vorgangId, vorgangId,
                new Abschlussinformation(Vorgangszustand.vonWert(text(nachricht, "endzustand")), text(nachricht, "abschlussgrund"),
                        text(nachricht, "ergebnisText"), text(nachricht, "bezugVorgangId"), Instant.now()));
    }

    /** Was der Kunde vom Vorgang hatte, je Endzustand (Handbuch 7.4 "Nutzen dokumentieren"). */
    static String nutzen(Vorgangszustand endzustand) {
        return switch (endzustand) {
            case ERFOLGREICH_ABGESCHLOSSEN -> "Erwartetes Ergebnis erreicht und bestaetigt; der Kunde musste die Einreichung nicht selbst organisieren.";
            case ERFOLGLOS_ABGESCHLOSSEN -> "Ergebnis der Gegenstelle festgestellt, mit dem erwarteten Ergebnis abgeglichen und dem Kunden verstaendlich erklaert.";
            case UEBERGEBEN -> "Vorgang mit dokumentierter Vorarbeit und Grund an die Klaerungsstelle uebergeben; nichts bleibt unbemerkt offen.";
            default -> "Vorgang kontrolliert beendet, Grund dokumentiert und Kunde informiert; ohne gueltige Freigabe wird nichts versandt.";
        };
    }

    private static Vorgang vorgang(String vorgangId) {
        return Vorgang.findeMitKennung(vorgangId)
                .orElseThrow(() -> FachlicherFehler.nichtGefunden("Vorgang " + vorgangId + " ist nicht in der Akte."));
    }

    private static boolean leer(String s) {
        return s == null || s.isBlank();
    }

    private static String text(Map<String, Object> nachricht, String feld) {
        Object wert = nachricht.get(feld);
        return wert == null || wert.toString().isBlank() ? null : wert.toString();
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
