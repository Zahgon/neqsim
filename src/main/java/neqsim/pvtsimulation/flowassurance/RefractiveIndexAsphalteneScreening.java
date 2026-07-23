package neqsim.pvtsimulation.flowassurance;

import java.util.LinkedHashMap;
import java.util.Map;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Refractive index-based approach for asphaltene stability screening.
 *
 * <p>
 * This method uses the difference between the refractive index (RI) of the crude oil and the RI at the asphaltene
 * flocculation point to assess stability. It is based on the observation that asphaltenes precipitate when the oil's RI
 * drops below a critical value during titration with a poor solvent (typically n-heptane).
 * </p>
 *
 * <h2>Theoretical Background</h2>
 * <p>
 * The RI of a liquid mixture is related to its density and polarizability through the Lorentz-Lorenz equation:
 * </p>
 *
 * <pre>
 * R_LL = (n^2 - 1) / (n^2 + 2) = (4/3) * pi * N_A * alpha / V_m
 * </pre>
 *
 * <p>
 * The Colloidal Instability Index based on RI (CII_RI) is defined as:
 * </p>
 *
 * <pre>
 * CII_RI = RI_oil - RI_onset
 * </pre>
 *
 * <p>
 * Where RI_onset is the RI at the flocculation point. A larger CII_RI indicates better stability.
 * </p>
 *
 * <h2>Key Parameters</h2>
 * <ul>
 * <li>RI_oil: Refractive index of live oil at conditions (measured or correlated from density)</li>
 * <li>RI_onset: RI at asphaltene precipitation onset (from n-C7 titration)</li>
 * <li>PRI: RI at which asphaltenes become insoluble (intrinsic property)</li>
 * </ul>
 *
 * <p>
 * References:
 * </p>
 * <ul>
 * <li>Buckley, J.S. et al. (1998). "Asphaltene Precipitation and Solvent Properties of Crude Oils." Petroleum Science
 * and Technology, 16(3-4), 251-285.</li>
 * <li>Fan, T., Wang, J., Buckley, J.S. (2002). "Evaluating Crude Oils by SARA Analysis." SPE 75228.</li>
 * <li>Wattana, P. et al. (2003). "Characterization of Polarity-Based Asphaltene Subfractions." Energy and Fuels, 17,
 * 1532-1539.</li>
 * </ul>
 *
 * @author ESOL
 * @version 1.0
 */
public class RefractiveIndexAsphalteneScreening {

    /**
     * Logger object for class.
     */
    private static final Logger logger = LogManager.getLogger(RefractiveIndexAsphalteneScreening.class);

    /**
     * Refractive index of the crude oil at measurement conditions.
     */
    private double riOil = Double.NaN;

    /**
     * Refractive index at the onset of asphaltene precipitation (from titration).
     */
    private double riOnset = Double.NaN;

    /**
     * Asphaltene peptizability index (PRI = RI at which asphaltene becomes insoluble).
     */
    private double priAsphaltene = Double.NaN;

    /**
     * Oil density at measurement conditions (kg/m3).
     */
    private double oilDensity = Double.NaN;

    /**
     * API gravity of the crude oil.
     */
    private double apiGravity = Double.NaN;

    /**
     * Weight fraction of asphaltene.
     */
    private double asphalteneContent = 0.0;

    /**
     * Volume fraction of heptane at onset (from titration test).
     */
    private double heptaneFractionAtOnset = Double.NaN;

    /**
     * Stability classification based on RI difference.
     */
    public enum RIStability {

        /**
         * Very stable asphaltenes.
         */
        VERY_STABLE("Very Stable - Large RI margin, precipitation very unlikely"),
        /**
         * Stable asphaltenes.
         */
        STABLE("Stable - Adequate RI margin for normal operations"),
        /**
         * Marginally stable.
         */
        MARGINAL("Marginal - Small RI margin, monitor during pressure changes"),
        /**
         * Unstable asphaltenes.
         */
        UNSTABLE("Unstable - RI near or below onset, precipitation likely"),
        /**
         * Highly unstable.
         */
        HIGHLY_UNSTABLE("Highly Unstable - RI well below onset, severe precipitation expected");

        private final String description;

        RIStability(String description) {
            this.description = description;
        }

        public String getDescription() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Default constructor.
     */
    public RefractiveIndexAsphalteneScreening() {
    }

    /**
     * Constructor with measured RI values.
     *
     * @param riOil refractive index of the crude oil
     * @param riOnset refractive index at onset (from titration)
     */
    public RefractiveIndexAsphalteneScreening(double riOil, double riOnset) {
        this.riOil = riOil;
        this.riOnset = riOnset;
    }

    public double estimateRIFromDensity(double density) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRIStabilityMargin() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public RIStability evaluateStability() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCriticalDilutionRatio() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double estimateOnsetRIFromSARA(double saturates, double aromatics, double resins, double asphaltenes) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String generateReport() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Object> getResultsMap() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ───────────────── Getters and Setters ─────────────────
    public double getRiOil() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRiOil(double riOil) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRiOnset() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRiOnset(double riOnset) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOilDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOilDensity(double oilDensity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getApiGravity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setApiGravity(double apiGravity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAsphalteneContent() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAsphalteneContent(double asphalteneContent) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHeptaneFractionAtOnset() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setHeptaneFractionAtOnset(double heptaneFractionAtOnset) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPriAsphaltene() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPriAsphaltene(double priAsphaltene) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
