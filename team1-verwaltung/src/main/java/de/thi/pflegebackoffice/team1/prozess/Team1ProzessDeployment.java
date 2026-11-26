/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: Hendran Rajvela Manimaran
 * Hauptautor: Hendran Rajvela Manimaran und Claude Code Anthropic
 */
package de.thi.pflegebackoffice.team1.prozess;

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
            .addClasspathResource("bpmn/T1_RechnungErstattung.bpmn")
            .addClasspathResource("bpmn/T1_AbschlussgrundKundentext.dmn")
            .addClasspathResource("bpmn/T1_AufAntwortWarten.bpmn")
            .addClasspathResource("bpmn/T1_DokumentdatenErkennen.bpmn")
            .addClasspathResource("bpmn/T1_DokumentZuordnen.bpmn")
            .addClasspathResource("bpmn/T1_EinreichungVorbereiten.bpmn")
            .addClasspathResource("bpmn/T1_ErgebnisAbgleich.dmn")
            .addClasspathResource("bpmn/T1_ErgebnisAbgleichen.bpmn")
            .addClasspathResource("bpmn/T1_GegenstelleKontaktieren.bpmn")
            .addClasspathResource("bpmn/T1_InformationAnfordern.bpmn")
            .addClasspathResource("bpmn/T1_Kundenentscheidung.bpmn")
            .addClasspathResource("bpmn/T1_KundenInformieren.bpmn")
            .addClasspathResource("bpmn/T1_Nachweisbedarf.dmn")
            .addClasspathResource("bpmn/T1_RueckmeldungVerfolgen.bpmn")
            .addClasspathResource("bpmn/T1_VorgangSchliessen.bpmn")
            .deploy();
    }
}
// EIGENER CODE ENDE (Hendran Rajvela Manimaran)
