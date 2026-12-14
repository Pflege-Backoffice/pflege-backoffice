/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude, Anthropic)
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.shared.fachmodell;

import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Prueft, dass alle Werte aus den BPMN-Formularen in die Enums umgewandelt werden koennen. */
class FachmodellEnumsTest {

    @Test
    void herkunftDecktBpmnWerteAb() {
        for (String w : List.of("Upload", "Erfassung", "Team2", "Team3")) {
            assertEquals(w, Herkunft.vonWert(w).wert());
        }
    }

    @Test
    void dokumentartDecktBpmnWerteAb() {
        assertEquals(Dokumentart.RECHNUNG, Dokumentart.vonWert("rechnung"));
        assertEquals(Dokumentart.NACHWEIS, Dokumentart.vonWert("nachweis"));
    }

    @Test
    void zuordnungsstatusDecktBpmnWerteAb() {
        for (String w : List.of("ZUGEORDNET", "BESTEHENDER_VORGANG", "VERWORFEN", "NICHT_ZUORDENBAR", "UEBERGEBEN")) {
            assertEquals(w, Zuordnungsstatus.vonWert(w).wert());
        }
    }

    @Test
    void wertGleichNameFuerZustandRolleBereich() {
        for (Vorgangszustand z : Vorgangszustand.values()) {
            assertEquals(z, Vorgangszustand.vonWert(z.name()));
        }
        assertEquals(Personenrolle.PFLEGEPERSON, Personenrolle.vonWert("PFLEGEPERSON"));
        assertEquals(Prozessbereich.TEAM3_ABWESENHEIT, Prozessbereich.vonWert("TEAM3_ABWESENHEIT"));
    }

    @Test
    void endzustaendeSindGenauDieVierAusHb72() {
        EnumSet<Vorgangszustand> ende = EnumSet.noneOf(Vorgangszustand.class);
        for (Vorgangszustand z : Vorgangszustand.values()) {
            if (z.istEndzustand()) {
                ende.add(z);
            }
        }
        assertEquals(EnumSet.of(Vorgangszustand.ERFOLGREICH_ABGESCHLOSSEN,
                Vorgangszustand.ERFOLGLOS_ABGESCHLOSSEN, Vorgangszustand.UEBERGEBEN,
                Vorgangszustand.ABGEBROCHEN), ende);
        assertFalse(Vorgangszustand.FREIGEGEBEN.istEndzustand());
    }

    @Test
    void unbekannterWertWirdAbgewiesen() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> Herkunft.vonWert("upload"));
        assertTrue(e.getMessage().contains("Herkunft"), e.getMessage());
        assertThrows(IllegalArgumentException.class, () -> Dokumentart.vonWert(null));
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
