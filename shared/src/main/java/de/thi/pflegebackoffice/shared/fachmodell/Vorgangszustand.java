/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: @Johannes-01
 * KI-Code (Claude, Anthropic): Javadoc, Endzustaende, istEndzustand und vonWert, markiert mit KI-GENERIERT
 */
// EIGENER CODE START (@Johannes-01)
package de.thi.pflegebackoffice.shared.fachmodell;

import java.util.EnumSet;
import java.util.Set;

// KI-GENERIERT START (Claude, Anthropic)
/** In welchem Zustand ein Vorgang gerade ist. Gleich fuer alle Teams. */
// KI-GENERIERT ENDE (Claude, Anthropic)
public enum Vorgangszustand implements BpmnWert {
    NEU,
    IN_BEARBEITUNG,
    WARTET_AUF_KUNDE,
    WARTET_AUF_GEGENSTELLE,
    FREIGEGEBEN,
    IN_AUSFUEHRUNG,
    KLAERUNG_ERFORDERLICH,
    ERFOLGREICH_ABGESCHLOSSEN,
    ERFOLGLOS_ABGESCHLOSSEN,
    UEBERGEBEN,
    ABGEBROCHEN;

    // KI-GENERIERT START (Claude, Anthropic)
    private static final Set<Vorgangszustand> ENDZUSTAENDE =
            EnumSet.of(ERFOLGREICH_ABGESCHLOSSEN, ERFOLGLOS_ABGESCHLOSSEN, UEBERGEBEN, ABGEBROCHEN);

    /** Aus einem Endzustand gibt es keinen Wechsel mehr. */
    public boolean istEndzustand() {
        return ENDZUSTAENDE.contains(this);
    }

    public static Vorgangszustand vonWert(String wert) {
        return BpmnWert.vonWert(Vorgangszustand.class, wert);
    }
    // KI-GENERIERT ENDE (Claude, Anthropic)
}
// EIGENER CODE ENDE (@Johannes-01)
