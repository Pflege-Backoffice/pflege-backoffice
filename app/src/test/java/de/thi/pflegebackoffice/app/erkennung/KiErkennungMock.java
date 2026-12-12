/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Jackson085
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.app.erkennung;

import de.thi.pflegebackoffice.team1.erkennung.dto.Erkennungsauftrag;
import de.thi.pflegebackoffice.team1.erkennung.dto.Erkennungsergebnis;
import de.thi.pflegebackoffice.team1.erkennung.service.KiErkennung;
import io.quarkus.test.Mock;
import jakarta.enterprise.context.ApplicationScoped;

/** Ersetzt in allen Tests den KI-Dienst: feste Testdaten, ohne Ollama. */
@Mock
@ApplicationScoped
public class KiErkennungMock extends KiErkennung {

    @Override
    public Erkennungsergebnis erkennen(Erkennungsauftrag auftrag) {
        return new Erkennungsergebnis(auftrag.dokumentId(), "VORSCHLAG", "Pflegedienst Sonnenschein GmbH",
                "2026-11-28", 12450L, "11/2026", "rechnung", "", "entlastungsleistung", false,
                "Testdaten des Erkennungs-Mocks (keine echte Texterkennung).");
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
