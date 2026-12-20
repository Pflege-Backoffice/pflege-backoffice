/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @irinalozovskaya
 * Hauptautor: KI-generiert (Claude, Anthropic)
 */
// KI-GENERIERT START (Claude, Anthropic)
package de.thi.pflegebackoffice.team1.backoffice.service;

import de.thi.pflegebackoffice.shared.fehler.FachlicherFehler;
import de.thi.pflegebackoffice.team1.backoffice.dto.AbschlussAnfrage;
import de.thi.pflegebackoffice.team1.backoffice.dto.AufgabeAuswahl;
import de.thi.pflegebackoffice.team1.backoffice.dto.AufgabeDetail;
import de.thi.pflegebackoffice.team1.backoffice.dto.AufgabeFeld;
import de.thi.pflegebackoffice.team1.backoffice.dto.AufgabeKurz;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.cibseven.bpm.engine.FormService;
import org.cibseven.bpm.engine.TaskService;
import org.cibseven.bpm.engine.form.FormField;
import org.cibseven.bpm.engine.form.FormFieldValidationConstraint;
import org.cibseven.bpm.engine.task.IdentityLink;
import org.cibseven.bpm.engine.task.IdentityLinkType;
import org.cibseven.bpm.engine.task.Task;

/**
 * Benutzeraufgaben fuer den Sachbearbeiter: Liste, Formular, Uebernahme und Abschluss.
 * Die Felder kommen aus den Formularen der BPMN-Modelle; gespeichert wird ueber die Engine.
 */
@ApplicationScoped
public class AufgabenService {

    @Inject
    TaskService taskService;

    @Inject
    FormService formService;

    /** Offene Aufgaben, aelteste Faelligkeit und hoechste Prioritaet zuerst. */
    public List<AufgabeKurz> offene() {
        return taskService.createTaskQuery().active().list().stream()
                .map(this::kurz)
                .sorted(Comparator.comparingInt(AufgabeKurz::prioritaet).reversed()
                        .thenComparing(AufgabeKurz::erstelltAm))
                .toList();
    }

    /** Offene Aufgaben eines Vorgangs. */
    public List<AufgabeKurz> offeneZuVorgang(String vorgangId) {
        return offene().stream().filter(a -> vorgangId.equals(a.vorgangId())).toList();
    }

    public AufgabeDetail detail(String aufgabeId) {
        Task t = aufgabe(aufgabeId);
        List<AufgabeFeld> felder = new ArrayList<>();
        for (FormField f : formService.getTaskFormData(aufgabeId).getFormFields()) {
            felder.add(feld(f));
        }
        return new AufgabeDetail(kurz(t), felder, null);
    }

    public void uebernehmen(String aufgabeId, String bearbeiter) {
        Task t = aufgabe(aufgabeId);
        if (t.getAssignee() != null && !t.getAssignee().equals(bearbeiter)) {
            throw FachlicherFehler.konflikt("Aufgabe wird bereits von " + t.getAssignee() + " bearbeitet.");
        }
        taskService.setAssignee(aufgabeId, bearbeiter);
    }

    public void freigeben(String aufgabeId) {
        aufgabe(aufgabeId);
        taskService.setAssignee(aufgabeId, null);
    }

    /** Schliesst die Aufgabe mit den Eingaben ab; Pflichtfelder prueft die Engine. */
    @Transactional
    public void abschliessen(String aufgabeId, AbschlussAnfrage anfrage) {
        aufgabe(aufgabeId);
        Map<String, Object> werte = new HashMap<>();
        if (anfrage != null && anfrage.werte() != null) {
            anfrage.werte().forEach((k, v) -> {
                if (v != null && !(v instanceof String s && s.isBlank())) {
                    werte.put(k, v);
                }
            });
        }
        // Nur Felder des Formulars zulassen, schreibgeschuetzte nie uebernehmen.
        Map<String, FormField> erlaubt = new HashMap<>();
        for (FormField f : formService.getTaskFormData(aufgabeId).getFormFields()) {
            erlaubt.put(f.getId(), f);
        }
        werte.keySet().removeIf(k -> !erlaubt.containsKey(k) || nurLesen(erlaubt.get(k)));
        try {
            formService.submitTaskForm(aufgabeId, werte);
        } catch (org.cibseven.bpm.engine.ProcessEngineException e) {
            // u. a. nicht erfuellte Pflichtfelder oder falsche Typen (z. B. Text in einem Zahlenfeld)
            throw new FachlicherFehler(400, "EINGABE_UNGUELTIG", "Eingabe ungueltig", e.getMessage());
        }
    }

    private Task aufgabe(String aufgabeId) {
        Task t = taskService.createTaskQuery().taskId(aufgabeId).singleResult();
        if (t == null) {
            throw FachlicherFehler.nichtGefunden("Aufgabe " + aufgabeId + " nicht gefunden.");
        }
        return t;
    }

    private AufgabeKurz kurz(Task t) {
        Map<String, Object> v = taskService.getVariables(t.getId());
        String gruppe = taskService.getIdentityLinksForTask(t.getId()).stream()
                .filter(l -> IdentityLinkType.CANDIDATE.equals(l.getType()) && l.getGroupId() != null)
                .map(IdentityLink::getGroupId)
                .findFirst().orElse(null);
        return new AufgabeKurz(t.getId(), t.getTaskDefinitionKey(), t.getName(), t.getAssignee(), gruppe,
                t.getPriority(), t.getCreateTime() == null ? Instant.now() : t.getCreateTime().toInstant(),
                t.getDueDate() == null ? null : t.getDueDate().toInstant(),
                text(v.get("vorgangId")), text(v.get("dokumentId")));
    }

    private static AufgabeFeld feld(FormField f) {
        String typ = f.getTypeName();
        List<AufgabeAuswahl> auswahl = null;
        if ("enum".equals(typ) && f.getType().getInformation("values") instanceof Map<?, ?> m) {
            auswahl = m.entrySet().stream()
                    .map(e -> new AufgabeAuswahl(String.valueOf(e.getKey()), String.valueOf(e.getValue())))
                    .toList();
        }
        boolean pflicht = f.getValidationConstraints().stream()
                .map(FormFieldValidationConstraint::getName).anyMatch("required"::equals);
        Object wert = f.getValue() == null ? null : f.getValue().getValue();
        return new AufgabeFeld(f.getId(), f.getLabel(), typ, pflicht, nurLesen(f), wert, auswahl);
    }

    private static boolean nurLesen(FormField f) {
        return f.getValidationConstraints().stream()
                .map(FormFieldValidationConstraint::getName).anyMatch("readonly"::equals);
    }

    private static String text(Object o) {
        return o == null ? null : o.toString();
    }
}
// KI-GENERIERT ENDE (Claude, Anthropic)
