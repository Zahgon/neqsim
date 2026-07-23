package neqsim.process.research;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Reaction route option for process research candidate generation.
 *
 * <p>
 * A reaction option records the reactor model, expected product component, and operating metadata used to generate
 * reactor-containing candidate flowsheets. It deliberately avoids pretending to be a full reaction-network generator;
 * stoichiometry and kinetics can be added around this class as the route library matures.
 * </p>
 *
 * @author NeqSim Development Team
 * @version 1.0
 */
public class ReactionOption {

    private final String name;

    private String reactorType = "GibbsReactor";

    private String expectedProductComponent;

    private String energyMode = "ISOTHERMAL";

    private final Map<String, Double> stoichiometry = new LinkedHashMap<>();

    private double reactorTemperatureK = Double.NaN;

    private double reactorPressureBara = Double.NaN;

    /**
     * Creates a reaction option.
     *
     * @param name reaction route name; must be non-empty
     */
    public ReactionOption(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Reaction option name cannot be empty");
        }
        this.name = name;
    }

    public ReactionOption setReactorType(String reactorType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReactionOption setExpectedProductComponent(String componentName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReactionOption setEnergyMode(String energyMode) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReactionOption setReactorTemperature(double temperatureK) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReactionOption setReactorPressure(double pressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReactionOption addStoichiometricCoefficient(String componentName, double coefficient) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getReactorType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getExpectedProductComponent() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getEnergyMode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getReactorTemperatureK() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getReactorPressureBara() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Double> getStoichiometry() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
