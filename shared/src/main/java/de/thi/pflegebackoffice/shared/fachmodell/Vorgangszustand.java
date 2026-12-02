/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude, Anthropic)
 * Eigener Code (@Johannes-01): Enum-Werte, markiert mit EIGENER CODE
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.shared.fachmodell;

import java.util.EnumSet;
import java.util.Set;

/** In welchem Zustand ein Vorgang gerade ist. Gleich fuer alle Teams. */
public enum Vorgangszustand implements BpmnWert {
    // EIGENER CODE START (@Johannes-01)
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
    // EIGENER CODE ENDE (@Johannes-01)

    private static final Set<Vorgangszustand> ENDZUSTAENDE =
            EnumSet.of(ERFOLGREICH_ABGESCHLOSSEN, ERFOLGLOS_ABGESCHLOSSEN, UEBERGEBEN, ABGEBROCHEN);

    /** Aus einem Endzustand gibt es keinen Wechsel mehr. */
    public boolean istEndzustand() {
        return ENDZUSTAENDE.contains(this);
    }

    public static Vorgangszustand vonWert(String wert) {
        return BpmnWert.vonWert(Vorgangszustand.class, wert);
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
