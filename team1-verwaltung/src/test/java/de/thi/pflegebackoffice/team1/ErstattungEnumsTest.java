/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude, Anthropic)
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1;

import de.thi.pflegebackoffice.team1.abgleich.model.Abgleichstatus;
import de.thi.pflegebackoffice.team1.abgleich.model.Ergebnisart;
import de.thi.pflegebackoffice.team1.akte.model.Leistungsart;
import de.thi.pflegebackoffice.team1.einreichung.model.Antworttyp;
import de.thi.pflegebackoffice.team1.einreichung.model.Freigabeergebnis;
import de.thi.pflegebackoffice.team1.einreichung.model.Rueckmeldungsfolge;
import de.thi.pflegebackoffice.team1.einreichung.model.Uebermittlungsweg;
import de.thi.pflegebackoffice.team1.einreichung.model.Versandstatus;
import de.thi.pflegebackoffice.team1.nachweis.model.Nachweisquelle;
import de.thi.pflegebackoffice.team1.nachweis.model.Nachweisstatus;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Alle Werte aus den BPMN-Formularen von Team 1 lassen sich umwandeln. */
class ErstattungEnumsTest {

    @Test
    void leistungsart() {
        for (String w : List.of("ENTLASTUNGSLEISTUNG", "VERHINDERUNGSPFLEGE", "PFLEGEHILFSMITTEL", "SONSTIGE")) {
            assertEquals(w, Leistungsart.vonWert(w).wert());
        }
    }

    @Test
    void ergebnisart() {
        for (String w : List.of("ERSTATTUNG", "TEILERSTATTUNG", "ABLEHNUNG", "SONSTIGES")) {
            assertEquals(w, Ergebnisart.vonWert(w).wert());
        }
    }

    @Test
    void uebermittlungsweg() {
        assertEquals(Uebermittlungsweg.SIMULIERT_JMS, Uebermittlungsweg.vonWert("SIMULIERT_JMS"));
        assertEquals(Uebermittlungsweg.MANUELL, Uebermittlungsweg.vonWert("MANUELL"));
    }

    @Test
    void freigabeergebnis() {
        for (String w : List.of("FREIGEGEBEN", "AENDERUNG", "ABGELEHNT", "NICHT_BERECHTIGT", "KEINE_ENTSCHEIDUNG")) {
            assertEquals(w, Freigabeergebnis.vonWert(w).wert());
        }
    }

    @Test
    void wertGleichName() {
        assertEquals(Antworttyp.RUECKFRAGE, Antworttyp.vonWert("RUECKFRAGE"));
        assertEquals(Abgleichstatus.KEIN_ERGEBNIS, Abgleichstatus.vonWert("KEIN_ERGEBNIS"));
        assertEquals(Nachweisstatus.NICHT_BESCHAFFBAR, Nachweisstatus.vonWert("NICHT_BESCHAFFBAR"));
        assertEquals(Nachweisquelle.NACHGEREICHT, Nachweisquelle.vonWert("NACHGEREICHT"));
        assertEquals(Versandstatus.VERSANDT, Versandstatus.vonWert("VERSANDT"));
        assertEquals(Rueckmeldungsfolge.UEBERGEBEN, Rueckmeldungsfolge.vonWert("UEBERGEBEN"));
        assertEquals(Rueckmeldungsfolge.NACHREICHEN, Rueckmeldungsfolge.vonWert("NACHREICHEN"));
        assertEquals(Versandstatus.FEHLGESCHLAGEN, Versandstatus.vonWert("FEHLGESCHLAGEN"));
    }

    @Test
    void unbekannterWertWirdAbgewiesen() {
        assertThrows(IllegalArgumentException.class, () -> Leistungsart.vonWert("verhinderungspflege"));
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
