/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude, Anthropic)
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.shared.nachricht;

import de.thi.pflegebackoffice.shared.fachmodell.Kennungen;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** JSON -> Objekt -> XML -> Objekt -> JSON fuer den Ereignisrahmen (synthetische Testdaten). */
class EreignisFormateTest {

    @Test
    void neuFuelltPflichtfelder() {
        Ereignis<Map<String, Object>> e = Ereignis.neu(Ereignistyp.VORGANG_EROEFFNET, "team1-verwaltung",
                "PH-0001", "VG-T1-0001", null, Map.of("x", "y"));
        assertTrue(Kennungen.EREIGNIS_MUSTER.matcher(e.ereignisId()).matches(), e.ereignisId());
        assertEquals("1.0", e.schemaVersion());
        assertNotNull(e.zeitpunkt());
        assertNull(e.korrelationsId());
    }

    @Test
    void jsonUndXmlSindUmkehrbar() throws Exception {
        Ereignis<Map<String, Object>> original = Ereignis.neu(Ereignistyp.DOKUMENT_EINGEGANGEN,
                "team1-verwaltung", "PH-0001", "VG-T1-0001", "KO-test", Map.of("dokumentId", "DK-0001"));

        String json = NachrichtenFormate.JSON_MAPPER.writeValueAsString(original);
        assertTrue(json.contains("\"ereignistyp\":\"DOKUMENT_EINGEGANGEN\""), json);
        Ereignis<?> ausJson = NachrichtenFormate.JSON_MAPPER.readValue(json, Ereignis.class);

        String xml = NachrichtenFormate.XML_MAPPER.writeValueAsString(ausJson);
        assertTrue(xml.startsWith("<ereignis>"), xml);
        assertTrue(xml.contains("<dokumentId>DK-0001</dokumentId>"), xml);

        Ereignis<?> ausXml = NachrichtenFormate.XML_MAPPER.readValue(xml, Ereignis.class);
        assertEquals(original.ereignisId(), ausXml.ereignisId());
        assertEquals(original.zeitpunkt(), ausXml.zeitpunkt());
        assertEquals(Ereignistyp.DOKUMENT_EINGEGANGEN, ausXml.ereignistyp());
        assertEquals("DK-0001", ausXml.nutzdatenFeld("dokumentId"));
        assertEquals(json, NachrichtenFormate.JSON_MAPPER.writeValueAsString(ausXml));
        assertFalse(json.contains("vorgangIdPassend"), "Pruefregel darf nicht ins JSON: " + json);
    }

    @Test
    void vorgangIdIstPflichtAusserOhneVorgang() {
        assertTrue(Ereignis.neu(Ereignistyp.VORGANG_GESCHLOSSEN, "team1-verwaltung", "PH-0001",
                "VG-T1-0001", null, Map.of()).isVorgangIdPassend());
        assertFalse(Ereignis.neu(Ereignistyp.RECHNUNG_ODER_NACHWEIS_UEBERGEBEN, "team3-abwesenheit",
                "PH-0001", null, null, Map.of()).isVorgangIdPassend());
        assertFalse(Ereignis.neu(Ereignistyp.VORGANG_GESCHLOSSEN, "team1-verwaltung", "PH-0001",
                " ", null, Map.of()).isVorgangIdPassend());
        assertTrue(Ereignis.neu(Ereignistyp.DOKUMENT_EINGEGANGEN, "team1-verwaltung", "PH-0001",
                null, null, Map.of("dokumentId", "DK-0001")).isVorgangIdPassend());
        assertTrue(Ereignis.neu(Ereignistyp.DOKUMENTENZUORDNUNG_GEMELDET, "team1-verwaltung", "PH-0001",
                null, null, Map.of("dokumentId", "DK-0001")).isVorgangIdPassend());
        assertTrue(Ereignis.neu(Ereignistyp.UNTERLAGEN_NICHT_VORHANDEN, "kundenportal", "PH-0001",
                null, null, Map.of("dokumentId", "DK-0001")).isVorgangIdPassend());
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
