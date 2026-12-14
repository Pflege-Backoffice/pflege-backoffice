/*
 * Pflege-Backoffice MVP – SPDX-License-Identifier: MIT
 * Verantwortlich: @Johannes-01
 * Hauptautor: KI-generiert (Claude Code, Anthropic)
 */
// KI-GENERIERT START (Claude Code, Anthropic)
package de.thi.pflegebackoffice.app.engine;

import jakarta.inject.Singleton;
import org.cibseven.bpm.engine.impl.el.CommandContextFunctions;
import org.cibseven.bpm.engine.impl.el.DateTimeFunctions;
import org.cibseven.bpm.engine.impl.el.JuelExpressionManager;
import org.cibseven.bpm.engine.impl.el.VariableContextElResolver;
import org.cibseven.bpm.engine.impl.el.VariableScopeElResolver;
import org.cibseven.bpm.engine.impl.util.ReflectUtil;
import org.cibseven.bpm.engine.variable.Variables;
import org.cibseven.bpm.impl.juel.jakarta.el.ArrayELResolver;
import org.cibseven.bpm.impl.juel.jakarta.el.BeanELResolver;
import org.cibseven.bpm.impl.juel.jakarta.el.CompositeELResolver;
import org.cibseven.bpm.impl.juel.jakarta.el.ELResolver;
import org.cibseven.bpm.impl.juel.jakarta.el.ListELResolver;
import org.cibseven.bpm.impl.juel.jakarta.el.MapELResolver;
import org.cibseven.bpm.quarkus.engine.extension.QuarkusProcessEngineConfiguration;
import org.cibseven.connect.plugin.impl.ConnectProcessEnginePlugin;
import org.cibseven.spin.plugin.impl.SpinProcessEnginePlugin;

/**
 * Engine-Konfiguration fuer alle Teams: HTTP-Connector und Spin, damit Service-Tasks
 * REST-Endpunkte direkt aus dem BPMN aufrufen. Ausserdem ein eigener Expression-Manager, weil der
 * CDI-Standard unter Quarkus bei Methodenaufrufen in Ausdruecken scheitert.
 */
@Singleton
public class PflegeEngineKonfiguration extends QuarkusProcessEngineConfiguration {

    public PflegeEngineKonfiguration() {
        super();
        getProcessEnginePlugins().add(new ConnectProcessEnginePlugin());
        getProcessEnginePlugins().add(new SpinProcessEnginePlugin());
        // Objekte in Prozessvariablen als JSON speichern; Java-Serialisierung ist abgeschaltet.
        setDefaultSerializationFormat(Variables.SerializationDataFormats.JSON.getName());
    }

    /** Wie der Standard der Engine, nur mit {@link QuarkusTauglicherExpressionManager}. */
    @Override
    protected void initExpressionManager() {
        JuelExpressionManager manager = new QuarkusTauglicherExpressionManager();
        manager.addFunction(CommandContextFunctions.CURRENT_USER,
                ReflectUtil.getMethod(CommandContextFunctions.class, CommandContextFunctions.CURRENT_USER));
        manager.addFunction(CommandContextFunctions.CURRENT_USER_GROUPS,
                ReflectUtil.getMethod(CommandContextFunctions.class, CommandContextFunctions.CURRENT_USER_GROUPS));
        manager.addFunction(DateTimeFunctions.NOW,
                ReflectUtil.getMethod(DateTimeFunctions.class, DateTimeFunctions.NOW));
        manager.addFunction(DateTimeFunctions.DATE_TIME,
                ReflectUtil.getMethod(DateTimeFunctions.class, DateTimeFunctions.DATE_TIME));
        expressionManager = manager;
    }

    /** Resolver-Kette wie im {@code CdiExpressionManager}, nur mit {@link BeanNamenElResolver}. */
    static class QuarkusTauglicherExpressionManager extends JuelExpressionManager {
        @Override
        protected ELResolver createElResolver() {
            CompositeELResolver kette = new CompositeELResolver();
            kette.add(new VariableScopeElResolver());
            kette.add(new VariableContextElResolver());
            kette.add(new BeanNamenElResolver());
            kette.add(new ArrayELResolver());
            kette.add(new ListELResolver());
            kette.add(new MapELResolver());
            kette.add(new BeanELResolver());
            return kette;
        }
    }
}
// KI-GENERIERT ENDE (Claude Code, Anthropic)
