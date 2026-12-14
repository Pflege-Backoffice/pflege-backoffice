/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude, Anthropic)
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.akte.model;

import de.thi.pflegebackoffice.shared.fachmodell.Vorgangszustand;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ErgebnisTest {

    @Test
    void zwischenzustandIstKeinErgebnis() {
        Ergebnis e = new Ergebnis();
        e.endzustand = Vorgangszustand.WARTET_AUF_KUNDE;
        assertThrows(IllegalStateException.class, e::endzustandPruefen);
    }

    @Test
    void ergebnisOhneEndzustandWirdAbgewiesen() {
        Ergebnis e = new Ergebnis();
        assertThrows(IllegalStateException.class, e::endzustandPruefen);
    }

    @Test
    void gueltigerEndzustandIstErlaubt() {
        Ergebnis e = new Ergebnis();
        e.endzustand = Vorgangszustand.ERFOLGLOS_ABGESCHLOSSEN;
        assertDoesNotThrow(e::endzustandPruefen);
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
