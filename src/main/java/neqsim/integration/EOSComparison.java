package neqsim.integration;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import neqsim.thermo.system.SystemGERG2008Eos;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.system.SystemPrEos;
import neqsim.thermo.system.SystemSrkCPAstatoil;
import neqsim.thermo.system.SystemSrkEos;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * Side-by-side comparison of thermodynamic properties across multiple EOS models.
 *
 * <p>
 * Evaluates a fluid composition at specified conditions using multiple equations of state, computes property
 * deviations, and reports results as JSON. Useful for model selection, sensitivity studies, and validating that EOS
 * choice does not significantly affect results.
 * </p>
 *
 * <h2>Usage:</h2>
 *
 * <pre>
 * EOSComparison comp = new EOSComparison();
 * comp.addComponent("methane", 0.85);
 * comp.addComponent("ethane", 0.10);
 * comp.addComponent("propane", 0.05);
 * comp.setConditions(273.15 + 25.0, 60.0);
 *
 * ComparisonResult result = comp.compare();
 * System.out.println(result.toJson());
 * </pre>
 *
 * @author Even Solbraa
 * @version 1.0
 */
public class EOSComparison implements Serializable {

    /**
     * Serialization version.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Logger object for class.
     */
    private static final Logger logger = LogManager.getLogger(EOSComparison.class);

    /**
     * Components and their mole fractions.
     */
    private final Map<String, Double> components = new LinkedHashMap<>();

    /**
     * Temperature in Kelvin.
     */
    private double temperature = 298.15;

    /**
     * Pressure in bara.
     */
    private double pressure = 1.01325;

    /**
     * EOS types to compare.
     */
    private List<EOSType> eosTypes = new ArrayList<>(Arrays.asList(EOSType.SRK, EOSType.PR, EOSType.SRK_CPA));

    /**
     * Whether to include multi-phase check.
     */
    private boolean multiPhaseCheck = false;

    /**
     * Supported equation of state types.
     */
    public enum EOSType {

        /**
         * Soave-Redlich-Kwong.
         */
        SRK("SRK"),
        /**
         * Peng-Robinson.
         */
        PR("PR"),
        /**
         * SRK with CPA (Cubic Plus Association).
         */
        SRK_CPA("SRK-CPA"),
        /**
         * GERG-2008 multi-parameter EOS.
         */
        GERG2008("GERG-2008");

        private final String label;

        /**
         * Creates an EOS type.
         *
         * @param label display label
         */
        EOSType(String label) {
            this.label = label;
        }

        public String getLabel() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Creates a new EOS comparison utility.
     */
    public EOSComparison() {
    }

    public EOSComparison addComponent(String name, double moleFraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public EOSComparison setConditions(double temperatureK, double pressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public EOSComparison setEOSTypes(EOSType... types) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public EOSComparison setMultiPhaseCheck(boolean enable) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ComparisonResult compare() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Evaluates a single EOS type.
     *
     * @param type the EOS type to evaluate
     * @return property results for this EOS
     * @throws Exception if the evaluation fails
     */
    private EOSResult evaluateEOS(EOSType type) throws Exception {
        SystemInterface system = createSystem(type);
        for (Map.Entry<String, Double> entry : components.entrySet()) {
            system.addComponent(entry.getKey(), entry.getValue());
        }
        if (type == EOSType.SRK_CPA) {
            system.setMixingRule(10);
        } else if (type != EOSType.GERG2008) {
            system.setMixingRule("classic");
        }
        if (multiPhaseCheck) {
            system.setMultiPhaseCheck(true);
        }
        ThermodynamicOperations ops = new ThermodynamicOperations(system);
        ops.TPflash();
        system.initProperties();
        EOSResult result = new EOSResult(type);
        result.numberOfPhases = system.getNumberOfPhases();
        result.compressibilityFactor = system.getZ();
        result.density_kgm3 = system.getDensity("kg/m3");
        result.molarMass_kgmol = system.getMolarMass("kg/mol");
        result.enthalpy_Jmol = system.getEnthalpy("J/mol");
        result.entropy_JmolK = system.getEntropy("J/molK");
        if (system.hasPhaseType("gas")) {
            result.gasDensity_kgm3 = system.getPhase("gas").getDensity("kg/m3");
            result.gasViscosity_cP = system.getPhase("gas").getViscosity("kg/msec") * 1000.0;
            result.gasZfactor = system.getPhase("gas").getZ();
            result.gasCp_JmolK = system.getPhase("gas").getCp("J/molK");
        }
        if (system.hasPhaseType("oil")) {
            result.oilDensity_kgm3 = system.getPhase("oil").getDensity("kg/m3");
            result.oilViscosity_cP = system.getPhase("oil").getViscosity("kg/msec") * 1000.0;
        }
        result.vapourFraction = system.getBeta(0);
        return result;
    }

    /**
     * Creates a SystemInterface for the specified EOS type.
     *
     * @param type the EOS type
     * @return a new SystemInterface instance
     */
    private SystemInterface createSystem(EOSType type) {
        switch(type) {
            case PR:
                return new SystemPrEos(temperature, pressure);
            case SRK_CPA:
                return new SystemSrkCPAstatoil(temperature, pressure);
            case GERG2008:
                return new SystemGERG2008Eos(temperature, pressure);
            case SRK:
            default:
                return new SystemSrkEos(temperature, pressure);
        }
    }

    // ============================================================================
    // Result classes
    // ============================================================================
    /**
     * Results for a single EOS evaluation.
     */
    public static class EOSResult implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * EOS type used.
         */
        public final EOSType eosType;

        /**
         * Error message if evaluation failed.
         */
        public final String error;

        /**
         * Number of phases found.
         */
        public int numberOfPhases;

        /**
         * Compressibility factor.
         */
        public double compressibilityFactor = Double.NaN;

        /**
         * Mixture density in kg/m3.
         */
        public double density_kgm3 = Double.NaN;

        /**
         * Molar mass in kg/mol.
         */
        public double molarMass_kgmol = Double.NaN;

        /**
         * Molar enthalpy in J/mol.
         */
        public double enthalpy_Jmol = Double.NaN;

        /**
         * Molar entropy in J/(mol*K).
         */
        public double entropy_JmolK = Double.NaN;

        /**
         * Gas phase density in kg/m3.
         */
        public double gasDensity_kgm3 = Double.NaN;

        /**
         * Gas viscosity in cP.
         */
        public double gasViscosity_cP = Double.NaN;

        /**
         * Gas compressibility factor.
         */
        public double gasZfactor = Double.NaN;

        /**
         * Gas heat capacity at constant pressure in J/(mol*K).
         */
        public double gasCp_JmolK = Double.NaN;

        /**
         * Oil phase density in kg/m3.
         */
        public double oilDensity_kgm3 = Double.NaN;

        /**
         * Oil viscosity in cP.
         */
        public double oilViscosity_cP = Double.NaN;

        /**
         * Vapour fraction (beta).
         */
        public double vapourFraction = Double.NaN;

        /**
         * Creates a successful result.
         *
         * @param eosType the EOS type
         */
        EOSResult(EOSType eosType) {
            this.eosType = eosType;
            this.error = null;
        }

        /**
         * Creates a failed result.
         *
         * @param eosType the EOS type
         * @param error the error message
         */
        EOSResult(EOSType eosType, String error) {
            this.eosType = eosType;
            this.error = error;
        }

        public boolean isSuccessful() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Comparative results across all EOS models.
     */
    public static class ComparisonResult implements Serializable {

        private static final long serialVersionUID = 1L;

        private final double temperature;

        private final double pressure;

        private final Map<String, Double> components;

        private final List<EOSResult> results;

        /**
         * Creates a comparison result.
         *
         * @param temperature temperature in Kelvin
         * @param pressure pressure in bara
         * @param components component map
         * @param results list of per-EOS results
         */
        ComparisonResult(double temperature, double pressure, Map<String, Double> components, List<EOSResult> results) {
            this.temperature = temperature;
            this.pressure = pressure;
            this.components = components;
            this.results = results;
        }

        public List<EOSResult> getResults() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public EOSResult getResult(EOSType type) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getMaxDeviation(String propertyName) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * Gets a named property value from an EOS result.
         *
         * @param r the EOS result
         * @param name property name
         * @return property value, or NaN
         */
        private double getPropertyValue(EOSResult r, String name) {
            switch(name) {
                case "density":
                    return r.density_kgm3;
                case "Z":
                    return r.compressibilityFactor;
                case "gasDensity":
                    return r.gasDensity_kgm3;
                case "gasViscosity":
                    return r.gasViscosity_cP;
                case "gasZ":
                    return r.gasZfactor;
                case "gasCp":
                    return r.gasCp_JmolK;
                case "oilDensity":
                    return r.oilDensity_kgm3;
                case "oilViscosity":
                    return r.oilViscosity_cP;
                case "enthalpy":
                    return r.enthalpy_Jmol;
                case "entropy":
                    return r.entropy_JmolK;
                default:
                    return Double.NaN;
            }
        }

        public String toJson() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
}
