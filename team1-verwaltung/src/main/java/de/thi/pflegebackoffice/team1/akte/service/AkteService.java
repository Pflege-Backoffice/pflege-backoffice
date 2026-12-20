/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Akte-Logik aus eingang/EingangService herausgeloest
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Fachlichkeit aus den DPE-Modellen ergaenzt
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Akte-Suche neu: Haushalt vor Dublette, Prozessbezug, Enum
 * Geaendert: @irinalozovskaya (KI-generiert, Claude) – erfassen merkt sich bezugVorgangId am Dokument
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.akte.service;

import de.thi.pflegebackoffice.team1.akte.model.Dokument;
import de.thi.pflegebackoffice.team1.akte.model.Dokumentdaten;
import de.thi.pflegebackoffice.team1.akte.model.Ereignisprotokoll;
import de.thi.pflegebackoffice.team1.akte.model.Pflegehaushalt;
import de.thi.pflegebackoffice.team1.akte.model.Prozessinstanz;
import de.thi.pflegebackoffice.team1.akte.model.Vorgang;
import de.thi.pflegebackoffice.shared.fachmodell.Dokumentart;
import de.thi.pflegebackoffice.shared.fachmodell.Herkunft;
import de.thi.pflegebackoffice.shared.fachmodell.Kennungen;
import de.thi.pflegebackoffice.shared.fachmodell.Zuordnungsstatus;
import de.thi.pflegebackoffice.shared.fehler.FachlicherFehler;
import de.thi.pflegebackoffice.shared.nachricht.Ereignis;
import de.thi.pflegebackoffice.team1.Team1Konstanten;
import de.thi.pflegebackoffice.team1.akte.controller.AkteController;
import de.thi.pflegebackoffice.team1.akte.dto.ErfassenAnfrage;
import de.thi.pflegebackoffice.team1.akte.dto.GeschlossenerVorgangAnfrage;
import de.thi.pflegebackoffice.team1.akte.dto.GeschlossenerVorgangAntwort;
import de.thi.pflegebackoffice.team1.akte.dto.HinweisAnfrage;
import de.thi.pflegebackoffice.team1.akte.dto.ErfassenAntwort;
import de.thi.pflegebackoffice.team1.akte.dto.NachweisAnfrage;
import de.thi.pflegebackoffice.team1.akte.dto.SuchenAnfrage;
import de.thi.pflegebackoffice.team1.akte.dto.SuchenAntwort;
import de.thi.pflegebackoffice.team1.akte.dto.VorgangAnhaengenAnfrage;
import de.thi.pflegebackoffice.team1.akte.dto.Zuordnungsergebnis;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static de.thi.pflegebackoffice.team1.Texte.leer;
import static de.thi.pflegebackoffice.team1.Texte.oderLeer;

/**
 * Fachlogik auf der Akte (Dokument, Vorgang, Pflegehaushalt): anlegen, zuordnen, ablegen, uebergeben.
 * Wird von allen Team-1-Prozessen genutzt, ueber {@link AkteController} oder aus Camel-Routen.
 */
@ApplicationScoped
public class AkteService {

    @Inject
    KennungsService kennungsDienst;

    /** Legt das Dokument in der Akte an (oder findet es wieder, wenn der Schritt wiederholt wird). */
    @Transactional
    public ErfassenAntwort erfassen(ErfassenAnfrage a) {
        String dokumentId = leer(a.dokumentId()) ? kennungsDienst.naechste(Kennungen.DOKUMENT) : a.dokumentId();
        Dokument d = Dokument.findeMitKennung(dokumentId).orElseGet(() -> {
            Dokument neu = new Dokument();
            neu.dokumentId = dokumentId;
            neu.herkunft = Herkunft.vonWert(a.herkunft());   // beim Eingang schon geprueft
            neu.dateiname = a.dateiname();
            neu.bezugVorgangId = leer(a.bezugVorgangId()) ? null : a.bezugVorgangId();   // Vorgang aus dem Portal-Upload merken (Portal zeigt "Nachweis eingereicht"). @irinalozovskaya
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

    /** "Kandidaten und Dubletten in der Akte suchen" - die erste passende Regel gewinnt. */
    @Transactional
    public SuchenAntwort suchen(String dokumentId, SuchenAnfrage a) {
        Dokument d = AkteSuche.dokument(dokumentId);
        datenUebernehmen(d, a);

        // 1. Haushalt? -> ueber Kennung, sonst eindeutigen Namen
        Optional<Pflegehaushalt> gefunden = AkteSuche.haushalt(a.pflegehaushaltId())
                .or(() -> AkteSuche.haushaltUeberBezugsperson(a.bezugsperson()));
        if (gefunden.isEmpty()) {
            return unklar("", "Kein eindeutiger Pflegehaushalt in der Akte fuer Dokument %s (Absender: %s, Bezugsperson: %s). Bitte in der Akte suchen und eintragen."
                    .formatted(dokumentId, oderLeer(a.absender()), oderLeer(a.bezugsperson())));
        }
        Pflegehaushalt haushalt = gefunden.get();
        String haushaltId = haushalt.pflegehaushaltId;

        // 2. Dublette? -> gleiches Dokument im selben Haushalt
        Optional<Dokument> dublette = AkteSuche.dublette(d, haushalt);
        if (dublette.isPresent()) {
            Dokument vorhanden = dublette.get();
            String vorgangId = vorhanden.vorgang == null ? "" : vorhanden.vorgang.vorgangId;
            String hinweis = "Neues Dokument %s (Absender: %s, Datum: %s, Betrag in Cent: %d) gleicht Dokument %s%s."
                    .formatted(dokumentId, d.daten.absender, d.daten.dokumentdatum, d.daten.betragCent,
                            vorhanden.dokumentId, vorgangId.isEmpty()
                                    ? " (noch keinem Vorgang zugeordnet - Vorgang unten eintragen)"
                                    : " in Vorgang " + vorgangId)
                    + " Vor dem Zusammenfuehren beide Dokumente vergleichen.";
            return new SuchenAntwort(Zuordnungsergebnis.DUBLETTE, haushaltId, vorgangId, "", hinweis);
        }

        // 3. Genannter Vorgang? -> muss zum Haushalt gehoeren
        Optional<Vorgang> genannt = AkteSuche.offenerTeam1Vorgang(a.bestehenderVorgangId())
                .or(() -> AkteSuche.offenerTeam1Vorgang(a.bezugVorgangId()));
        if (genannt.isPresent()) {
            Vorgang v = genannt.get();
            return v.pflegehaushalt.pflegehaushaltId.equals(haushaltId) ? bestehend(haushaltId, v)
                    : unklar(haushaltId, "Vorgang %s gehoert nicht zum Pflegehaushalt %s. Bitte pruefen."
                            .formatted(v.vorgangId, haushaltId));
        }

        // 4. Nachweis: wartet genau ein Vorgang darauf?
        if (d.dokumentart == Dokumentart.NACHWEIS) {
            List<Vorgang> wartend = AkteSuche.wartendeVorgaenge(haushalt, a.bezugVorgangId());
            if (wartend.size() == 1) {
                return bestehend(haushaltId, wartend.get(0));
            }
            if (wartend.size() > 1) {
                return unklar(haushaltId, "Mehrere Vorgaenge warten auf Unterlagen: %s. Bitte den passenden eintragen."
                        .formatted(String.join(", ", wartend.stream().map(v -> v.vorgangId).toList())));
            }
        }

        // 5. sonst eindeutig
        return new SuchenAntwort(Zuordnungsergebnis.EINDEUTIG, haushaltId, "", "", "");
    }

    /** Geprueften Daten ans Dokument; spaetere Dublettenpruefungen vergleichen mit ihnen. */
    private static void datenUebernehmen(Dokument d, SuchenAnfrage a) {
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
    }

    private static SuchenAntwort bestehend(String haushaltId, Vorgang v) {
        return new SuchenAntwort(Zuordnungsergebnis.BESTEHEND, haushaltId, v.vorgangId, "", "");
    }

    private static SuchenAntwort unklar(String haushaltId, String hinweis) {
        return new SuchenAntwort(Zuordnungsergebnis.UNKLAR, haushaltId, "", hinweis, "");
    }

    @Transactional
    public void vorgangAnhaengen(String dokumentId, VorgangAnhaengenAnfrage a) {
        Dokument d = AkteSuche.dokument(dokumentId);
        Vorgang v = Vorgang.findeMitKennung(a.vorgangId())
                .orElseThrow(() -> FachlicherFehler.nichtGefunden("Vorgang " + a.vorgangId() + " ist nicht in der Akte."));
        d.vorgang = v;
        d.pflegehaushalt = v.pflegehaushalt;
        d.zuordnungsstatus = Zuordnungsstatus.BESTEHENDER_VORGANG;
    }

    /** "Nachweis in der Akte ablegen" - die Datei liegt schon im Dokumente-Ordner. */
    @Transactional
    public void nachweisAblegen(String dokumentId, NachweisAnfrage a) {
        Dokument d = AkteSuche.dokument(dokumentId);
        AkteSuche.haushalt(a.pflegehaushaltId()).ifPresent(h -> d.pflegehaushalt = h);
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
     * Vermerkt eine zugeordnete Rechnung in der Akte.
     *
     * @return false, wenn sie schon vermerkt war (Nachricht erneut zugestellt)
     */
    @Transactional
    public boolean rechnungVermerken(String dokumentId, String pflegehaushaltId) {
        Dokument d = AkteSuche.dokument(dokumentId);
        if (d.zuordnungsstatus == Zuordnungsstatus.ZUGEORDNET && d.dokumentart == Dokumentart.RECHNUNG) {
            return false;
        }
        d.dokumentart = Dokumentart.RECHNUNG;
        d.zuordnungsstatus = Zuordnungsstatus.ZUGEORDNET;
        AkteSuche.haushalt(pflegehaushaltId).ifPresent(h -> d.pflegehaushalt = h);
        return true;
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

    /** Zuordnungsstatus des Dokuments aus dem Ergebnis des Eingangs. */
    public static Zuordnungsstatus zuordnungsstatus(String eingangErgebnis) {
        return switch (oderLeer(eingangErgebnis)) {
            case "NACHWEIS_ABGELEGT" -> Zuordnungsstatus.ZUGEORDNET;
            case "BESTEHENDER_VORGANG" -> Zuordnungsstatus.BESTEHENDER_VORGANG;
            case "VERWORFEN" -> Zuordnungsstatus.VERWORFEN;
            default -> Zuordnungsstatus.UEBERGEBEN;
        };
    }

    /** Gruende, aus denen ein Vorgang wegen des fehlenden Nachweises geschlossen wurde. */
    static final Set<String> NACHWEIS_GRUENDE = Set.of("NACHWEIS_NICHT_BESCHAFFBAR", "NACHWEIS_NICHT_PASSEND");

    /** Nicht angefordertes Dokument zum laufenden Vorgang: Hinweis fuer die Sachbearbeitung anhaengen. */
    @Transactional
    public boolean hinweisSetzen(String vorgangId, HinweisAnfrage a) {
        Optional<Vorgang> vorgang = AkteSuche.offenerTeam1Vorgang(vorgangId);
        vorgang.ifPresent(v -> {
            String text = "Neues Dokument " + a.dokumentId() + " (" + oderLeer(a.dokumentart())
                    + ") eingegangen, nicht angefordert - pruefen, ob der Vorgang betroffen ist";
            v.hinweis = leer(v.hinweis) ? text : v.hinweis + " | " + text;
        });
        return vorgang.isPresent();
    }

    /** "Geschlossenen Vorgang zum Nachweis suchen" - kam der Nachweis zu spaet fuer einen Vorgang? */
    @Transactional
    public GeschlossenerVorgangAntwort geschlossenenVorgangSuchen(String dokumentId, GeschlossenerVorgangAnfrage a) {
        GeschlossenerVorgangAntwort keiner = new GeschlossenerVorgangAntwort(false, "", "", "");

        // 1. ohne Bezug oder Haushalt gibt es nichts zu suchen
        if (leer(a.bezugVorgangId()) || leer(a.pflegehaushaltId())) {
            return keiner;
        }

        // 2. alle Vorgaenge zum selben Bezug im Haushalt, die wegen des fehlenden Nachweises geschlossen wurden
        List<Vorgang> geschlossen = Vorgang.<Vorgang>list(
                "bezugVorgangId = ?1 and pflegehaushalt.pflegehaushaltId = ?2 and geschlossenAm is not null"
                        + " and abschlussgrund in ?3 order by geschlossenAm desc",
                a.bezugVorgangId(), a.pflegehaushaltId(), NACHWEIS_GRUENDE);
        if (geschlossen.isEmpty()) {
            return keiner;
        }
        Vorgang v = geschlossen.get(0);

        // 3. Hinweis fuer die Sachbearbeitung, bei mehreren alle nennen
        String vorgaenge = String.join(", ", geschlossen.stream().map(x -> x.vorgangId).toList());
        String hinweis = "Zum Bezug %s wurde(n) bereits wegen des fehlenden Nachweises geschlossen: %s. Jetzt ist der Nachweis %s eingegangen und in der Akte abgelegt. Bitte pruefen, ob eine Rechnung wieder aufgenommen oder neu eingereicht wird."
                .formatted(a.bezugVorgangId(), vorgaenge, dokumentId);
        return new GeschlossenerVorgangAntwort(true, v.vorgangId, v.abschlussgrund, hinweis);
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
