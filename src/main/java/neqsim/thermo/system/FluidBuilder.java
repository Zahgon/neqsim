package neqsim.thermo.system;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Fluent builder for creating pre-configured thermodynamic fluid systems.
 *
 * <p>
 * Provides both a fluent builder API for custom fluids and static factory methods for common industry fluid types. All
 * fluids are returned as {@link SystemInterface} with the mixing rule already set, ready for flash calculations.
 * </p>
 *
 * <h2>Fluent Builder:</h2>
 *
 * <pre>
 * SystemInterface fluid = FluidBuilder.create(273.15 + 25.0, 60.0).addComponent("methane", 0.85)
 *     .addComponent("ethane", 0.10).addComponent("propane", 0.05).withMixingRule("classic").build();
 * </pre>
 *
 * <h2>Preset Fluids:</h2>
 *
 * <pre>
 * SystemInterface gas = FluidBuilder.leanNaturalGas(273.15 + 25.0, 60.0);
 * SystemInterface oil = FluidBuilder.typicalBlackOil(273.15 + 80.0, 200.0);
 * SystemInterface co2 = FluidBuilder.co2Rich(273.15 + 40.0, 100.0);
 * </pre>
 *
 * @author Even Solbraa
 * @version 1.0
 * @see SystemInterface
 */
public class FluidBuilder implements Serializable {

    /**
     * Serialization version.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Logger object for class.
     */
    private static final Logger logger = LogManager.getLogger(FluidBuilder.class);

    /**
     * Temperature in Kelvin.
     */
    private double temperatureK;

    /**
     * Pressure in bara.
     */
    private double pressureBara;

    /**
     * EOS type to use.
     */
    private EOSType eosType = EOSType.SRK;

    /**
     * Mixing rule name (for string-based rules).
     */
    private String mixingRuleName = "classic";

    /**
     * Mixing rule number (for numeric rules like CPA).
     */
    private int mixingRuleNumber = -1;

    /**
     * Ordered component list (name, mole fraction).
     */
    private final List<ComponentEntry> components = new ArrayList<>();

    /**
     * TBP fraction entries.
     */
    private final List<TBPEntry> tbpFractions = new ArrayList<>();

    /**
     * Plus fraction entry (optional).
     */
    private TBPEntry plusFraction = null;

    /**
     * Whether to enable multi-phase check.
     */
    private boolean multiPhaseCheck = false;

    /**
     * Whether to enable solid phase check.
     */
    private boolean solidPhaseCheck = false;

    /**
     * Number of lumped components for characterization.
     */
    private int numberOfLumpedComponents = -1;

    /**
     * Supported equation of state types.
     */
    public enum EOSType {

        /**
         * Soave-Redlich-Kwong EOS.
         */
        SRK,
        /**
         * Peng-Robinson EOS.
         */
        PR,
        /**
         * SRK with CPA (Cubic Plus Association).
         */
        SRK_CPA,
        /**
         * Peng-Robinson with CPA.
         */
        PR_CPA,
        /**
         * Electrolyte CPA.
         */
        ELECTROLYTE_CPA,
        /**
         * GERG-2008 reference EOS.
         */
        GERG2008,
        /**
         * SRK with Peneloux volume correction.
         */
        SRK_PENELOUX,
        /**
         * PR 1978 modification.
         */
        PR_1978,
        /**
         * Peng-Robinson with PR76 alpha function and Lee-Kesler BWR enthalpy (PR-LK).
         */
        PR_LK
    }

    /**
     * Creates a new FluidBuilder with the given conditions.
     *
     * @param temperatureK temperature in Kelvin
     * @param pressureBara pressure in bara
     */
    private FluidBuilder(double temperatureK, double pressureBara) {
        this.temperatureK = temperatureK;
        this.pressureBara = pressureBara;
    }

    public static FluidBuilder create(double temperatureK, double pressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FluidBuilder addComponent(String name, double moleFraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FluidBuilder addTBPFraction(String name, double moleFraction, double molarMassKgPerMol, double density) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FluidBuilder addPlusFraction(String name, double moleFraction, double molarMassKgPerMol, double density) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FluidBuilder withEOS(EOSType eosType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FluidBuilder withMixingRule(String mixingRule) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FluidBuilder withMixingRule(int mixingRuleNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FluidBuilder withMultiPhaseCheck() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FluidBuilder withSolidPhaseCheck() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FluidBuilder withLumpedComponents(int numberOfLumpedComponents) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SystemInterface build() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Creates the appropriate SystemInterface implementation based on EOSType.
     *
     * @return a new SystemInterface instance
     */
    private SystemInterface createSystem() {
        switch(eosType) {
            case PR:
                return new SystemPrEos(temperatureK, pressureBara);
            case SRK_CPA:
                return new SystemSrkCPAstatoil(temperatureK, pressureBara);
            case PR_CPA:
                return new SystemPrCPA(temperatureK, pressureBara);
            case ELECTROLYTE_CPA:
                return new SystemElectrolyteCPAstatoil(temperatureK, pressureBara);
            case GERG2008:
                return new SystemGERG2008Eos(temperatureK, pressureBara);
            case SRK_PENELOUX:
                return new SystemSrkPenelouxEos(temperatureK, pressureBara);
            case PR_1978:
                return new SystemPrEos1978(temperatureK, pressureBara);
            case PR_LK:
                return new SystemPrLeeKeslerEos(temperatureK, pressureBara);
            case SRK:
            default:
                return new SystemSrkEos(temperatureK, pressureBara);
        }
    }

    // ============================================================
    // Static factory methods for common industry fluid types
    // ============================================================
    public static SystemInterface leanNaturalGas(double temperatureK, double pressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static SystemInterface richNaturalGas(double temperatureK, double pressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static SystemInterface typicalBlackOil(double temperatureK, double pressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static SystemInterface co2Rich(double temperatureK, double pressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static SystemInterface acidGas(double temperatureK, double pressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static SystemInterface gasCondensate(double temperatureK, double pressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static SystemInterface dryExportGas(double temperatureK, double pressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ============================================================
    // Internal data classes
    // ============================================================
    /**
     * Internal holder for component name and mole fraction.
     */
    private static class ComponentEntry implements Serializable {

        private static final long serialVersionUID = 1L;

        final String name;

        final double moleFraction;

        /**
         * Creates a component entry.
         *
         * @param name component name
         * @param moleFraction mole fraction
         */
        ComponentEntry(String name, double moleFraction) {
            this.name = name;
            this.moleFraction = moleFraction;
        }
    }

    /**
     * Internal holder for TBP fraction data.
     */
    private static class TBPEntry implements Serializable {

        private static final long serialVersionUID = 1L;

        final String name;

        final double moleFraction;

        final double molarMass;

        final double density;

        /**
         * Creates a TBP entry.
         *
         * @param name fraction name
         * @param moleFraction mole fraction
         * @param molarMass molar mass in kg/mol
         * @param density density in g/cm3
         */
        TBPEntry(String name, double moleFraction, double molarMass, double density) {
            this.name = name;
            this.moleFraction = moleFraction;
            this.molarMass = molarMass;
            this.density = density;
        }
    }
}
