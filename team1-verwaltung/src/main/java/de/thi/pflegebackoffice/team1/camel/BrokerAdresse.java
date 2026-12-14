/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Jackson085
 * Hauptautor: @Jackson085 mit Co-Autor Claude Code (Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.camel;

import jakarta.inject.Named;
import jakarta.inject.Singleton;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/** REST-Schnittstelle von ActiveMQ fuer Sendeaufgaben: {@code ${team1Broker.url}/<queue>?type=queue}. */
@Singleton
@Named("team1Broker")
public class BrokerAdresse {

    @ConfigProperty(name = "pflege.team1.broker.rest-url")
    String url;

    @ConfigProperty(name = "pflege.team1.broker.benutzer")
    String benutzer;

    @ConfigProperty(name = "pflege.team1.broker.passwort")
    String passwort;

    public String getUrl() {
        return url;
    }

    /** Wert fuer den Header Authorization. */
    public String getAutorisierung() {
        return "Basic " + Base64.getEncoder()
                .encodeToString((benutzer + ":" + passwort).getBytes(StandardCharsets.UTF_8));
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
