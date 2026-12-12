/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: Hendran Rajvela Manimaran
 * Hauptautor: Hendran Rajvela Manimaran und Claude Code Anthropic
 * Geaendert: @Johannes-01 (KI-generiert, Claude Code) – Dateiliste an die neuen Modelle angepasst
 * Geaendert: @Jackson085 (KI-generiert, Claude Code) – Paket nach Schichten aufgeteilt, Vorgangsmodelle ergaenzt
 */
package de.thi.pflegebackoffice.team1.prozess.config;

// KI-GENERIERT START (Claude Code, Anthropic)
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import org.cibseven.bpm.engine.RepositoryService;
import org.cibseven.bpm.quarkus.engine.extension.event.CamundaEngineStartupEvent;
// KI-GENERIERT ENDE (Claude Code, Anthropic)

// EIGENER CODE START (Hendran Rajvela Manimaran)
@ApplicationScoped
public class Team1ProzessDeployment {

    void beimEngineStart(@Observes CamundaEngineStartupEvent ereignis, RepositoryService repositoryService) {
        repositoryService.createDeployment()
            .name("team1-verwaltung")
            .enableDuplicateFiltering(true)
            // KI-GENERIERT START (Claude Code, Anthropic) – @Johannes-01: Modelle des Dokumenteingangs.
            .addClasspathResource("bpmn/T1_Dokumenteingang.bpmn")
            .addClasspathResource("bpmn/T1_DokumentdatenErkennen.bpmn")
            .addClasspathResource("bpmn/T1_DokumentZuordnen.bpmn")
            .addClasspathResource("bpmn/T1_InformationAnfordern.bpmn")
            .addClasspathResource("bpmn/T1_Nachrichtenrouting.dmn")
            .addClasspathResource("bpmn/T1_AbschlussgrundKundentext.dmn")
            // KI-GENERIERT ENDE (Claude Code, Anthropic)
            // KI-GENERIERT START (Claude Code, Anthropic) – @Jackson085: Vorgangsmodelle aus dem DPE-Repo (noch simuliert).
            .addClasspathResource("bpmn/T1_RechnungErstattung.bpmn")
            .addClasspathResource("bpmn/T1_NachweisePruefen.bpmn")
            .addClasspathResource("bpmn/T1_EinreichungFreigeben.bpmn")
            .addClasspathResource("bpmn/T1_Kundenentscheidung.bpmn")
            .addClasspathResource("bpmn/T1_GegenstelleKontaktieren.bpmn")
            .addClasspathResource("bpmn/T1_RueckmeldungAuswerten.bpmn")
            .addClasspathResource("bpmn/T1_AufAntwortWarten.bpmn")
            .addClasspathResource("bpmn/T1_ErgebnisAbgleichen.bpmn")
            .addClasspathResource("bpmn/T1_VorgangSchliessen.bpmn")
            .addClasspathResource("bpmn/T1_Nachweisbedarf.dmn")
            .addClasspathResource("bpmn/T1_ErgebnisAbgleich.dmn")
            // KI-GENERIERT ENDE (Claude Code, Anthropic)
            .deploy();
    }
}
// EIGENER CODE ENDE (Hendran Rajvela Manimaran)
