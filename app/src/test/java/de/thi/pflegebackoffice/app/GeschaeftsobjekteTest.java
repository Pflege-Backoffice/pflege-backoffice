/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude, Anthropic)
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.app;

import de.thi.pflegebackoffice.shared.fachmodell.Abschlussinformation;
import de.thi.pflegebackoffice.shared.fachmodell.Dokumentart;
import de.thi.pflegebackoffice.shared.fachmodell.Herkunft;
import de.thi.pflegebackoffice.shared.fachmodell.Kennungen;
import de.thi.pflegebackoffice.shared.fachmodell.Personenrolle;
import de.thi.pflegebackoffice.shared.fachmodell.Prozessbereich;
import de.thi.pflegebackoffice.shared.fachmodell.Vorgangszustand;
import de.thi.pflegebackoffice.shared.fachmodell.Zuordnungsstatus;
import de.thi.pflegebackoffice.shared.nachricht.Ereignis;
import de.thi.pflegebackoffice.shared.nachricht.Ereignistyp;
import de.thi.pflegebackoffice.team1.akte.model.Dokument;
import de.thi.pflegebackoffice.team1.akte.model.Ereignisprotokoll;
import de.thi.pflegebackoffice.team1.akte.model.Ergebnis;
import de.thi.pflegebackoffice.team1.akte.service.KennungsService;
import de.thi.pflegebackoffice.team1.akte.model.Pflegehaushalt;
import de.thi.pflegebackoffice.team1.akte.model.Prozessinstanz;
import de.thi.pflegebackoffice.team1.akte.model.Vorgang;
import de.thi.pflegebackoffice.team1.erstattung.model.Abgleichstatus;
import de.thi.pflegebackoffice.team1.erstattung.model.Antworttyp;
import de.thi.pflegebackoffice.team1.erstattung.model.Einreichung;
import de.thi.pflegebackoffice.team1.erstattung.model.Ergebnisabgleich;
import de.thi.pflegebackoffice.team1.erstattung.model.Ergebnisart;
import de.thi.pflegebackoffice.team1.erstattung.model.Freigabeergebnis;
import de.thi.pflegebackoffice.team1.erstattung.model.Leistungsart;
import de.thi.pflegebackoffice.team1.erstattung.model.Nachweisbedarf;
import de.thi.pflegebackoffice.team1.erstattung.model.Nachweisquelle;
import de.thi.pflegebackoffice.team1.erstattung.model.Nachweisstatus;
import de.thi.pflegebackoffice.team1.erstattung.model.Rueckmeldung;
import de.thi.pflegebackoffice.team1.erstattung.model.Rueckmeldungsfolge;
import de.thi.pflegebackoffice.team1.erstattung.model.Uebermittlungsweg;
import de.thi.pflegebackoffice.team1.erstattung.model.Versandstatus;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Prueft, dass Hibernate die Tabellen akte_* und t1_* anlegt und die Leitgeschichte
 * (Haushalt -> Vorgang -> Dokument -> Nachweisbedarf -> Einreichung -> Rueckmeldung -> Ergebnis)
 * speicherbar ist. Nur synthetische Testdaten (Testhaushalt aus Integrationspaket 8.1).
 */
@QuarkusTest
class GeschaeftsobjekteTest {

    @Inject
    KennungsService kennungen;

    @Test
    void leitgeschichte_wirdGespeichertUndWiederGelesen() {
        String vorgangId = QuarkusTransaction.requiringNew().call(this::leitgeschichteAnlegen);

        QuarkusTransaction.requiringNew().run(() -> {
            Vorgang v = Vorgang.findeMitKennung(vorgangId).orElseThrow();
            assertEquals(Vorgangszustand.ERFOLGREICH_ABGESCHLOSSEN, v.zustand);
            assertNotNull(v.geschlossenAm);
            assertEquals("VG-T3-0042", v.bezugVorgangId);
            assertTrue(Kennungen.PFLEGEHAUSHALT_MUSTER.matcher(v.pflegehaushalt.pflegehaushaltId).matches());
            assertEquals(2, v.pflegehaushalt.personen.size());

            assertEquals(1, Prozessinstanz.anzahlFuer(v));

            List<Nachweisbedarf> bedarfe = Nachweisbedarf.fuerVorgang(v);
            assertEquals(1, bedarfe.size());
            assertEquals(Nachweisstatus.VORHANDEN, bedarfe.get(0).status);
            assertEquals(Leistungsart.VERHINDERUNGSPFLEGE, bedarfe.get(0).leistungsart);
            assertEquals(Dokumentart.NACHWEIS, bedarfe.get(0).nachweisDokument.dokumentart);

            List<Einreichung> runden = Einreichung.fuerVorgang(v);
            assertEquals(2, runden.size());
            assertEquals(1, runden.get(0).anlagen.size());
            assertEquals(2, runden.get(1).anlagen.size());
            assertEquals(Rueckmeldungsfolge.NACHREICHEN, Rueckmeldung.fuerEinreichung(runden.get(0)).get(0).folge);
            assertEquals(Rueckmeldungsfolge.ERGEBNIS, Rueckmeldung.fuerEinreichung(runden.get(1)).get(0).folge);

            Ergebnis ergebnis = Ergebnis.fuerVorgang(v).orElseThrow();
            assertEquals(Vorgangszustand.ERFOLGREICH_ABGESCHLOSSEN, ergebnis.endzustand);
            assertEquals(Abgleichstatus.ENTSPRICHT,
                    Ergebnisabgleich.fuerVorgang(v).orElseThrow().abgleichStatus);

            List<Ereignisprotokoll> verlauf = Ereignisprotokoll.verlaufFuer(vorgangId);
            assertEquals(1, verlauf.size());
            assertTrue(verlauf.get(0).nutzdatenJson.contains("ERFOLGREICH_ABGESCHLOSSEN"),
                    verlauf.get(0).nutzdatenJson);
        });
    }

    private String leitgeschichteAnlegen() {
        Pflegehaushalt ph = new Pflegehaushalt();
        ph.pflegehaushaltId = kennungen.naechste(Kennungen.PFLEGEHAUSHALT);
        ph.bezeichnung = "Haushalt Bergmann";
        ph.pflegekasse = "Testkasse (synthetisch)";
        ph.personHinzufuegen("Frau Bergmann (synthetisch)", Personenrolle.PFLEGEBEDUERFTIGE_PERSON);
        ph.personHinzufuegen("Herr Bergmann (synthetisch)", Personenrolle.PFLEGEPERSON);
        ph.persist();

        Vorgang v = new Vorgang();
        v.vorgangId = kennungen.naechste(Kennungen.VORGANG_TEAM1);
        v.pflegehaushalt = ph;
        v.prozessbereich = Prozessbereich.TEAM1_ERSTATTUNG;
        v.vorgangsart = "Erstattung Verhinderungspflege";
        v.bezugVorgangId = "VG-T3-0042";
        v.zustandSetzen(Vorgangszustand.IN_BEARBEITUNG);
        v.persist();

        Prozessinstanz pi = new Prozessinstanz();
        pi.prozessinstanzId = Kennungen.prozessinstanzId(v.vorgangId, 1);
        pi.vorgang = v;
        pi.engineInstanzId = "engine-test-1";
        pi.prozessdefinitionKey = "T1_RechnungErstattung";
        pi.persist();

        Dokument rechnung = dokument(ph, v, Dokumentart.RECHNUNG, "Rechnung Ersatzpflege");
        rechnung.daten.betragCent = 12_345L;
        rechnung.daten.leistungsart = "verhinderungspflege";
        rechnung.daten.zeitraum = "01.11.2026-15.11.2026";

        Nachweisbedarf bedarf = new Nachweisbedarf();
        bedarf.vorgang = v;
        bedarf.bezeichnung = "Liefernachweis";
        bedarf.zweck = "Nachweis der erbrachten Ersatzpflege";
        bedarf.leistungsart = Leistungsart.VERHINDERUNGSPFLEGE;
        bedarf.status = Nachweisstatus.ANGEFORDERT;
        bedarf.angefordertAm = Instant.now();
        bedarf.frist = Instant.now().plus(Duration.ofDays(14));
        bedarf.persist();

        Einreichung runde1 = einreichung(v, 1, Set.of(rechnung));
        rueckmeldung(runde1, Antworttyp.RUECKFRAGE, Rueckmeldungsfolge.NACHREICHEN);

        Dokument nachweis = dokument(ph, v, Dokumentart.NACHWEIS, "Liefernachweis");
        bedarf.status = Nachweisstatus.VORHANDEN;
        bedarf.quelle = Nachweisquelle.NACHGEREICHT;
        bedarf.nachweisDokument = nachweis;
        bedarf.erfuelltAm = Instant.now();

        Einreichung runde2 = einreichung(v, 2, Set.of(rechnung, nachweis));
        rueckmeldung(runde2, Antworttyp.BESTAETIGUNG, Rueckmeldungsfolge.ERGEBNIS);

        // Reihenfolge wie im Erstattungsprozess: erst abgleichen, dann den Vorgang schliessen
        Ergebnisabgleich abgleich = new Ergebnisabgleich();
        abgleich.vorgang = v;
        abgleich.erwartetesErgebnis = Ergebnisart.ERSTATTUNG;
        abgleich.erwarteterBetragCent = 12_345L;
        abgleich.tatsaechlichesErgebnis = Ergebnisart.ERSTATTUNG;
        abgleich.betragErstattetCent = 12_345L;
        abgleich.abgleichStatus = Abgleichstatus.ENTSPRICHT;
        abgleich.persist();

        v.zustandSetzen(Vorgangszustand.ERFOLGREICH_ABGESCHLOSSEN);
        v.abschlussgrund = "ERSTATTET";

        Ergebnis ergebnis = new Ergebnis();
        ergebnis.vorgang = v;
        ergebnis.endzustand = Vorgangszustand.ERFOLGREICH_ABGESCHLOSSEN;
        ergebnis.abschlussgrund = "ERSTATTET";
        ergebnis.ergebnisText = "Die Pflegekasse hat 123,45 EUR erstattet.";
        ergebnis.persist();

        Ereignisprotokoll.ausEreignis(Ereignis.neu(Ereignistyp.VORGANG_GESCHLOSSEN, "team1-verwaltung",
                ph.pflegehaushaltId, v.vorgangId, null,
                new Abschlussinformation(Vorgangszustand.ERFOLGREICH_ABGESCHLOSSEN, "ERSTATTET",
                        ergebnis.ergebnisText, v.bezugVorgangId, Instant.now()))).persist();

        return v.vorgangId;
    }

    private Dokument dokument(Pflegehaushalt ph, Vorgang v, Dokumentart art, String bezeichnung) {
        Dokument d = new Dokument();
        d.dokumentId = kennungen.naechste(Kennungen.DOKUMENT);
        d.pflegehaushalt = ph;
        d.vorgang = v;
        d.herkunft = Herkunft.TEAM3;
        d.dokumentart = art;
        d.bezeichnung = bezeichnung;
        d.dateiname = bezeichnung.toLowerCase().replace(' ', '-') + ".pdf";
        d.zuordnungsstatus = Zuordnungsstatus.ZUGEORDNET;
        d.lesbar = true;
        d.persist();
        return d;
    }

    private Einreichung einreichung(Vorgang v, int runde, Set<Dokument> anlagen) {
        Einreichung e = new Einreichung();
        e.vorgang = v;
        e.runde = runde;
        e.gegenstelle = "Testkasse (synthetisch)";
        e.uebermittlungsweg = Uebermittlungsweg.SIMULIERT_JMS;
        e.betragCent = 12_345L;
        e.anlagen.addAll(anlagen);
        e.freigabe = Freigabeergebnis.FREIGEGEBEN;
        e.freigabeAm = Instant.now();
        e.versandStatus = Versandstatus.VERSANDT;
        e.korrelationsId = Kennungen.neueKorrelationsId();
        e.versandtAm = Instant.now();
        e.persist();
        return e;
    }

    private void rueckmeldung(Einreichung e, Antworttyp typ, Rueckmeldungsfolge folge) {
        Rueckmeldung r = new Rueckmeldung();
        r.einreichung = e;
        r.antwortTyp = typ;
        r.korrelationsId = e.korrelationsId;
        r.folge = folge;
        r.persist();
    }

    @Test
    void dokumenteingang_ohneVorgang_wirdAmDokumentGespeichert() {
        String dokumentId = QuarkusTransaction.requiringNew().call(() -> {
            Dokument d = new Dokument();
            d.dokumentId = kennungen.naechste(Kennungen.DOKUMENT);
            d.herkunft = Herkunft.UPLOAD;
            d.lesbar = false;
            d.zuordnungsstatus = Zuordnungsstatus.UEBERGEBEN;
            d.abschlussgrund = "DOKUMENT_NICHT_LESBAR";
            d.daten.nachweisBeigefuegt = false;
            d.persist();

            Prozessinstanz pi = new Prozessinstanz();
            pi.prozessinstanzId = Kennungen.prozessinstanzIdFuerDokument(d.dokumentId, 1);
            pi.dokument = d;
            pi.prozessdefinitionKey = "T1_Dokumenteingang";
            pi.persist();
            return d.dokumentId;
        });

        QuarkusTransaction.requiringNew().run(() -> {
            Dokument d = Dokument.findeMitKennung(dokumentId).orElseThrow();
            assertEquals(Zuordnungsstatus.UEBERGEBEN, d.zuordnungsstatus);
            assertEquals("DOKUMENT_NICHT_LESBAR", d.abschlussgrund);
            assertEquals(Boolean.FALSE, d.daten.nachweisBeigefuegt);
            assertEquals(1, Prozessinstanz.anzahlFuer(d));
        });
    }

    @Test
    void prozessinstanz_ohneBezug_wirdAbgewiesen() {
        assertThrows(RuntimeException.class, () -> QuarkusTransaction.requiringNew().run(() -> {
            Prozessinstanz pi = new Prozessinstanz();
            pi.prozessinstanzId = "PI-DK-9999-01";
            pi.prozessdefinitionKey = "T1_Dokumenteingang";
            pi.persist();
        }));
    }

    @Test
    void doppelteEreignisId_wirdAbgewiesen() {
        Ereignis<Map<String, String>> e = Ereignis.neu(Ereignistyp.ANTWORT_EINGEGANGEN,
                "backend-simulator", "PH-9999", "VG-T1-9999", Kennungen.neueKorrelationsId(), Map.of("a", "b"));

        QuarkusTransaction.requiringNew().run(() -> Ereignisprotokoll.ausEreignis(e).persist());
        assertTrue(QuarkusTransaction.requiringNew().call(() -> Ereignisprotokoll.istBekannt(e.ereignisId())));

        assertThrows(RuntimeException.class, () ->
                QuarkusTransaction.requiringNew().run(() -> Ereignisprotokoll.ausEreignis(e).persist()));
    }

    @Test
    void ereignisOhneVorgang_wirdProtokolliert() {
        Ereignis<Map<String, String>> e = Ereignis.neu(Ereignistyp.DOKUMENTENZUORDNUNG_GEMELDET,
                "team1-verwaltung", "PH-9999", null, null, Map.of("dokumentId", "DK-9999"));
        assertTrue(e.isVorgangIdPassend());

        QuarkusTransaction.requiringNew().run(() -> Ereignisprotokoll.ausEreignis(e).persist());
        assertTrue(QuarkusTransaction.requiringNew().call(() -> Ereignisprotokoll.istBekannt(e.ereignisId())));
    }

    @Test
    void kennungen_sindFortlaufendUndParallelEindeutig() throws Exception {
        String erste = QuarkusTransaction.requiringNew().call(() -> kennungen.naechste("TEST"));
        String zweite = QuarkusTransaction.requiringNew().call(() -> kennungen.naechste("TEST"));
        assertEquals(Integer.parseInt(erste.substring(5)) + 1, Integer.parseInt(zweite.substring(5)));

        ExecutorService pool = Executors.newFixedThreadPool(8);
        try {
            List<Callable<String>> aufgaben = Collections.nCopies(20,
                    (Callable<String>) () -> QuarkusTransaction.requiringNew().call(() -> kennungen.naechste("PAR")));
            Set<String> ergebnisse = new HashSet<>();
            for (Future<String> f : pool.invokeAll(aufgaben)) {
                ergebnisse.add(f.get());
            }
            assertEquals(20, ergebnisse.size(), ergebnisse.toString());
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void ergebnisOhneEndzustand_wirdNichtGespeichert() {
        String vorgangId = QuarkusTransaction.requiringNew().call(() -> {
            Pflegehaushalt ph = new Pflegehaushalt();
            ph.pflegehaushaltId = kennungen.naechste(Kennungen.PFLEGEHAUSHALT);
            ph.bezeichnung = "Haushalt Bergmann";
            ph.persist();
            Vorgang v = new Vorgang();
            v.vorgangId = kennungen.naechste(Kennungen.VORGANG_TEAM1);
            v.pflegehaushalt = ph;
            v.prozessbereich = Prozessbereich.TEAM1_ERSTATTUNG;
            v.persist();
            return v.vorgangId;
        });

        assertThrows(RuntimeException.class, () -> QuarkusTransaction.requiringNew().run(() -> {
            Ergebnis e = new Ergebnis();
            e.vorgang = Vorgang.findeMitKennung(vorgangId).orElseThrow();
            e.endzustand = Vorgangszustand.WARTET_AUF_KUNDE;
            e.persist();
        }));
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
