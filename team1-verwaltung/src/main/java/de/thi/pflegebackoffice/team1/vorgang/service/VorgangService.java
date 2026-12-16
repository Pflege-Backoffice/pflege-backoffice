/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Jackson085
 * Hauptautor: @Jackson085 mit Co-Autor Claude Code (Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.vorgang.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import de.thi.pflegebackoffice.shared.fachmodell.Abschlussinformation;
import de.thi.pflegebackoffice.shared.fachmodell.Kennungen;
import de.thi.pflegebackoffice.shared.fachmodell.Prozessbereich;
import de.thi.pflegebackoffice.shared.fachmodell.Vorgangszustand;
import de.thi.pflegebackoffice.shared.fehler.FachlicherFehler;
import de.thi.pflegebackoffice.shared.nachricht.Ereignis;
import de.thi.pflegebackoffice.shared.nachricht.Ereignistyp;
import de.thi.pflegebackoffice.shared.nachricht.NachrichtenFormate;
import de.thi.pflegebackoffice.team1.Team1Konstanten;
import de.thi.pflegebackoffice.team1.akte.model.Dokument;
import de.thi.pflegebackoffice.team1.akte.model.Ergebnis;
import de.thi.pflegebackoffice.team1.akte.model.Vorgang;
import de.thi.pflegebackoffice.team1.akte.service.KennungsService;
import de.thi.pflegebackoffice.team1.prozess.config.Team1Vorgaben;
import de.thi.pflegebackoffice.team1.vorgang.dto.EroeffnenAnfrage;
import de.thi.pflegebackoffice.team1.vorgang.dto.EroeffnenAntwort;
import de.thi.pflegebackoffice.team1.vorgang.dto.KlaerungsfallAnfrage;
import de.thi.pflegebackoffice.team1.vorgang.dto.KlaerungsfallAntwort;
import de.thi.pflegebackoffice.team1.vorgang.dto.SchliessenAnfrage;
import de.thi.pflegebackoffice.team1.vorgang.dto.VorgangEroeffnetGemeldet;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.transaction.Transactional;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import static de.thi.pflegebackoffice.team1.Texte.leer;
import static de.thi.pflegebackoffice.team1.Texte.text;

/**
 * Der Vorgang "Rechnung erstatten" in der Akte: eroeffnen, schliessen, an die Klaerungsstelle uebergeben.
 * Aufgerufen aus T1_RechnungErstattung und T1_VorgangSchliessen ueber {@code VorgangController}.
 */
@ApplicationScoped
@Named("team1Vorgang")
public class VorgangService {

    @Inject
    KennungsService kennungsDienst;

    @Inject
    Team1Vorgaben vorgaben;

    /** "Vorgang eroeffnen" - legt zur neuen Rechnung den Vorgang an und haengt die Rechnung daran. */
    @Transactional
    public EroeffnenAntwort eroeffnen(EroeffnenAnfrage a) {
        Dokument rechnung = Dokument.findeMitKennung(a.dokumentId())
                .orElseThrow(() -> FachlicherFehler.nichtGefunden("Rechnung " + a.dokumentId() + " ist nicht in der Akte."));

        // 1. schon eroeffnet? -> derselbe Vorgang (Schritt wird wiederholt)
        if (rechnung.vorgang != null) {
            return new EroeffnenAntwort(rechnung.vorgang.vorgangId, pflegekasse(rechnung));
        }

        // 2. Vorgang im Haushalt der Rechnung anlegen (den hat der Dokumenteingang zugeordnet)
        Vorgang v = new Vorgang();
        v.vorgangId = kennungsDienst.naechste(Kennungen.VORGANG_TEAM1);
        v.pflegehaushalt = rechnung.pflegehaushalt;
        v.prozessbereich = Prozessbereich.TEAM1_ERSTATTUNG;
        v.bezugVorgangId = leer(a.bezugVorgangId()) ? null : a.bezugVorgangId();
        // fuer die Vorgangsuebersicht (Teamauftrag 1, Abschnitt 2): naechste Aktion und Frist
        v.naechsteAktion = "Backoffice: Bearbeitungsziel und Gegenstelle festlegen";
        v.frist = Instant.now().plus(Duration.parse(vorgaben.getVorgangFrist()));
        v.persist();

        // 3. Rechnung an den Vorgang haengen
        rechnung.vorgang = v;
        return new EroeffnenAntwort(v.vorgangId, pflegekasse(rechnung));
    }

    /** "Vorgang in der Akte schliessen" - Endzustand, Ergebnis, Grund und Nutzen festhalten (Handbuch 7.4). */
    @Transactional
    public void schliessen(String vorgangId, SchliessenAnfrage a) {
        Vorgang v = vorgang(vorgangId);

        // 1. schon geschlossen? -> nichts aendern (Schritt wird wiederholt)
        if (v.zustand.istEndzustand()) {
            return;
        }

        // 2. nur ein Endzustand schliesst den Vorgang
        Vorgangszustand endzustand = Vorgangszustand.vonWert(a.endzustand());
        if (endzustand == null || !endzustand.istEndzustand()) {
            throw new FachlicherFehler(400, "kein-endzustand", "Kein Endzustand",
                    "Ein Vorgang schliesst nur mit einem Endzustand, nicht mit " + a.endzustand() + ".");
        }

        // 3. schliessen; nichts mehr offen
        v.zustandSetzen(endzustand);
        v.abschlussgrund = leer(a.abschlussgrund()) ? null : a.abschlussgrund();
        v.naechsteAktion = null;
        v.frist = null;

        // 4. Ergebnis festhalten
        Ergebnis e = new Ergebnis();
        e.vorgang = v;
        e.endzustand = endzustand;
        e.abschlussgrund = v.abschlussgrund;
        e.ergebnisText = leer(a.ergebnisText()) ? null : a.ergebnisText();
        e.nutzen = nutzen(endzustand);
        e.persist();
    }

    /** "Klaerungsfall an Klaerungsstelle uebergeben" - die Klaerungsstelle ist mit der naechsten Aktion dran. */
    @Transactional
    public KlaerungsfallAntwort uebergeben(String vorgangId, KlaerungsfallAnfrage a) {
        Vorgang v = vorgang(vorgangId);

        // 1. interner Hinweis und naechste Aktion fuer die Klaerungsstelle
        v.hinweis = leer(a.uebergabeHinweis()) ? v.hinweis : a.uebergabeHinweis();
        v.naechsteAktion = "Klaerungsstelle: Klaerungsfall uebernehmen";

        // 2. Uebergabe am Ergebnis festhalten (das hat "Vorgang schliessen" angelegt)
        Ergebnis.fuerVorgang(v).ifPresent(e -> {
            e.uebergebenAn = Team1Konstanten.KLAERUNGSSTELLE;
            e.uebergabeZeitpunkt = Instant.now();
        });
        return new KlaerungsfallAntwort(Team1Konstanten.KLAERUNGSSTELLE);
    }

    /** Rumpf fuer die Service-Tasks "Eroeffnung an Team 2/3 senden": gemeinsames Ereignis VORGANG_EROEFFNET als JSON. */
    public String eroeffnetAlsJson(Map<String, Object> nachricht) throws JsonProcessingException {
        return NachrichtenFormate.JSON_MAPPER.writeValueAsString(eroeffnetAlsEreignis(nachricht));
    }

    private Ereignis<VorgangEroeffnetGemeldet> eroeffnetAlsEreignis(Map<String, Object> nachricht) {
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

    // Vorschlag fuer "Bearbeitungsziel und Gegenstelle festlegen"
    private static String pflegekasse(Dokument rechnung) {
        return rechnung.pflegehaushalt == null || leer(rechnung.pflegehaushalt.pflegekasse) ? "" : rechnung.pflegehaushalt.pflegekasse;
    }

    private static Vorgang vorgang(String vorgangId) {
        return Vorgang.findeMitKennung(vorgangId)
                .orElseThrow(() -> FachlicherFehler.nichtGefunden("Vorgang " + vorgangId + " ist nicht in der Akte."));
    }

    // Nutzen fuer den Kunden je Endzustand (Handbuch 7.4, Texte sind Projektannahme)
    private static String nutzen(Vorgangszustand endzustand) {
        return switch (endzustand) {
            case ERFOLGREICH_ABGESCHLOSSEN -> "Erwartetes Ergebnis erreicht und bestaetigt; der Kunde musste die Einreichung nicht selbst organisieren.";
            case ERFOLGLOS_ABGESCHLOSSEN -> "Ergebnis der Gegenstelle festgestellt, mit dem erwarteten Ergebnis abgeglichen und dem Kunden verstaendlich erklaert.";
            case UEBERGEBEN -> "Vorgang mit dokumentierter Vorarbeit und Grund an die Klaerungsstelle uebergeben; nichts bleibt unbemerkt offen.";
            default -> "Vorgang kontrolliert beendet und Grund dokumentiert; ohne gueltige Freigabe wird nichts versandt.";
        };
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
