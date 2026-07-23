package neqsim.process.equipment.absorber;

import java.util.UUID;
import neqsim.process.equipment.TwoPortEquipment;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * H2S Scavenger unit operation for removing hydrogen sulfide from gas streams.
 *
 * <p>
 * This unit operation models H2S removal using chemical scavengers without rigorous chemical reaction calculations.
 * Instead, it uses empirical correlations based on scavenger type, injection rate, and operating conditions.
 * </p>
 *
 * <p>
 * Supported scavenger types and their characteristics:
 * </p>
 *
 * <table>
 * <caption>H2S Scavenger Types and Properties</caption>
 * <tr>
 * <th>Type</th>
 * <th>Active Component</th>
 * <th>Stoichiometry (lb scavenger/lb H2S)</th>
 * <th>Typical Efficiency</th>
 * </tr>
 * <tr>
 * <td>TRIAZINE</td>
 * <td>MEA-triazine (1,3,5-tri(2-hydroxyethyl)-hexahydro-s-triazine)</td>
 * <td>3.5-6.0</td>
 * <td>85-99%</td>
 * </tr>
 * <tr>
 * <td>GLYOXAL</td>
 * <td>Glyoxal-based</td>
 * <td>4.0-7.0</td>
 * <td>80-95%</td>
 * </tr>
 * <tr>
 * <td>IRON_SPONGE</td>
 * <td>Iron oxide (Fe2O3) on wood chips</td>
 * <td>N/A (solid bed)</td>
 * <td>95-99%</td>
 * </tr>
 * <tr>
 * <td>CAUSTIC</td>
 * <td>Sodium hydroxide (NaOH)</td>
 * <td>2.4 (stoichiometric)</td>
 * <td>90-99%</td>
 * </tr>
 * <tr>
 * <td>LIQUID_REDOX</td>
 * <td>Iron chelate solution (LO-CAT, SulFerox)</td>
 * <td>N/A (catalytic)</td>
 * <td>99+%</td>
 * </tr>
 * </table>
 *
 * <p>
 * References:
 * </p>
 * <ul>
 * <li>GPSA Engineering Data Book, 14th Edition, Section 21 - Hydrocarbon Treating</li>
 * <li>Kohl, A.L. and Nielsen, R.B., "Gas Purification", 5th Edition, Gulf Publishing</li>
 * <li>SPE-141434-MS: "H2S Scavenger Performance in Bakken Crude"</li>
 * <li>Arnold, K. and Stewart, M., "Surface Production Operations", Vol. 2</li>
 * </ul>
 *
 * @author ESOL
 * @version 1.0
 */
public class H2SScavenger extends TwoPortEquipment {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Enum representing types of H2S scavengers available.
     */
    public enum ScavengerType {

        /**
         * MEA-triazine based scavenger. Most common for oilfield applications. Reaction: 3H2S + C6H15N3O3 → products
         * (dithiazine + thiadiazine). Typical stoichiometry: 3.5-6.0 lb scavenger per lb H2S.
         */
        TRIAZINE("MEA-Triazine", 4.5, 0.95, 1.07),
        /**
         * Glyoxal-based scavenger. Good for high CO2 systems. Typical stoichiometry: 4.0-7.0 lb scavenger per lb H2S.
         */
        GLYOXAL("Glyoxal", 5.5, 0.90, 1.10),
        /**
         * Iron sponge (iron oxide on wood chips). Used for dry gas treating. Regenerable with air. Capacity: 0.4-0.6 lb H2S
         * per lb iron oxide.
         */
        IRON_SPONGE("Iron Sponge", 2.5, 0.98, 0.0),
        /**
         * Caustic (NaOH) scrubbing. Very effective but produces liquid waste. Stoichiometry: 2.4 lb NaOH per lb H2S (based
         * on 2NaOH + H2S → Na2S + 2H2O).
         */
        CAUSTIC("Sodium Hydroxide", 2.4, 0.95, 1.05),
        /**
         * Liquid redox processes (LO-CAT, SulFerox). Catalytic conversion to elemental sulfur. Very high efficiency for
         * large scale.
         */
        LIQUID_REDOX("Liquid Redox", 0.0, 0.995, 1.02);

        private final String displayName;

        // lb scavenger per lb H2S (theoretical)
        private final double baseStoichiometry;

        // Base removal efficiency at optimal conditions
        private final double baseEfficiency;

        // Specific gravity (water = 1.0), 0 for solids
        private final double density;

        /**
         * Constructor for ScavengerType enum.
         *
         * @param displayName human-readable name
         * @param baseStoichiometry theoretical lb scavenger per lb H2S
         * @param baseEfficiency base removal efficiency (0-1)
         * @param density specific gravity of liquid scavenger
         */
        ScavengerType(String displayName, double baseStoichiometry, double baseEfficiency, double density) {
            this.displayName = displayName;
            this.baseStoichiometry = baseStoichiometry;
            this.baseEfficiency = baseEfficiency;
            this.density = density;
        }

        public String getDisplayName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getBaseStoichiometry() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getBaseEfficiency() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getDensity() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    // Configuration
    private ScavengerType scavengerType = ScavengerType.TRIAZINE;

    // l/hr or kg/hr depending on type
    private double scavengerInjectionRate = 0.0;

    private String injectionRateUnit = "l/hr";

    // Active ingredient concentration (fraction)
    private double scavengerConcentration = 1.0;

    // ppm target in outlet
    private double targetH2SConcentration = 4.0;

    // Operating conditions
    // seconds - residence time for gas-liquid contact
    private double contactTime = 30.0;

    // Contactor mixing efficiency (0-1)
    private double mixingEfficiency = 0.85;

    // Calculated results
    private double h2sRemovalEfficiency = 0.0;

    // kg/hr
    private double h2sRemoved = 0.0;

    // ppm
    private double inletH2SConcentration = 0.0;

    // ppm
    private double outletH2SConcentration = 0.0;

    // kg/hr
    private double actualScavengerConsumption = 0.0;

    // fraction excess over stoichiometric
    private double scavengerExcess = 0.0;

    // Molecular weights
    // g/mol
    private static final double MW_H2S = 34.08;

    /**
     * Constructor for H2SScavenger.
     *
     * @param name equipment name
     */
    public H2SScavenger(String name) {
        super(name);
    }

    /**
     * Constructor for H2SScavenger with inlet stream.
     *
     * @param name equipment name
     * @param inStream inlet gas stream
     */
    public H2SScavenger(String name, StreamInterface inStream) {
        super(name, inStream);
    }

    public void setScavengerType(ScavengerType type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ScavengerType getScavengerType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setScavengerInjectionRate(double rate, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getScavengerInjectionRate(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Convert injection rate to kg/hr.
     *
     * @return injection rate in kg/hr
     */
    private double getScavengerInjectionRateKgPerHour() {
        double density = scavengerType.getDensity();
        if (density <= 0) {
            // Solid scavenger - assume rate is already in kg/hr
            return scavengerInjectionRate;
        }
        // 1 kg/L = SG of 1.0
        double densityKgPerL = density * 1.0;
        if (injectionRateUnit.equals("l/hr")) {
            return scavengerInjectionRate * densityKgPerL;
        } else if (injectionRateUnit.equals("gal/hr")) {
            return scavengerInjectionRate * 3.78541 * densityKgPerL;
        } else if (injectionRateUnit.equals("kg/hr")) {
        } else if (injectionRateUnit.equals("lb/hr")) {
            return scavengerInjectionRate / 2.20462;
        }
        return scavengerInjectionRate;
    }

    public void setScavengerConcentration(double concentration) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getScavengerConcentration() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTargetH2SConcentration(double ppm) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTargetH2SConcentration() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setContactTime(double seconds) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getContactTime() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMixingEfficiency(double efficiency) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMixingEfficiency() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Calculate H2S removal efficiency based on scavenger type, injection rate, and conditions.
     *
     * <p>
     * The efficiency correlation is based on empirical data from literature:
     * </p>
     * <ul>
     * <li>Base efficiency depends on scavenger type</li>
     * <li>Efficiency increases with excess scavenger (diminishing returns)</li>
     * <li>Contact time affects mass transfer</li>
     * <li>Temperature affects reaction kinetics</li>
     * </ul>
     *
     * @param inletH2SMassFlow H2S mass flow in inlet stream (kg/hr)
     * @param temperature operating temperature (K)
     * @param pressure operating pressure (bara)
     * @return removal efficiency as fraction (0-1)
     */
    private double calculateRemovalEfficiency(double inletH2SMassFlow, double temperature, double pressure) {
        if (inletH2SMassFlow <= 0 || scavengerInjectionRate <= 0) {
            return 0.0;
        }
        // Calculate stoichiometric requirement
        double stoichRatio = scavengerType.getBaseStoichiometry();
        double activeScavengerRate = getScavengerInjectionRateKgPerHour() * scavengerConcentration;
        double stoichRequirement = inletH2SMassFlow * stoichRatio;
        // Calculate excess ratio (actual/stoichiometric)
        double excessRatio = activeScavengerRate / stoichRequirement;
        this.scavengerExcess = excessRatio - 1.0;
        // Base efficiency from scavenger type
        double baseEff = scavengerType.getBaseEfficiency();
        // Efficiency correction for scavenger excess
        // Based on empirical correlation: η = η_base * (1 - exp(-k * excess))
        // where k depends on scavenger type
        double k = getKineticConstant();
        double excessCorrection;
        if (excessRatio >= 1.0) {
            // Excess scavenger - efficiency approaches base efficiency asymptotically
            excessCorrection = 1.0 - Math.exp(-k * (excessRatio - 0.5));
        } else {
            // Under-dosed - linear reduction
            excessCorrection = excessRatio * 0.9;
        }
        // Contact time correction
        // Minimum contact time ~10s for good mixing, optimal ~30s
        double contactCorrection = 1.0 - Math.exp(-contactTime / 15.0);
        // Temperature correction
        // Reactions are faster at higher temperature, but equilibrium may be less favorable
        // Optimal range 20-60°C for triazine
        double tempC = temperature - 273.15;
        double tempCorrection;
        if (tempC < 10) {
            // Reduced at low temp
            tempCorrection = 0.7 + 0.03 * tempC;
        } else if (tempC > 80) {
            // Slight reduction at high temp
            tempCorrection = 1.0 - 0.005 * (tempC - 80);
        } else {
            tempCorrection = 1.0;
        }
        // Mixing efficiency correction
        double mixCorrection = 0.5 + 0.5 * mixingEfficiency;
        // Combined efficiency
        double efficiency = baseEff * excessCorrection * contactCorrection * tempCorrection * mixCorrection;
        return Math.max(0.0, Math.min(0.999, efficiency));
    }

    /**
     * Get kinetic constant for efficiency correlation based on scavenger type.
     *
     * @return kinetic constant k
     */
    private double getKineticConstant() {
        switch(scavengerType) {
            case TRIAZINE:
                // Fast reaction
                return 1.8;
            case GLYOXAL:
                return 1.5;
            case CAUSTIC:
                // Very fast
                return 2.5;
            case LIQUID_REDOX:
                // Catalytic, very efficient
                return 3.0;
            case IRON_SPONGE:
                // Solid bed, slower
                return 1.2;
            default:
                return 1.5;
        }
    }

    public double calculateRequiredInjectionRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getH2SRemovalEfficiency() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getH2SRemovalEfficiencyPercent() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getH2SRemoved(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getInletH2SConcentration() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOutletH2SConcentration() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getActualScavengerConsumption(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getScavengerExcess() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateHourlyCost(double costPerUnit, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getPerformanceSummary() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Response class for JSON serialization.
     */
    public static class H2SScavengerResponse {

        /**
         * Equipment name.
         */
        public String name;

        /**
         * Scavenger type.
         */
        public String scavengerType;

        /**
         * Injection rate.
         */
        public double injectionRate;

        /**
         * Injection rate unit.
         */
        public String injectionRateUnit;

        /**
         * Active concentration.
         */
        public double concentration;

        /**
         * Inlet H2S ppm.
         */
        public double inletH2Sppm;

        /**
         * Outlet H2S ppm.
         */
        public double outletH2Sppm;

        /**
         * Removal efficiency percent.
         */
        public double removalEfficiencyPercent;

        /**
         * H2S removed kg/hr.
         */
        public double h2sRemovedKgPerHr;

        /**
         * Scavenger consumption kg/hr.
         */
        public double scavengerConsumptionKgPerHr;

        /**
         * Scavenger excess percent.
         */
        public double scavengerExcessPercent;

        /**
         * Constructor from H2SScavenger.
         *
         * @param scavenger the H2S scavenger unit
         */
        public H2SScavengerResponse(H2SScavenger scavenger) {
            this.name = scavenger.getName();
            this.scavengerType = scavenger.getScavengerType().getDisplayName();
            this.injectionRate = scavenger.scavengerInjectionRate;
            this.injectionRateUnit = scavenger.injectionRateUnit;
            this.concentration = scavenger.scavengerConcentration;
            this.inletH2Sppm = scavenger.inletH2SConcentration;
            this.outletH2Sppm = scavenger.outletH2SConcentration;
            this.removalEfficiencyPercent = scavenger.h2sRemovalEfficiency * 100;
            this.h2sRemovedKgPerHr = scavenger.h2sRemoved;
            this.scavengerConsumptionKgPerHr = scavenger.actualScavengerConsumption;
            this.scavengerExcessPercent = scavenger.scavengerExcess * 100;
        }
    }
}
