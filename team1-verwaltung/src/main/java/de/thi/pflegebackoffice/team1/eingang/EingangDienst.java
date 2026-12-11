/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.eingang;

import de.thi.pflegebackoffice.shared.fachmodell.Dokumentart;
import de.thi.pflegebackoffice.shared.fachmodell.Kennungen;
import de.thi.pflegebackoffice.shared.fachmodell.Zuordnungsstatus;
import de.thi.pflegebackoffice.shared.fehler.FachlicherFehler;
import de.thi.pflegebackoffice.shared.nachricht.Ereignis;
import de.thi.pflegebackoffice.shared.nachricht.Ereignistyp;
import de.thi.pflegebackoffice.team1.Team1Konstanten;
import de.thi.pflegebackoffice.team1.akte.Dokument;
import de.thi.pflegebackoffice.team1.akte.Dokumentdaten;
import de.thi.pflegebackoffice.team1.akte.Ereignisprotokoll;
import de.thi.pflegebackoffice.team1.akte.KennungsDienst;
import de.thi.pflegebackoffice.team1.akte.Pflegehaushalt;
import de.thi.pflegebackoffice.team1.akte.Prozessinstanz;
import de.thi.pflegebackoffice.team1.akte.Vorgang;
import de.thi.pflegebackoffice.team1.eingang.EingangNachrichten.DokumentenzuordnungGemeldet;
import de.thi.pflegebackoffice.team1.eingang.EingangNachrichten.ErfassenAnfrage;
import de.thi.pflegebackoffice.team1.eingang.EingangNachrichten.ErfassenAntwort;
import de.thi.pflegebackoffice.team1.eingang.EingangNachrichten.NachweisAnfrage;
import de.thi.pflegebackoffice.team1.eingang.EingangNachrichten.SuchenAnfrage;
import de.thi.pflegebackoffice.team1.eingang.EingangNachrichten.SuchenAntwort;
import de.thi.pflegebackoffice.team1.eingang.EingangNachrichten.VorgangAnhaengenAnfrage;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.cibseven.bpm.engine.MismatchingMessageCorrelationException;
import org.cibseven.bpm.engine.RuntimeService;
import org.jboss.logging.Logger;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static de.thi.pflegebackoffice.team1.eingang.AkteSuche.leer;
import static de.thi.pflegebackoffice.team1.eingang.AkteSuche.oderLeer;

/**
 * Fachlogik hinter den REST-Endpunkten, die T1_Dokumenteingang und T1_DokumentZuordnen aufrufen.
 * Liest und schreibt die Akte (Dokument, Vorgang, Pflegehaushalt) und spricht dort, wo eine Nachricht
 * an einen anderen Prozess geht, die Engine an (immer mit {@code correlateWithResult}, E-008).
 */
@ApplicationScoped
public class EingangDienst {

    private static final Logger LOG = Logger.getLogger(EingangDienst.class);

    @Inject
    KennungsDienst kennungsDienst;

    @Inject
    RuntimeService runtimeService;

    /** Legt das Dokument in der Akte an (oder findet es wieder, wenn der Schritt wiederholt wird). */
    @Transactional
    public ErfassenAntwort erfassen(ErfassenAnfrage a) {
        String dokumentId = leer(a.dokumentId()) ? kennungsDienst.naechste(Kennungen.DOKUMENT) : a.dokumentId();
        Dokument d = Dokument.findeMitKennung(dokumentId).orElseGet(() -> {
            Dokument neu = new Dokument();
            neu.dokumentId = dokumentId;
            neu.herkunft = AkteSuche.herkunft(a.herkunft());
            neu.dateiname = a.dateiname();
            neu.persist();
            return neu;
        });
        AkteSuche.haushalt(a.pflegehaushaltId()).ifPresent(h -> d.pflegehaushalt = h);
        if (!leer(a.prozessinstanzId()) && Prozessinstanz.count("engineInstanzId", a.prozessinstanzId()) == 0) {
            Prozessinstanz pi = new Prozessinstanz();
            pi.prozessinstanzId = Kennungen.DOKUMENT_MUSTER.matcher(dokumentId).matches()
                    ? Kennungen.prozessinstanzIdFuerDokument(dokumentId, (int) Prozessinstanz.anzahlFuer(d) + 1)
                    : "PI-" + dokumentId + "-" + a.prozessinstanzId();
            pi.dokument = d;
            pi.engineInstanzId = a.prozessinstanzId();
            pi.prozessdefinitionKey = Team1Konstanten.PROZESS_DOKUMENTEINGANG;
            pi.persist();
        }
        return new ErfassenAntwort(dokumentId, "IN_BEARBEITUNG");
    }

    /**
     * Speichert die geprueften Dokumentdaten und sucht in der Akte: Dublette? Pflegehaushalt? Wartet ein
     * Team-1-Vorgang dieses Haushalts auf genau diese Unterlage? Ergebnis fuer das Gateway "Zuordnung?".
     */
    @Transactional
    public SuchenAntwort suchen(String dokumentId, SuchenAnfrage a) {
        Dokument d = AkteSuche.dokument(dokumentId);
        d.lesbar = a.lesbar();
        d.erkennungStatus = a.erkennungStatus();
        d.dokumentart = AkteSuche.dokumentart(a.dokumentart());
        if (d.daten == null) {
            d.daten = new Dokumentdaten();   // Hibernate laedt ein leeres @Embedded als null
        }
        d.daten.absender = a.absender();
        d.daten.dokumentdatum = AkteSuche.datum(a.datum());
        d.daten.betragCent = a.betragCent();
        d.daten.zeitraum = a.zeitraum();
        d.daten.bezugsperson = a.bezugsperson();
        d.daten.leistungsart = a.leistungsart();
        d.daten.nachweisBeigefuegt = a.nachweisBeigefuegt();

        Optional<Pflegehaushalt> haushalt = AkteSuche.haushalt(a.pflegehaushaltId())
                .or(() -> AkteSuche.haushaltUeberBezugsperson(a.bezugsperson()));
        haushalt.ifPresent(h -> d.pflegehaushalt = h);
        String haushaltId = haushalt.map(h -> h.pflegehaushaltId).orElse("");

        Optional<Dokument> dublette = AkteSuche.dublette(d);
        if (dublette.isPresent()) {
            Dokument vorhanden = dublette.get();
            d.dubletteVon = vorhanden;
            String vorgangId = vorhanden.vorgang == null ? "" : vorhanden.vorgang.vorgangId;
            String hinweis = "Neues Dokument %s (Absender: %s, Datum: %s, Betrag in Cent: %d) gleicht Dokument %s%s."
                    .formatted(dokumentId, d.daten.absender, d.daten.dokumentdatum, d.daten.betragCent,
                            vorhanden.dokumentId, vorgangId.isEmpty()
                                    ? " (noch keinem Vorgang zugeordnet - Vorgang unten eintragen)"
                                    : " in Vorgang " + vorgangId)
                    + " Vor dem Zusammenfuehren beide Dokumente vergleichen.";
            return new SuchenAntwort("dublette", haushaltId, vorgangId, "", hinweis);
        }
        if (haushalt.isEmpty()) {
            String hinweis = "Kein eindeutiger Pflegehaushalt in der Akte fuer Dokument %s (Absender: %s, Bezugsperson: %s). Bitte in der Akte suchen und eintragen."
                    .formatted(dokumentId, oderLeer(a.absender()), oderLeer(a.bezugsperson()));
            return new SuchenAntwort("unklar", "", "", hinweis, "");
        }
        Optional<Vorgang> bestehend = AkteSuche.offenerTeam1Vorgang(a.bestehenderVorgangId())
                .or(() -> AkteSuche.offenerTeam1Vorgang(a.bezugVorgangId()))
                .or(() -> d.dokumentart == Dokumentart.NACHWEIS
                        ? AkteSuche.wartenderVorgang(haushalt.get()) : Optional.empty());
        if (bestehend.isPresent()) {
            return new SuchenAntwort("bestehend", haushaltId, bestehend.get().vorgangId, "", "");
        }
        return new SuchenAntwort("eindeutig", haushaltId, "", "", "");
    }

    /** Haengt das Dokument an einen laufenden Vorgang. */
    @Transactional
    public void vorgangAnhaengen(String dokumentId, VorgangAnhaengenAnfrage a) {
        Dokument d = AkteSuche.dokument(dokumentId);
        Vorgang v = Vorgang.findeMitKennung(a.vorgangId())
                .orElseThrow(() -> FachlicherFehler.nichtGefunden("Vorgang " + a.vorgangId() + " ist nicht in der Akte."));
        d.vorgang = v;
        d.pflegehaushalt = v.pflegehaushalt;
        d.zuordnungsstatus = Zuordnungsstatus.BESTEHENDER_VORGANG;
    }

    /** Legt einen Nachweis beim Haushalt ab, wenn moeglich am Vorgang, auf den er sich bezieht. */
    @Transactional
    public void nachweisAblegen(String dokumentId, NachweisAnfrage a) {
        Dokument d = AkteSuche.dokument(dokumentId);
        d.dokumentart = Dokumentart.NACHWEIS;
        AkteSuche.haushalt(a.pflegehaushaltId()).ifPresent(h -> d.pflegehaushalt = h);
        AkteSuche.offenerTeam1Vorgang(a.bezugVorgangId()).ifPresent(v -> d.vorgang = v);
        d.zuordnungsstatus = Zuordnungsstatus.ZUGEORDNET;
    }

    /** Gibt das Dokument an die Klaerungsstelle (z. B. Eingangsfrist ueberschritten). */
    @Transactional
    public String uebergeben(String dokumentId, String abschlussgrund) {
        Dokument d = AkteSuche.dokument(dokumentId);
        d.zuordnungsstatus = Zuordnungsstatus.UEBERGEBEN;
        d.abschlussgrund = abschlussgrund;
        return Team1Konstanten.KLAERUNGSSTELLE;
    }

    /**
     * Datentransformation fuer die Route der Sendeaufgabe "Dokumentenzuordnung melden": Fachnachricht aus
     * dem Modell (dokumentId, abschlussgrund, herkunft, pflegehaushaltId, bezugVorgangId,
     * bestehenderVorgangId) -> gemeinsames Ereignis DOKUMENTENZUORDNUNG_GEMELDET. Das Eingangsergebnis
     * folgt aus dem Abschlussgrund. Liest und schreibt die Akte nicht.
     */
    public Ereignis<DokumentenzuordnungGemeldet> zuordnungAlsEreignis(Map<String, Object> nachricht) {
        String dokumentId = text(nachricht, "dokumentId");
        String abschlussgrund = text(nachricht, "abschlussgrund");
        String ergebnis = eingangErgebnis(abschlussgrund);
        String vorgangId = "BESTEHENDER_VORGANG".equals(ergebnis) ? text(nachricht, "bestehenderVorgangId") : null;
        return Ereignis.neu(Ereignistyp.DOKUMENTENZUORDNUNG_GEMELDET, Team1Konstanten.QUELLE,
                text(nachricht, "pflegehaushaltId"), vorgangId, dokumentId,
                new DokumentenzuordnungGemeldet(dokumentId, text(nachricht, "herkunft"), ergebnis,
                        zuordnungsstatus(ergebnis).name(), abschlussgrund, text(nachricht, "bezugVorgangId"),
                        vorgangId, "UEBERGEBEN".equals(ergebnis) ? Team1Konstanten.KLAERUNGSSTELLE : null));
    }

    /**
     * Haelt das Ergebnis des Eingangs am Dokument fest und schreibt das Ereignis ins Ereignisprotokoll
     * des Haushalts. Ein schon protokolliertes Ereignis wird uebersprungen (erneute Zustellung).
     */
    @Transactional
    public Ereignis<?> zuordnungFesthalten(Ereignis<?> ereignis) {
        if (Ereignisprotokoll.istBekannt(ereignis.ereignisId())) {
            return ereignis;
        }
        String dokumentId = String.valueOf(ereignis.nutzdatenFeld("dokumentId"));
        Dokument d = AkteSuche.dokument(dokumentId);
        AkteSuche.haushalt(ereignis.pflegehaushaltId()).ifPresent(h -> d.pflegehaushalt = h);
        d.zuordnungsstatus = zuordnungsstatus(String.valueOf(ereignis.nutzdatenFeld("eingangErgebnis")));
        Object grund = ereignis.nutzdatenFeld("abschlussgrund");
        d.abschlussgrund = grund == null || grund.toString().isBlank() ? null : grund.toString();
        if (d.pflegehaushalt != null) {
            Ereignisprotokoll.ausEreignis(ereignis).persist();
        }
        return ereignis;
    }

    /** Ergebnis des Eingangs (fuer die anderen Teams) aus dem Abschlussgrund des Modells. */
    static String eingangErgebnis(String abschlussgrund) {
        return switch (oderLeer(abschlussgrund)) {
            case "NACHWEIS_ABGELEGT" -> "NACHWEIS_ABGELEGT";
            case "DEM_BESTEHENDEN_VORGANG_ZUGEORDNET" -> "BESTEHENDER_VORGANG";
            case "DUBLETTE_VERWORFEN" -> "VERWORFEN";
            default -> "UEBERGEBEN";
        };
    }

    private static Zuordnungsstatus zuordnungsstatus(String eingangErgebnis) {
        return switch (oderLeer(eingangErgebnis)) {
            case "NACHWEIS_ABGELEGT" -> Zuordnungsstatus.ZUGEORDNET;
            case "BESTEHENDER_VORGANG" -> Zuordnungsstatus.BESTEHENDER_VORGANG;
            case "VERWORFEN" -> Zuordnungsstatus.VERWORFEN;
            default -> Zuordnungsstatus.UEBERGEBEN;
        };
    }

    private static String text(Map<String, Object> nachricht, String feld) {
        Object wert = nachricht.get(feld);
        return wert == null || wert.toString().isBlank() ? null : wert.toString();
    }

    /**
     * Nachricht NeueRechnungZugeordnet aus dem Nachrichten-Endereignis "Rechnung zur Erstattung uebergeben":
     * vermerkt die Rechnung in der Akte und startet T1_RechnungErstattung mit den Daten der Nachricht.
     * Wird die Nachricht erneut zugestellt, startet kein zweiter Vorgang.
     */
    @Transactional
    public void rechnungUebergeben(Map<String, Object> nachricht) {
        String dokumentId = text(nachricht, "dokumentId");
        Dokument d = AkteSuche.dokument(dokumentId);
        if (d.zuordnungsstatus == Zuordnungsstatus.ZUGEORDNET && d.dokumentart == Dokumentart.RECHNUNG) {
            LOG.infof("Rechnung %s wurde bereits uebergeben - kein zweiter Vorgang", dokumentId);
            return;
        }
        d.dokumentart = Dokumentart.RECHNUNG;
        d.zuordnungsstatus = Zuordnungsstatus.ZUGEORDNET;
        AkteSuche.haushalt(text(nachricht, "pflegehaushaltId")).ifPresent(h -> d.pflegehaushalt = h);
        Map<String, Object> variablen = new HashMap<>();
        nachricht.forEach((name, wert) -> variablen.put(name, wert instanceof Integer i ? Long.valueOf(i) : wert));
        try {
            runtimeService.createMessageCorrelation(Team1Konstanten.NACHRICHT_NEUE_RECHNUNG)
                    .setVariables(variablen)
                    .correlateWithResult();
        } catch (MismatchingMessageCorrelationException e) {
            throw new FachlicherFehler(409, "kein-erstattungsprozess", "Erstattungsprozess nicht verfuegbar",
                    "Kein Prozess startet mit " + Team1Konstanten.NACHRICHT_NEUE_RECHNUNG + " (T1_RechnungErstattung deployt?).");
        }
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
