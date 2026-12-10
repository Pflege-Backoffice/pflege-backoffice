/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.app.engine;

import org.cibseven.bpm.engine.cdi.impl.util.BeanManagerLookup;
import org.cibseven.bpm.engine.cdi.impl.util.ProgrammaticBeanLookup;
import org.cibseven.bpm.impl.juel.jakarta.el.ELContext;
import org.cibseven.bpm.impl.juel.jakarta.el.ELResolver;

import java.beans.FeatureDescriptor;
import java.util.Collections;
import java.util.Iterator;

/**
 * Loest in BPMN-Ausdruecken nur Namen von CDI-Beans auf, z. B. {@code ${team1Api}} oder
 * {@code ${anfrageSendenDelegate}}. Alles andere (Methodenaufrufe, Eigenschaften) laesst er unbearbeitet,
 * damit es der naechste Resolver der Kette erledigt. Grund siehe {@link PflegeEngineKonfiguration}.
 */
public class BeanNamenElResolver extends ELResolver {

    @Override
    public Object getValue(ELContext context, Object base, Object property) {
        if (base != null || property == null) {
            return null;
        }
        Object bean = ProgrammaticBeanLookup.lookup(property.toString(), BeanManagerLookup.getBeanManager());
        if (bean != null) {
            context.setPropertyResolved(true);
        }
        return bean;
    }

    @Override
    public Class<?> getType(ELContext context, Object base, Object property) {
        return null;
    }

    @Override
    public void setValue(ELContext context, Object base, Object property, Object value) {
        // Beans werden nicht ueberschrieben.
    }

    @Override
    public boolean isReadOnly(ELContext context, Object base, Object property) {
        return true;
    }

    @Override
    public Iterator<FeatureDescriptor> getFeatureDescriptors(ELContext context, Object base) {
        return Collections.emptyIterator();
    }

    @Override
    public Class<?> getCommonPropertyType(ELContext context, Object base) {
        return Object.class;
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
