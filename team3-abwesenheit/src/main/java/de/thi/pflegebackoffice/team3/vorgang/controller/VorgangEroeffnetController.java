/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Jackson085
 * Hauptautor: @Jackson085 mit Co-Autor Claude Code (Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team3.vorgang.controller;

import de.thi.pflegebackoffice.shared.nachricht.Ereignis;
import de.thi.pflegebackoffice.team3.vorgang.dto.EmpfangAntwort;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.util.Map;
import org.jboss.logging.Logger;

/** PLATZHALTER bis Team 3 (Geplante Abwesenheit) liefert: nimmt VORGANG_EROEFFNET von Team 1 synchron an. */
@Path("/api/v1/team3/vorgaenge")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class VorgangEroeffnetController {

    private static final Logger LOG = Logger.getLogger(VorgangEroeffnetController.class);

    @POST
    @Path("/eroeffnet")
    public EmpfangAntwort eroeffnet(Ereignis<Map<String, Object>> ereignis) {
        LOG.infof("Team 3 (Platzhalter): %s fuer Vorgang %s", ereignis.ereignistyp(), ereignis.vorgangId());
        return new EmpfangAntwort(true);
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
