package neqsim.process.equipment.reactor;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import com.google.gson.GsonBuilder;
import neqsim.process.equipment.TwoPortEquipment;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * Stoichiometric reactor for partial oxidation of hydrogen sulfide to elemental sulfur.
 *
 * <p>
 * The model applies the screening reaction {@code 2 H2S + O2 -> 2 H2O + 0.25 S8} to sour gas, treating methane and
 * other hydrocarbons as inert. It is intended as a process-unit link between oxygen ingress or controlled oxidation and
 * downstream sulfur filtration, where the generated {@code S8} can precipitate as solid sulfur and be captured by a
 * sulfur filter.
 * </p>
 *
 * @author NeqSim contributors
 * @version 1.0
 */
public class SulfurOxidationReactor extends TwoPortEquipment {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Molar mass of S8 in kg/mol.
     */
    private static final double S8_MOLAR_MASS_KG_PER_MOL = 0.25648;

    /**
     * Fraction of inlet H2S allowed to react, before oxygen limitation is applied.
     */
    private double h2sConversionTarget = 1.0;

    /**
     * Pressure drop across the reactor in bar.
     */
    private double pressureDropBar = 0.0;

    /**
     * Whether to run a solid sulfur flash after adding S8.
     */
    private boolean solidFlashEnabled = true;

    /**
     * H2S moles consumed on the current stream basis.
     */
    private double h2sConsumedMoles = 0.0;

    /**
     * Oxygen moles consumed on the current stream basis.
     */
    private double oxygenConsumedMoles = 0.0;

    /**
     * Water moles produced on the current stream basis.
     */
    private double waterProducedMoles = 0.0;

    /**
     * S8 moles produced on the current stream basis.
     */
    private double s8ProducedMoles = 0.0;

    /**
     * Fraction of inlet H2S consumed in the last run.
     */
    private double h2sConversion = 0.0;

    /**
     * Fraction of inlet oxygen consumed in the last run.
     */
    private double oxygenConversion = 0.0;

    /**
     * Name of the limiting reactant in the last run.
     */
    private String limitingReactant = "none";

    /**
     * Whether solid sulfur was present after the outlet flash.
     */
    private boolean solidSulfurPresent = false;

    /**
     * Mass of S8 formed on the current stream basis in kg.
     */
    private double s8ProducedMassKg = 0.0;

    /**
     * Creates a sulfur oxidation reactor without an inlet stream.
     *
     * @param name equipment name
     */
    public SulfurOxidationReactor(String name) {
        super(name);
    }

    /**
     * Creates a sulfur oxidation reactor with an inlet stream.
     *
     * @param name equipment name
     * @param inletStream sour gas stream containing H2S and oxygen
     */
    public SulfurOxidationReactor(String name, StreamInterface inletStream) {
        super(name, inletStream);
    }

    public void setH2SConversionTarget(double conversion) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getH2SConversionTarget() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPressureDrop(double pressureDropBar) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPressureDrop() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSolidFlashEnabled(boolean enabled) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isSolidFlashEnabled() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getH2SConsumedMoles() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOxygenConsumedMoles() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWaterProducedMoles() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getS8ProducedMoles() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getS8ProducedMassKg() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getH2SConversion() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOxygenConversion() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getLimitingReactant() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isSolidSulfurPresent() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Object> getResults() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Resets calculated results before a new run.
     */
    private void resetRunResults() {
        h2sConsumedMoles = 0.0;
        oxygenConsumedMoles = 0.0;
        waterProducedMoles = 0.0;
        s8ProducedMoles = 0.0;
        s8ProducedMassKg = 0.0;
        h2sConversion = 0.0;
        oxygenConversion = 0.0;
        limitingReactant = "none";
        solidSulfurPresent = false;
    }

    /**
     * Ensures components needed by the sulfur oxidation stoichiometry exist.
     *
     * @param system thermodynamic system to update
     */
    private void ensureSulfurComponents(SystemInterface system) {
        HydrogenProductionUtils.ensureComponent(system, "H2S");
        HydrogenProductionUtils.ensureComponent(system, "oxygen");
        HydrogenProductionUtils.ensureComponent(system, "water");
        HydrogenProductionUtils.ensureComponent(system, "S8");
        system.createDatabase(true);
        system.init(0);
    }

    /**
     * Applies the configured pressure drop to the outlet system.
     *
     * @param system thermodynamic system to update
     */
    private void applyPressureDrop(SystemInterface system) {
        if (pressureDropBar > 0.0) {
            system.setPressure(Math.max(0.1, system.getPressure("bara") - pressureDropBar), "bara");
        }
    }

    /**
     * Flashes the outlet system after reaction and records whether solid sulfur exists.
     *
     * @param system thermodynamic system to flash
     */
    private void flashOutlet(SystemInterface system) {
        system.setMultiPhaseCheck(true);
        system.setSolidPhaseCheck("S8");
        ThermodynamicOperations operations = new ThermodynamicOperations(system);
        if (solidFlashEnabled) {
            operations.TPSolidflash();
        } else {
            operations.TPflash();
        }
        system.initProperties();
        solidSulfurPresent = system.hasPhaseType("solid");
    }
}
