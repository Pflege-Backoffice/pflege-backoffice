/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.shared.nachricht;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import org.apache.camel.component.jackson.JacksonDataFormat;
import org.apache.camel.component.jacksonxml.JacksonXMLDataFormat;

/**
 * Einheitliche JSON- und XML-Darstellung des {@link Ereignis}ses, damit alle Teams
 * dasselbe Nachrichtenformat schreiben und lesen. Beim Einlesen werden die Nutzdaten zu einer Map.
 */
public final class NachrichtenFormate {

    /** Zeitstempel als ISO-8601-Text, nicht als Zahl (gilt ebenso fuer den XML-Mapper). */
    public static final ObjectMapper JSON_MAPPER = JsonMapper.builder()
            .addModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .build();

    public static final XmlMapper XML_MAPPER = XmlMapper.builder()
            .addModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .build();

    private NachrichtenFormate() {
    }

    public static JacksonDataFormat ereignisJson() {
        return new JacksonDataFormat(JSON_MAPPER, Ereignis.class);
    }

    public static JacksonXMLDataFormat ereignisXml() {
        return new JacksonXMLDataFormat(XML_MAPPER, Ereignis.class);
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
