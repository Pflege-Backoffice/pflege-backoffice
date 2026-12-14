/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude, Anthropic)
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.shared.fachmodell;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KennungenTest {

    @Test
    void ereignisIdHatPraefixUndUuid() {
        String id = Kennungen.neueEreignisId();
        assertTrue(Kennungen.EREIGNIS_MUSTER.matcher(id).matches(), id);
        assertNotEquals(id, Kennungen.neueEreignisId());
    }

    @Test
    void teamWirdAusVorgangIdGelesen() {
        assertEquals("T2", Kennungen.teamVon("VG-T2-0007").orElseThrow());
        assertEquals("T3", Kennungen.teamVon("VG-T3-0042").orElseThrow());
        assertTrue(Kennungen.teamVon(null).isEmpty());
        assertTrue(Kennungen.teamVon("DK-0001").isEmpty());
        assertTrue(Kennungen.teamVon("VG-T4-0001").isEmpty());
    }

    @Test
    void korrelationsIdHatPraefixUndUuid() {
        assertTrue(Kennungen.KORRELATION_MUSTER.matcher(Kennungen.neueKorrelationsId()).matches());
    }

    @Test
    void prozessinstanzIdWirdAusVorgangIdAbgeleitet() {
        assertEquals("PI-T1-0001-01", Kennungen.prozessinstanzId("VG-T1-0001", 1));
        assertEquals("PI-T3-0042-12", Kennungen.prozessinstanzId("VG-T3-0042", 12));
        assertTrue(Kennungen.PROZESSINSTANZ_MUSTER.matcher(Kennungen.prozessinstanzId("VG-T2-0007", 3)).matches());
        assertThrows(IllegalArgumentException.class, () -> Kennungen.prozessinstanzId("X-1", 1));
    }

    @Test
    void prozessinstanzIdFuerDokumenteingang() {
        assertEquals("PI-DK-0001-01", Kennungen.prozessinstanzIdFuerDokument("DK-0001", 1));
        assertTrue(Kennungen.PROZESSINSTANZ_MUSTER.matcher("PI-DK-0001-01").matches());
        assertThrows(IllegalArgumentException.class, () -> Kennungen.prozessinstanzIdFuerDokument("DK-UNBEKANNT", 1));
    }

    @Test
    void musterErkennenBeispieleAusDemIntegrationspaket() {
        assertTrue(Kennungen.PFLEGEHAUSHALT_MUSTER.matcher("PH-0001").matches());
        assertTrue(Kennungen.VORGANG_MUSTER.matcher("VG-T1-0001").matches());
        assertTrue(Kennungen.VORGANG_MUSTER.matcher("VG-T3-0042").matches());
        assertTrue(Kennungen.DOKUMENT_MUSTER.matcher("DK-0007").matches());
        assertFalse(Kennungen.VORGANG_MUSTER.matcher("V-DEMO-0001").matches());
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
