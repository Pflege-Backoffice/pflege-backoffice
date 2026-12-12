/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – aus eingang/EingangRessource herausgeloest
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.team1.prozess.controller;

import de.thi.pflegebackoffice.team1.prozess.dto.EskalationAnfrage;
import de.thi.pflegebackoffice.team1.prozess.dto.EskalationAntwort;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.cibseven.bpm.engine.TaskService;
import org.cibseven.bpm.engine.task.Task;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

/** Benutzeraufgaben der Engine, aufgerufen aus den Fristen der BPMN-Modelle (HTTP-Connector, E-008). */
@Path("/api/v1/team1/aufgaben")
@Tag(name = "Team 1 - Aufgaben (vom BPMN aufgerufen)")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AufgabenController {

    @Inject
    TaskService taskService;

    @POST
    @Path("/eskalation")
    @Operation(summary = "Ueberfaellige Benutzeraufgabe an eine weitere Gruppe geben und hoeher priorisieren")
    public EskalationAntwort eskalieren(EskalationAnfrage anfrage) {
        Task aufgabe = taskService.createTaskQuery()
                .processInstanceId(anfrage.prozessinstanzId())
                .taskDefinitionKey(anfrage.aufgabe())
                .singleResult();
        if (aufgabe == null) {
            return new EskalationAntwort(false);
        }
        taskService.addCandidateGroup(aufgabe.getId(), anfrage.gruppe());
        if (anfrage.prioritaet() != null) {
            taskService.setPriority(aufgabe.getId(), anfrage.prioritaet());
        }
        return new EskalationAntwort(true);
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
