package neqsim.process.util;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.system.SystemPrEos1978;
import neqsim.thermo.system.SystemSrkEos;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * Compares thermodynamic property predictions between two equations of state.
 *
 * <p>
 * Per TR1244 best practice, process design should cross-check results between SRK and PR78 equations of state to
 * identify cases where EoS choice significantly affects separation predictions, compressor duties, phase envelopes or
 * hydrate curves. This class runs both EoS on the same composition and conditions and flags deviations above
 * configurable thresholds.
 * </p>
 *
 * <p>
 * Usage example:
 * </p>
 *
 * <pre>
 * {@code
 * SystemInterface baseFluid = new SystemSrkEos(273.15 + 25, 60.0);
 * baseFluid.addComponent("methane", 0.85);
 * baseFluid.addComponent("ethane", 0.10);
 * baseFluid.addComponent("propane", 0.05);
 * baseFluid.setMixingRule("classic");
 *
 * DualEosComparison comp = new DualEosComparison(baseFluid);
 * comp.addCondition(273.15 + 25, 60.0);
 * comp.addCondition(273.15 + 5, 30.0);
 * comp.run();
 * System.out.println(comp.toJson());
 * }
 * </pre>
 *
 * @author ESOL
 * @version 1.0
 */
public class DualEosComparison implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Component names.
     */
    private String[] componentNames;

    /**
     * Component molar compositions.
     */
    private double[] molarComposition;

    /**
     * Mixing rule string.
     */
    private String mixingRule = "classic";

    /**
     * Conditions to evaluate: each entry is {T_kelvin, P_bara}.
     */
    private List<double[]> conditions = new ArrayList<double[]>();

    /**
     * Results for each condition.
     */
    private List<ComparisonResult> results = new ArrayList<ComparisonResult>();

    /**
     * Deviation threshold for flagging (fraction, e.g., 0.05 = 5%).
     */
    private double deviationThreshold = 0.05;

    /**
     * Name of primary EoS.
     */
    private String primaryEosName = "SRK";

    /**
     * Name of secondary EoS.
     */
    private String secondaryEosName = "PR78";

    /**
     * Creates a DualEosComparison from a base fluid system.
     *
     * <p>
     * The composition is extracted from the supplied system. Both SRK and PR78 fluids will be built internally with the
     * same composition. The base fluid's EoS type does not matter.
     * </p>
     *
     * @param baseFluid the base fluid to extract composition from
     */
    public DualEosComparison(SystemInterface baseFluid) {
        this.componentNames = baseFluid.getComponentNames();
        this.molarComposition = baseFluid.getMolarComposition();
        if (baseFluid.getMixingRuleName() != null && !baseFluid.getMixingRuleName().trim().isEmpty()) {
            this.mixingRule = baseFluid.getMixingRuleName();
        }
    }

    /**
     * Creates a DualEosComparison from explicit composition.
     *
     * @param componentNames array of component names
     * @param molarComposition array of molar fractions (must sum to ~1.0)
     * @param mixingRule mixing rule name (e.g., "classic")
     */
    public DualEosComparison(String[] componentNames, double[] molarComposition, String mixingRule) {
        this.componentNames = componentNames;
        this.molarComposition = molarComposition;
        this.mixingRule = mixingRule;
    }

    public void setDeviationThreshold(double threshold) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDeviationThreshold() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addCondition(double temperatureKelvin, double pressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addConditionCelsius(double temperatureCelsius, double pressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<ComparisonResult> getResults() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean hasSignificantDeviations() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getAllFlags() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Holds comparison results for a single T-P condition.
     *
     * @author ESOL
     * @version 1.0
     */
    public static class ComparisonResult implements Serializable {

        /**
         * Serialization version UID.
         */
        private static final long serialVersionUID = 1000L;

        /**
         * Temperature in Kelvin.
         */
        public double temperatureK;

        /**
         * Pressure in bara.
         */
        public double pressureBara;

        /**
         * SRK number of phases.
         */
        public int srkNumPhases;

        /**
         * PR78 number of phases.
         */
        public int pr78NumPhases;

        /**
         * SRK overall density kg/m3.
         */
        public double srkDensity;

        /**
         * PR78 overall density kg/m3.
         */
        public double pr78Density;

        /**
         * SRK gas compressibility factor.
         */
        public double srkGasZ = Double.NaN;

        /**
         * PR78 gas compressibility factor.
         */
        public double pr78GasZ = Double.NaN;

        /**
         * SRK gas density kg/m3.
         */
        public double srkGasDensity = Double.NaN;

        /**
         * PR78 gas density kg/m3.
         */
        public double pr78GasDensity = Double.NaN;

        /**
         * SRK gas molecular weight g/mol.
         */
        public double srkGasMW = Double.NaN;

        /**
         * PR78 gas molecular weight g/mol.
         */
        public double pr78GasMW = Double.NaN;

        /**
         * SRK gas viscosity cP.
         */
        public double srkGasViscosity = Double.NaN;

        /**
         * PR78 gas viscosity cP.
         */
        public double pr78GasViscosity = Double.NaN;

        /**
         * SRK liquid density kg/m3.
         */
        public double srkLiqDensity = Double.NaN;

        /**
         * PR78 liquid density kg/m3.
         */
        public double pr78LiqDensity = Double.NaN;

        /**
         * SRK liquid viscosity cP.
         */
        public double srkLiqViscosity = Double.NaN;

        /**
         * PR78 liquid viscosity cP.
         */
        public double pr78LiqViscosity = Double.NaN;

        /**
         * SRK gas mole fraction.
         */
        public double srkGasFraction = Double.NaN;

        /**
         * PR78 gas mole fraction.
         */
        public double pr78GasFraction = Double.NaN;

        /**
         * SRK enthalpy kJ/mol.
         */
        public double srkEnthalpy = Double.NaN;

        /**
         * PR78 enthalpy kJ/mol.
         */
        public double pr78Enthalpy = Double.NaN;

        /**
         * SRK Cp kJ/kgK.
         */
        public double srkCp = Double.NaN;

        /**
         * PR78 Cp kJ/kgK.
         */
        public double pr78Cp = Double.NaN;

        /**
         * Deviation flags.
         */
        public List<String> flags = new ArrayList<String>();

        public void flagDeviations(double threshold) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * Checks a single property pair for deviation.
         *
         * @param name property name
         * @param srkVal SRK value
         * @param pr78Val PR78 value
         * @param unit unit string
         * @param threshold fractional deviation threshold
         */
        private void checkDeviation(String name, double srkVal, double pr78Val, String unit, double threshold) {
            if (Double.isNaN(srkVal) || Double.isNaN(pr78Val)) {
                return;
            }
            double avg = (Math.abs(srkVal) + Math.abs(pr78Val)) / 2.0;
            if (avg < 1e-10) {
                return;
            }
            double dev = Math.abs(srkVal - pr78Val) / avg;
            if (dev > threshold) {
                flags.add(String.format("%s deviation %.1f%%: SRK=%.4g PR78=%.4g %s", name, dev * 100.0, srkVal, pr78Val, unit));
            }
        }

        public JsonObject toJson() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * Adds an SRK/PR78/deviation triplet to a JSON object.
         *
         * @param parent parent JSON object
         * @param name property name
         * @param srkVal SRK value
         * @param pr78Val PR78 value
         */
        private void addPair(JsonObject parent, String name, double srkVal, double pr78Val) {
            JsonObject pair = new JsonObject();
            pair.addProperty("SRK", srkVal);
            pair.addProperty("PR78", pr78Val);
            if (!Double.isNaN(srkVal) && !Double.isNaN(pr78Val)) {
                double avg = (Math.abs(srkVal) + Math.abs(pr78Val)) / 2.0;
                if (avg > 1e-10) {
                    pair.addProperty("deviation_pct", Math.round(Math.abs(srkVal - pr78Val) / avg * 1000.0) / 10.0);
                }
            }
            parent.add(name, pair);
        }
    }
}
