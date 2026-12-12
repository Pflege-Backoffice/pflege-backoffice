/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Jackson085
 * Hauptautor: @Jackson085 mit Co-Autor Claude Code (Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.erkennung.service;

import de.thi.pflegebackoffice.team1.erkennung.dto.Erkennungsauftrag;
import de.thi.pflegebackoffice.team1.erkennung.dto.Erkennungsergebnis;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class KiErkennungTest {

    @Test
    void abgeschalteterDienstAntwortetSofortNichtVerfuegbar() {
        KiErkennung ki = new KiErkennung();
        ki.aktiv = false;
        Erkennungsergebnis e = ki.erkennen(new Erkennungsauftrag("DK-0001"));
        assertEquals("NICHT_VERFUEGBAR", e.erkennungStatus());
        assertNull(e.absender(), "ohne Erkennung keine Dokumentdaten");
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
