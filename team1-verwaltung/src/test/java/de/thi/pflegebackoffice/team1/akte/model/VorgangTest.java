/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude, Anthropic)
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.akte.model;

import de.thi.pflegebackoffice.shared.fachmodell.Vorgangszustand;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class VorgangTest {

    @Test
    void neuerVorgangStartetMitNeu() {
        assertEquals(Vorgangszustand.NEU, new Vorgang().zustand);
    }

    @Test
    void wechselInEndzustandSetztGeschlossenAm() {
        Vorgang v = new Vorgang();
        v.zustandSetzen(Vorgangszustand.IN_BEARBEITUNG);
        assertNull(v.geschlossenAm);
        v.zustandSetzen(Vorgangszustand.ERFOLGREICH_ABGESCHLOSSEN);
        assertNotNull(v.geschlossenAm);
    }

    @Test
    void ausEndzustandKeinWechselMehr() {
        Vorgang v = new Vorgang();
        v.zustandSetzen(Vorgangszustand.ABGEBROCHEN);
        assertThrows(IllegalStateException.class, () -> v.zustandSetzen(Vorgangszustand.IN_BEARBEITUNG));
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
