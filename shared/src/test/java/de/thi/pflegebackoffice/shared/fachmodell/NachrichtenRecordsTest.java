/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude, Anthropic)
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.shared.fachmodell;

import com.fasterxml.jackson.core.type.TypeReference;
import de.thi.pflegebackoffice.shared.nachricht.Ereignis;
import de.thi.pflegebackoffice.shared.nachricht.Ereignistyp;
import de.thi.pflegebackoffice.shared.nachricht.NachrichtenFormate;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Typisierte Nutzdaten im Ereignisrahmen ueberleben JSON und XML (synthetische Testdaten). */
class NachrichtenRecordsTest {

    @Test
    void dokumentUebergabeAlsJsonUndXml() throws Exception {
        Ereignis<DokumentUebergabe> original = Ereignis.neu(Ereignistyp.RECHNUNG_ODER_NACHWEIS_UEBERGEBEN,
                // korrelationsId gesetzt: leere XML-Elemente werden beim Einlesen zu "" statt null
                // vorgangId = Vorgang des Senders (Team 3), bezugVorgangId = Vorgang bei Team 1
                "team3-abwesenheit", "PH-0001", "VG-T3-0042", Kennungen.neueKorrelationsId(),
                new DokumentUebergabe("DK-0001", "PH-0001", Herkunft.TEAM3, Dokumentart.NACHWEIS,
                        "Liefernachweis", "VG-T1-0001", "VG-T3-0042", "liefernachweis.pdf"));

        String json = NachrichtenFormate.JSON_MAPPER.writeValueAsString(original);
        assertTrue(json.contains("\"herkunft\":\"TEAM3\""), json);
        assertEquals(original, NachrichtenFormate.JSON_MAPPER.readValue(json,
                new TypeReference<Ereignis<DokumentUebergabe>>() { }));

        String xml = NachrichtenFormate.XML_MAPPER.writeValueAsString(original);
        assertTrue(xml.startsWith("<ereignis>"), xml);
        assertEquals(original, NachrichtenFormate.XML_MAPPER.readValue(xml,
                new TypeReference<Ereignis<DokumentUebergabe>>() { }));
    }

    @Test
    void abschlussinformationAlsJson() throws Exception {
        Abschlussinformation original = new Abschlussinformation(Vorgangszustand.ERFOLGREICH_ABGESCHLOSSEN,
                "ERSTATTET", "Die Pflegekasse hat 123,45 EUR erstattet.", "VG-T3-0042",
                Instant.parse("2026-12-01T10:00:00Z"));
        String json = NachrichtenFormate.JSON_MAPPER.writeValueAsString(original);
        assertEquals(original, NachrichtenFormate.JSON_MAPPER.readValue(json, Abschlussinformation.class));
    }

    @Test
    void uebersichtEintragAlsJson() throws Exception {
        VorgangsuebersichtEintrag original = new VorgangsuebersichtEintrag("VG-T1-0001", "PH-0001",
                Prozessbereich.TEAM1_ERSTATTUNG, "Erstattung Verhinderungspflege",
                Vorgangszustand.WARTET_AUF_KUNDE, "Rechnung freigeben", "Pflegeperson",
                Instant.parse("2026-12-08T00:00:00Z"), null, Instant.parse("2026-12-01T10:00:00Z"));
        String json = NachrichtenFormate.JSON_MAPPER.writeValueAsString(original);
        assertEquals(original, NachrichtenFormate.JSON_MAPPER.readValue(json, VorgangsuebersichtEintrag.class));
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
