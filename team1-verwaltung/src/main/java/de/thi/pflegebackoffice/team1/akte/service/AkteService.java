/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Akte-Logik aus eingang/EingangService herausgeloest
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Fachlichkeit aus den DPE-Modellen ergaenzt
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
import de.thi.pflegebackoffice.shared.fachmodell.Kennungen;
import de.thi.pflegebackoffice.shared.fachmodell.Zuordnungsstatus;
import de.thi.pflegebackoffice.shared.fehler.FachlicherFehler;
import de.thi.pflegebackoffice.shared.nachricht.Ereignis;
import de.thi.pflegebackoffice.team1.Team1Konstanten;
import de.thi.pflegebackoffice.team1.akte.dto.ErfassenAnfrage;
import de.thi.pflegebackoffice.team1.akte.dto.GeschlossenerVorgangAnfrage;
import de.thi.pflegebackoffice.team1.akte.dto.GeschlossenerVorgangAntwort;
import de.thi.pflegebackoffice.team1.akte.dto.HinweisAnfrage;
import de.thi.pflegebackoffice.team1.akte.dto.ErfassenAntwort;
import de.thi.pflegebackoffice.team1.akte.dto.NachweisAnfrage;
import de.thi.pflegebackoffice.team1.akte.dto.SuchenAnfrage;
import de.thi.pflegebackoffice.team1.akte.dto.SuchenAntwort;
import de.thi.pflegebackoffice.team1.akte.dto.VorgangAnhaengenAnfrage;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.Optional;
import java.util.Set;

import static de.thi.pflegebackoffice.team1.akte.service.AkteSuche.leer;
import static de.thi.pflegebackoffice.team1.akte.service.AkteSuche.oderLeer;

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

    /** Zuletzt geschlossener Vorgang zum selben Bezug und Haushalt, geschlossen wegen des fehlenden Nachweises. */
    @Transactional
    public GeschlossenerVorgangAntwort geschlossenenVorgangSuchen(String dokumentId, GeschlossenerVorgangAnfrage a) {
        if (leer(a.bezugVorgangId()) || leer(a.pflegehaushaltId())) {
            return new GeschlossenerVorgangAntwort(false, "", "", "");
        }
        return Vorgang.<Vorgang>find("bezugVorgangId = ?1 and geschlossenAm is not null order by geschlossenAm desc",
                        a.bezugVorgangId())
                .firstResultOptional()
                .filter(v -> NACHWEIS_GRUENDE.contains(v.abschlussgrund))
                .filter(v -> v.pflegehaushalt.pflegehaushaltId.equals(a.pflegehaushaltId()))
                .map(v -> new GeschlossenerVorgangAntwort(true, v.vorgangId, v.abschlussgrund,
                        "Der Vorgang " + v.vorgangId + " zum selben Bezug (" + a.bezugVorgangId()
                                + ") ist bereits geschlossen ("
                                + ("NACHWEIS_NICHT_PASSEND".equals(v.abschlussgrund)
                                        ? "nachgereichte Unterlagen nicht passend" : "Nachweis nicht beschaffbar")
                                + "). Jetzt ist der Nachweis " + dokumentId + " eingegangen und in der Akte abgelegt."
                                + " Bitte pruefen, ob die Rechnung wieder aufgenommen oder neu eingereicht wird."))
                .orElse(new GeschlossenerVorgangAntwort(false, "", "", ""));
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
