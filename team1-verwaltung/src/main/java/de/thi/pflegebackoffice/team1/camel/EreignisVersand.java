/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.camel;

import com.fasterxml.jackson.core.JsonProcessingException;
import de.thi.pflegebackoffice.shared.nachricht.Ereignis;
import de.thi.pflegebackoffice.shared.nachricht.NachrichtenFormate;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.apache.camel.ProducerTemplate;

/** Schickt Ereignisse von Team 1 als JSON per JMS (ueber Camel). */
@ApplicationScoped
public class EreignisVersand {

    @Inject
    ProducerTemplate producer;

    public void senden(String ziel, Ereignis<?> ereignis) {
        try {
            producer.sendBody(ziel, NachrichtenFormate.JSON_MAPPER.writeValueAsString(ereignis));
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Ereignis nicht als JSON darstellbar: " + ereignis.ereignisId(), e);
        }
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
