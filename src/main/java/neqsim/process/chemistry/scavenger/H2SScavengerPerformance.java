package neqsim.process.chemistry.scavenger;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Performance model for H2S scavengers (triazine and iron-based).
 *
 * <p>
 * Predicts:
 * </p>
 * <ul>
 * <li>Stoichiometric scavenger demand for the supplied H2S load.</li>
 * <li>Theoretical breakthrough time given a scavenger inventory.</li>
 * <li>Spent product chemistry warnings (dithiazine deposition for triazine, iron sulphide for iron-based
 * scavengers).</li>
 * <li>Temperature stability flags.</li>
 * </ul>
 *
 * <p>
 * Stoichiometry (mol scavenger active / mol H2S):
 * </p>
 * <ul>
 * <li>MEA-triazine (MEA-tris): theoretical 2/3, practical 1.0 (overdose for kinetics).</li>
 * <li>MMA-triazine (Sulfa-Treat): similar to MEA-triazine.</li>
 * <li>Iron-based (Fe-chelate): 1 mol Fe per mol H2S → forms FeS.</li>
 * </ul>
 *
 * <p>
 * Mass-based scavenger capacity is reported in kg H2S removed per kg active scavenger. Vendor data overrides
 * theoretical values; the model is for screening / sizing.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public class H2SScavengerPerformance implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Scavenger chemistry family.
     */
    public enum ScavengerChemistry {

        /**
         * Monoethanolamine triazine.
         */
        MEA_TRIAZINE,
        /**
         * Methylamine triazine.
         */
        MMA_TRIAZINE,
        /**
         * Iron chelate (water soluble).
         */
        IRON_CHELATE,
        /**
         * Solid iron sponge / iron oxide bed.
         */
        IRON_SPONGE,
        /**
         * Aldehyde-based (glyoxal).
         */
        ALDEHYDE
    }

    // Molar masses
    private static final double M_H2S = 34.08;

    // hexahydro-1,3,5-tris(2-hydroxyethyl)-s-triazine
    private static final double M_TRIAZINE_MEA = 189.26;

    private static final double M_TRIAZINE_MMA = 129.21;

    private static final double M_FE = 55.85;

    private static final double M_GLYOXAL = 58.04;

    // ─── Inputs ─────────────────────────────────────────────
    private ScavengerChemistry chemistry = ScavengerChemistry.MEA_TRIAZINE;

    private double activeWtPct = 40.0;

    private double scavengerMassKg = 0.0;

    private double gasFlowMSm3D = 1.0;

    private double h2sInletPpm = 100.0;

    private double h2sTargetPpm = 4.0;

    private double temperatureC = 50.0;

    private double pressureBara = 70.0;

    // ─── Outputs ────────────────────────────────────────────
    private double h2sToRemoveKgPerDay = 0.0;

    private double scavengerDemandKgPerDay = 0.0;

    private double capacityKgH2SPerKg = 0.0;

    private double breakthroughDays = 0.0;

    private final Map<String, String> warnings = new LinkedHashMap<String, String>();

    private boolean evaluated = false;

    // ─── Setters ────────────────────────────────────────────
    public void setChemistry(ScavengerChemistry chemistry) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setActiveWtPct(double wtPct) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setScavengerInventoryKg(double kg) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGasFlowMSm3PerDay(double mSm3D) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setH2SInletPpm(double ppm) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setH2STargetPpm(double ppm) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTemperatureCelsius(double tC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPressureBara(double bara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ─── Evaluation ─────────────────────────────────────────
    public void evaluate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Returns mol active scavenger per mol H2S (practical, including kinetic overdose factor).
     *
     * @param chem chemistry
     * @return mol active per mol H2S
     */
    private static double stoichiometryMolActivePerMolH2S(ScavengerChemistry chem) {
        switch(chem) {
            case MEA_TRIAZINE:
                // theoretical 2/3, practical 1.0
                return 1.0;
            case MMA_TRIAZINE:
                return 1.0;
            case IRON_CHELATE:
                return 1.0;
            case IRON_SPONGE:
                // bed efficiency penalty
                return 1.1;
            case ALDEHYDE:
                return 1.5;
            default:
                return 1.0;
        }
    }

    /**
     * Returns the molar mass of the active scavenger species.
     *
     * @param chem chemistry
     * @return g/mol
     */
    private static double activeMolarMass(ScavengerChemistry chem) {
        switch(chem) {
            case MEA_TRIAZINE:
                return M_TRIAZINE_MEA;
            case MMA_TRIAZINE:
                return M_TRIAZINE_MMA;
            case IRON_CHELATE:
            case IRON_SPONGE:
                return M_FE;
            case ALDEHYDE:
                return M_GLYOXAL;
            default:
                return M_TRIAZINE_MEA;
        }
    }

    // ─── Getters ────────────────────────────────────────────
    public double getH2SToRemoveKgPerDay() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getScavengerDemandKgPerDay() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCapacityKgH2SPerKgActive() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBreakthroughDays() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, String> getWarnings() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isEvaluated() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Object> toMap() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public java.util.List<java.util.Map<String, Object>> getStandardsApplied() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
