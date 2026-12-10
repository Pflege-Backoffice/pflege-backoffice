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
 * Eigene Konfiguration der Process Engine fuer alle Teams (Entscheidung E-008).
 * <p>
 * Die Quarkus-Erweiterung holt sich die Engine-Konfiguration als CDI-Bean vom Typ
 * {@link QuarkusProcessEngineConfiguration}; diese Klasse ersetzt die Standard-Bean und aendert zwei Dinge:
 * <ol>
 *   <li><b>Plugins:</b> HTTP-Connector ({@code camunda:connector} mit {@code http-connector}), damit
 *       Service-Tasks direkt aus dem BPMN REST-Endpunkte aufrufen, und Spin ({@code S(response)},
 *       {@code JSON(map)}), um JSON in Ausdruecken zu bauen und zu lesen.</li>
 *   <li><b>Ausdruecke:</b> Der Resolver der CDI-Integration ({@code CdiResolver}) leitet jeden Methodenaufruf
 *       in einem Ausdruck, z. B. {@code ${execution.setVariable('x', 1)}}, an
 *       {@code BeanManager.getELResolver()} weiter. Den gibt es unter Quarkus (ArC) nicht
 *       ({@code UnsupportedOperationException}). Hier fragt der {@link BeanNamenElResolver} CDI nur nach
 *       Bean-<i>Namen</i> ({@code ${meineBean}}); Methodenaufrufe uebernimmt der normale {@link BeanELResolver}.</li>
 * </ol>
 */
@Singleton
public class PflegeEngineKonfiguration extends QuarkusProcessEngineConfiguration {

    public PflegeEngineKonfiguration() {
        super();
        getProcessEnginePlugins().add(new ConnectProcessEnginePlugin());
        getProcessEnginePlugins().add(new SpinProcessEnginePlugin());
        // Objekte in Prozessvariablen (z. B. die Map "anfrage", aus der ein Service-Task den JSON-Rumpf
        // seines REST-Aufrufs baut) als JSON speichern; Java-Serialisierung ist in der Engine abgeschaltet.
        setDefaultSerializationFormat(Variables.SerializationDataFormats.JSON.getName());
    }

    /**
     * Ersetzt {@code CdiJtaProcessEngineConfiguration#initExpressionManager}, das immer einen
     * {@code CdiExpressionManager} anlegt. Die vier Funktionen registriert die Engine sonst in
     * {@code ProcessEngineConfigurationImpl#initExpressionManager} (gleiche Namen, gleiche Klassen).
     */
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
